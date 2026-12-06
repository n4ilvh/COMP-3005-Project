BEGIN;

-- ==========================================
-- MEMBERS
-- ==========================================

INSERT INTO Member (
    first_name,
    last_name,
    dob,
    gender,
    email,
    phone_number
)
VALUES
    ('Martha', 'Green', '1997-06-26', 'f',
     'martha.green@email.com', '123-456-7890'),

    ('George', 'Blue', '2003-01-16', 'm',
     'george.blue@email.com', NULL),

    ('George', 'Purple', '1981-12-25', 'm',
     'george.purple@example.com', '777-456-7899'),

    ('Jane', 'Purple', '1981-12-25', 'f',
     'jane.purple@example.com', '223-456-7899');


-- ==========================================
-- TRAINERS
-- ==========================================

INSERT INTO Trainer (
    first_name,
    last_name,
    email,
    phone_number,
    specialization
)
VALUES
    ('Loren', 'Emerald',
     'loren.emerald@email.com', '321-456-7890', 'strength'),

    ('Barry', 'Indigo',
     'barry.indigo@email.com', NULL, 'cardio'),

    ('Mary', 'Lavendar',
     NULL, '999-456-7891', 'performance');


-- ==========================================
-- ADMINISTRATORS
-- ==========================================

INSERT INTO Admin (
    first_name,
    last_name,
    email,
    phone_number
)
VALUES
    ('Veronica', 'Bronze',
     'veronica.bronze@email.com', '444-456-7890'),

    ('Bob', 'Silver',
     'bob.silver@email.com', NULL),

    ('Avery', 'Gold',
     NULL, '111-456-7899');


-- ==========================================
-- TRAINER AVAILABILITY
-- ==========================================

INSERT INTO Trainer_Availability (
    trainer_id,
    start_at,
    end_at
)
VALUES
    (1,
     CURRENT_DATE + 7 + TIME '16:00',
     CURRENT_DATE + 7 + TIME '21:00'),

    (2,
     CURRENT_DATE + 8 + TIME '16:00',
     CURRENT_DATE + 8 + TIME '21:00'),

    (3,
     CURRENT_DATE + 9 + TIME '05:00',
     CURRENT_DATE + 9 + TIME '09:00'),

    (1,
     CURRENT_DATE + 10 + TIME '16:00',
     CURRENT_DATE + 10 + TIME '21:00'),

    (2,
     CURRENT_DATE + 11 + TIME '16:00',
     CURRENT_DATE + 11 + TIME '21:00');


-- ==========================================
-- ROOMS
-- ==========================================

INSERT INTO Room (
    room_name,
    capacity,
    status
)
VALUES
    ('Weight', 6, 'available'),
    ('Turf', 4, 'unavailable'),
    ('Yoga', 6, 'available'),
    ('Cardio', 4, 'available');


-- ==========================================
-- GROUP FITNESS CLASSES
-- ==========================================

INSERT INTO Group_Fitness_Class (
    class_name,
    trainer_id,
    room_id,
    start_at,
    end_at,
    status,
    class_capacity
)
VALUES
    ('Weight Training', 1, 1,
     CURRENT_DATE + 7 + TIME '16:00',
     CURRENT_DATE + 7 + TIME '19:00',
     'scheduled', 3),

    ('Cardio Training', 2, 4,
     CURRENT_DATE + 8 + TIME '16:00',
     CURRENT_DATE + 8 + TIME '19:00',
     'scheduled', 4),

    ('Beginner''s Yoga Lessons', 3, 3,
     CURRENT_DATE + 9 + TIME '05:00',
     CURRENT_DATE + 9 + TIME '08:00',
     'scheduled', 6);


-- ==========================================
-- BILLING INVOICES
-- ==========================================

INSERT INTO Billing_Invoice (
    member_id,
    issue_date,
    due_date,
    payment_status,
    payment_method
)
VALUES
    (1, '2026-10-01', '2026-10-16', 'paid', 'credit'),

    (2, '2027-01-01', '2027-01-16', 'unpaid', NULL),

    (3, '2027-01-01', '2027-01-16', 'paid', 'debit'),

    (4, '2026-10-01', '2026-10-16', 'paid', 'credit');


-- ==========================================
-- INVOICE ITEMS
-- ==========================================

