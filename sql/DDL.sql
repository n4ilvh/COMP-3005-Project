BEGIN;

CREATE TABLE Member (
    member_id SERIAL PRIMARY KEY,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    dob DATE NOT NULL,
    gender VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone_number VARCHAR(15),
    CHECK (btrim(email) <> '')
);

CREATE UNIQUE INDEX unique_member_email
ON Member (LOWER(email));


CREATE TABLE Trainer (
    trainer_id SERIAL PRIMARY KEY,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    phone_number VARCHAR(15),
    specialization TEXT NOT NULL,
    CHECK (email IS NOT NULL OR phone_number IS NOT NULL)
);


CREATE TABLE Admin (
    admin_id SERIAL PRIMARY KEY,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    phone_number VARCHAR(15),
    CHECK (email IS NOT NULL OR phone_number IS NOT NULL)
);


CREATE TABLE Trainer_Availability (
    availability_id SERIAL PRIMARY KEY,
    trainer_id INT NOT NULL REFERENCES Trainer(trainer_id),
    start_at TIMESTAMP NOT NULL,
    end_at TIMESTAMP NOT NULL,
    CHECK (end_at > start_at)
);


CREATE TABLE Room (
    room_id SERIAL PRIMARY KEY,
    room_name VARCHAR(255) UNIQUE NOT NULL,
    capacity INT NOT NULL CHECK (capacity > 0),
    status VARCHAR(20) NOT NULL
        CHECK (status IN ('available', 'unavailable'))
);


CREATE TABLE Group_Fitness_Class (
    class_id SERIAL PRIMARY KEY,
    class_name VARCHAR(255) NOT NULL,
    trainer_id INT NOT NULL REFERENCES Trainer(trainer_id),
    room_id INT NOT NULL REFERENCES Room(room_id),
    start_at TIMESTAMP NOT NULL,
    end_at TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'scheduled'
        CHECK (status IN ('scheduled', 'cancelled', 'completed')),
    class_capacity INT NOT NULL CHECK (class_capacity > 0),
    CHECK (end_at > start_at)
);


CREATE TABLE Billing_Invoice (
    bill_id SERIAL PRIMARY KEY,
    member_id INT NOT NULL REFERENCES Member(member_id),
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    payment_status VARCHAR(20) NOT NULL DEFAULT 'unpaid'
        CHECK (payment_status IN ('unpaid', 'paid')),
    payment_method VARCHAR(255),
    CHECK (due_date >= issue_date),
    CHECK (payment_status <> 'paid' OR payment_method IS NOT NULL)
);


CREATE TABLE Invoice_Item (
    item_id SERIAL PRIMARY KEY,
    bill_id INT NOT NULL REFERENCES Billing_Invoice(bill_id),
    service_type VARCHAR(255) NOT NULL,
    amount NUMERIC(10,2) NOT NULL CHECK (amount >= 0)
);


CREATE TABLE Equipment (
    equipment_id SERIAL PRIMARY KEY,
    room_id INT NOT NULL REFERENCES Room(room_id),
    equipment_name VARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL
);


CREATE TABLE Maintenance_Record (
    issue_id SERIAL PRIMARY KEY,
    equipment_id INT NOT NULL REFERENCES Equipment(equipment_id),
    description TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'reported'
        CHECK (status IN ('reported', 'in progress', 'resolved')),
    assigned_admin_id INT REFERENCES Admin(admin_id),
    reported_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMPTZ,
    CHECK (resolved_at IS NULL OR resolved_at >= reported_at),
    CHECK ((status = 'resolved') = (resolved_at IS NOT NULL))
);


CREATE TABLE Fitness_Goal (
    member_id INT PRIMARY KEY REFERENCES Member(member_id),

    target_weight_kg NUMERIC(5,2)
        CHECK (target_weight_kg > 0),

    target_body_fat_percentage NUMERIC(4,1)
        CHECK (target_body_fat_percentage BETWEEN 0 AND 100),

    target_pace_min_per_km NUMERIC(4,2)
        CHECK (target_pace_min_per_km > 0),

    other_goal TEXT,

    status VARCHAR(20) NOT NULL DEFAULT 'in progress'
        CHECK (status IN ('in progress', 'complete')),

    CHECK (
        num_nonnulls(
            target_weight_kg,
            target_body_fat_percentage,
            target_pace_min_per_km,
            NULLIF(btrim(other_goal), '')
        ) > 0
    )
);


CREATE TABLE PT_Session (
    session_id SERIAL PRIMARY KEY,
    room_id INT NOT NULL REFERENCES Room(room_id),
    trainer_id INT NOT NULL REFERENCES Trainer(trainer_id),
    member_id INT NOT NULL REFERENCES Member(member_id),
    start_at TIMESTAMP NOT NULL,
    end_at TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'scheduled'
        CHECK (status IN ('scheduled', 'cancelled', 'completed')),
    CHECK (end_at > start_at)
);


CREATE TABLE Health_Metric (
    metric_id SERIAL PRIMARY KEY,
    member_id INT NOT NULL REFERENCES Member(member_id),

    weight_kg NUMERIC(5,2)
        CHECK (weight_kg > 0),

    body_fat_percentage NUMERIC(4,1)
        CHECK (body_fat_percentage BETWEEN 0 AND 100),

    pace_min_per_km NUMERIC(4,2)
        CHECK (pace_min_per_km > 0),

    heart_rate_bpm INT
        CHECK (heart_rate_bpm > 0),

    notes TEXT,

    recorded_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CHECK (
        num_nonnulls(
            weight_kg,
            body_fat_percentage,
            pace_min_per_km,
            heart_rate_bpm,
            NULLIF(btrim(notes), '')
        ) > 0
    )
);


CREATE TABLE Class_Registration (
    member_id INT NOT NULL REFERENCES Member(member_id),
    class_id INT NOT NULL REFERENCES Group_Fitness_Class(class_id),
    registered_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    attended BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (member_id, class_id)
);


-- ==========================================
-- INDEXES
-- ==========================================

-- Improves health metric history and latest metric queries.
CREATE INDEX idx_health_metric_history
ON Health_Metric (member_id, recorded_at DESC, metric_id DESC);

-- Improves class enrollment queries.
CREATE INDEX idx_class_registration_class
ON Class_Registration (class_id);

-- Improves member PT session scheduling queries.
CREATE INDEX idx_pt_member_schedule
ON PT_Session (member_id, start_at);


-- ==========================================
-- VIEWS
-- ==========================================

-- Retrieves the latest health metric for each member.
-- Used by the member dashboard and trainer lookup.

CREATE VIEW Latest_Health_Metric AS
SELECT DISTINCT ON (member_id) *
FROM Health_Metric
ORDER BY member_id, recorded_at DESC, metric_id DESC;


-- ==========================================
-- FUNCTIONS AND TRIGGERS
-- ==========================================

-- Prevents registration for unavailable, past, or full classes.
-- Locks the selected class to serialize concurrent registrations.

CREATE FUNCTION validate_class_registration()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    selected_class Group_Fitness_Class%ROWTYPE;
    enrollment_count INT;

BEGIN
    SELECT *
    INTO selected_class
    FROM Group_Fitness_Class
    WHERE class_id = NEW.class_id
    FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Class does not exist';
    END IF;

    IF selected_class.status <> 'scheduled'
        OR selected_class.start_at <= LOCALTIMESTAMP THEN

        RAISE EXCEPTION 'Class is not open for registration';

    END IF;

    SELECT COUNT(*)
    INTO enrollment_count
    FROM Class_Registration
    WHERE class_id = NEW.class_id;

    IF enrollment_count >= selected_class.class_capacity THEN
        RAISE EXCEPTION 'Class is full';
    END IF;

    RETURN NEW;
END;
$$;


CREATE TRIGGER trg_validate_class_registration
BEFORE INSERT ON Class_Registration
FOR EACH ROW
EXECUTE FUNCTION validate_class_registration();


COMMIT;