INSERT INTO Invoice_Item (
    bill_id,
    service_type,
    amount
)
VALUES
    (1, 'single', 250.00),
    (1, 'single', 250.00),
    (2, 'single', 250.00),
    (2, 'single', 250.00),
    (3, 'recurring', 200.00),
    (4, 'recurring', 200.00);


-- ==========================================
-- EQUIPMENT
-- ==========================================

INSERT INTO Equipment (
    room_id,
    equipment_name,
    status
)
VALUES
    (1, 'Bench press', 'full availability'),
    (1, 'Squat rack', 'partial availability'),
    (1, 'Dumbbell', 'full availability'),
    (4, 'Treadmill', 'unavailable'),
    (4, 'Stationary bike', 'full availability'),
    (4, 'Rowing machine', 'full availability');


-- ==========================================
-- MAINTENANCE RECORDS
-- ==========================================

INSERT INTO Maintenance_Record (
    equipment_id,
    description,
    status,
    assigned_admin_id,
    reported_at,
    resolved_at
)
VALUES
    (2,
     'Pulley system needs replacement rope.',
     'in progress',
     1,
     CURRENT_TIMESTAMP - INTERVAL '2 days',
     NULL),

    (4,
     'Treadmill motor no longer works; requires replacement.',
     'reported',
     2,
     CURRENT_TIMESTAMP - INTERVAL '1 day',
     NULL),

    (5,
     'Pedal tightened and tested.',
     'resolved',
     3,
     CURRENT_TIMESTAMP - INTERVAL '10 days',
     CURRENT_TIMESTAMP - INTERVAL '9 days');


-- ==========================================
-- FITNESS GOALS
-- ==========================================

INSERT INTO Fitness_Goal (
    member_id,
    target_weight_kg,
    target_body_fat_percentage,
    target_pace_min_per_km,
    other_goal,
    status
)
VALUES
    (1, 50.00, 19.0, NULL, NULL, 'complete'),

    (2, 75.00, 18.0, NULL, NULL, 'in progress'),

    (3, 60.00, 25.0, 3.50, NULL, 'in progress'),

    (4, NULL, NULL, NULL,
     'I want more flexibility and balance.',
     'in progress');


-- ==========================================
-- PERSONAL TRAINING SESSIONS
-- ==========================================

INSERT INTO PT_Session (
    room_id,
    trainer_id,
    member_id,
    start_at,
    end_at,
    status
)
VALUES
    (1, 1, 1,
     CURRENT_DATE + 10 + TIME '16:00',
     CURRENT_DATE + 10 + TIME '19:00',
     'scheduled'),

    (3, 3, 4,
     CURRENT_DATE + 9 + TIME '05:00',
     CURRENT_DATE + 9 + TIME '08:00',
     'cancelled'),

    (4, 2, 3,
     CURRENT_DATE + 11 + TIME '16:00',
     CURRENT_DATE + 11 + TIME '19:00',
     'scheduled');


-- ==========================================
-- HEALTH METRICS
-- ==========================================

INSERT INTO Health_Metric (
    member_id,
    weight_kg,
    body_fat_percentage,
    pace_min_per_km,
    heart_rate_bpm,
    notes,
    recorded_at
)
VALUES
    (1, 50.00, 28.0, NULL, NULL, NULL,
     CURRENT_TIMESTAMP - INTERVAL '7 days'),

    (2, 95.00, 18.0, NULL, NULL, NULL,
     CURRENT_TIMESTAMP - INTERVAL '7 days'),

    (3, 90.00, 50.0, 14.50, NULL, NULL,
     CURRENT_TIMESTAMP - INTERVAL '7 days'),

    (4, 130.00, 3.0, NULL, NULL,
     'My back tends to hurt when I bend over.',
     CURRENT_TIMESTAMP - INTERVAL '7 days'),

    (1, 50.00, 19.0, NULL, 72, NULL,
     CURRENT_TIMESTAMP - INTERVAL '1 day');


-- ==========================================
-- CLASS REGISTRATIONS
-- ==========================================

-- Only upcoming classes are inserted because the
-- registration trigger rejects past or closed classes.

INSERT INTO Class_Registration (
    member_id,
    class_id
)
VALUES
    (1, 1),
    (2, 1),
    (3, 2),
    (4, 3);


COMMIT;


