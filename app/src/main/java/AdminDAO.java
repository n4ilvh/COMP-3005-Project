import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * AdminDAO reads and writes to the database tables pertaining to admins' functions.
 *
 * @author Lauren Nicholas
 * @version 2026-12-08
 */

public class AdminDAO {

    private PreparedStatement bind(Connection c, String sql, Object... args) throws SQLException {
        PreparedStatement s = c.prepareStatement(sql);
        try {
            for (int i = 0; i < args.length; i++) {
                s.setObject(i + 1, args[i]);
            }
            return s;
        } catch (SQLException e) {
            s.close();
            throw e;
        }
    }

    private boolean exists(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement s = bind(c, sql, args);
             ResultSet r = s.executeQuery()) {
            return r.next();
        }
    }

    private void change(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement s = bind(c, sql, args)) {
            if (s.executeUpdate() != 1) {
                throw new SQLException("Record not found or no longer eligible.");
            }
        }
    }

    private int insertId(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement s = bind(c, sql, args);
             ResultSet r = s.executeQuery()) {
            if (r.next()) return r.getInt(1);
        }
        throw new SQLException("Insert failed.");
    }

    private void list(String sql, Object... args) throws SQLException {
        try (Connection c = Database.connect();
             PreparedStatement s = bind(c, sql, args);
             ResultSet r = s.executeQuery()) {
            ResultSetMetaData m = r.getMetaData();
            boolean found = false;
            while (r.next()) {
                found = true;
                System.out.println("--------------------");
                for (int i = 1; i <= m.getColumnCount(); i++) {
                    System.out.println(Display.field(m.getColumnLabel(i), r.getObject(i)));
                }
            }
            if (!found) System.out.println("No records found.");
        }
    }

    @FunctionalInterface
    private interface Work<T> {
        T run(Connection c) throws SQLException;
    }

    // Scheduling transactions use a consistent lock order.
    private <T> T transaction(boolean scheduling, Work<T> work) throws SQLException {
        try (Connection c = Database.connect()) {
            c.setAutoCommit(false);
            try {
                if (scheduling) {
                    try (Statement s = c.createStatement()) {
                        s.execute("""
                            LOCK TABLE Trainer_Availability, Room, Group_Fitness_Class,
                                PT_Session, Class_Registration IN SHARE ROW EXCLUSIVE MODE
                            """);
                    }
                }
                T result = work.run(c);
                c.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public boolean adminExists(int adminId) throws SQLException {
        try (Connection c = Database.connect()) {
            return exists(c, "SELECT 1 FROM Admin WHERE admin_id=?", adminId);
        }
    }

    // Room booking

    public void listRooms() throws SQLException {
        list("SELECT room_id, room_name, capacity, status FROM Room ORDER BY room_id");
    }

    public void listRoomSchedule() throws SQLException {
        list("""
            SELECT 'CLASS' AS booking_type, g.class_id AS booking_id,
                   r.room_name, g.start_at, g.end_at, g.status
            FROM Group_Fitness_Class g JOIN Room r USING(room_id)
            UNION ALL
            SELECT 'PT' AS booking_type, p.session_id AS booking_id,
                   r.room_name, p.start_at, p.end_at, p.status
            FROM PT_Session p JOIN Room r USING(room_id)
            ORDER BY start_at, room_name, booking_type
            """);
    }

    public void listSessions() throws SQLException {
        list("""
            SELECT p.session_id, p.member_id, p.trainer_id, p.room_id,
                   p.start_at, p.end_at, p.status
            FROM PT_Session p ORDER BY p.start_at, p.session_id
            """);
    }

    // Check room status and capacity
    private void checkRoom(Connection c, int roomId, int people) throws SQLException {
        if (!exists(c, """
            SELECT 1 FROM Room
            WHERE room_id=? AND status='available' AND capacity>=?
            """, roomId, people)) {
            throw new SQLException("Room unavailable or has insufficient capacity.");
        }
    }

    // Check for overlapping room bookings
    private void checkRoomConflicts(Connection c, int roomId, LocalDateTime start,
                                    LocalDateTime end, int ignoreClass, int ignoreSession) throws SQLException {
        if (exists(c, """
            SELECT 1 FROM Group_Fitness_Class
            WHERE room_id=? AND status='scheduled' AND class_id<>?
                  AND start_at<? AND end_at>?
            """, roomId, ignoreClass, end, start)
            || exists(c, """
            SELECT 1 FROM PT_Session
            WHERE room_id=? AND status='scheduled' AND session_id<>?
                  AND start_at<? AND end_at>?
            """, roomId, ignoreSession, end, start)) {
            throw new SQLException("Room already booked for that time.");
        }
    }

    private void checkTrainer(Connection c, int trainerId, LocalDateTime start,
                              LocalDateTime end, int ignoreClass) throws SQLException {
        if (!exists(c, """
            SELECT 1 FROM Trainer_Availability
            WHERE trainer_id=? AND start_at<=? AND end_at>=?
            """, trainerId, start, end)) {
            throw new SQLException("Trainer is not available for the entire class.");
        }
        if (exists(c, """
            SELECT 1 FROM Group_Fitness_Class
            WHERE trainer_id=? AND status='scheduled' AND class_id<>?
                  AND start_at<? AND end_at>?
            """, trainerId, ignoreClass, end, start)
            || exists(c, """
            SELECT 1 FROM PT_Session
            WHERE trainer_id=? AND status='scheduled'
                  AND start_at<? AND end_at>?
            """, trainerId, end, start)) {
            throw new SQLException("Trainer has a conflicting class or PT session.");
        }
    }

    // Check enrolled members for scheduling conflicts
    private void checkEnrolledMembers(Connection c, int classId, LocalDateTime start,
                                      LocalDateTime end) throws SQLException {
        if (exists(c, """
            SELECT 1 FROM Class_Registration cr
            JOIN PT_Session p ON p.member_id=cr.member_id
            WHERE cr.class_id=? AND p.status='scheduled'
                  AND p.start_at<? AND p.end_at>?
            """, classId, end, start)
            || exists(c, """
            SELECT 1 FROM Class_Registration cr
            JOIN Class_Registration other_cr ON other_cr.member_id=cr.member_id
                                                      AND other_cr.class_id<>cr.class_id
            JOIN Group_Fitness_Class other ON other.class_id=other_cr.class_id
            WHERE cr.class_id=? AND other.status='scheduled'
                  AND other.start_at<? AND other.end_at>?
            """, classId, end, start)) {
            throw new SQLException("New class time conflicts with an enrolled member's schedule.");
        }
    }

    private void checkClass(Connection c, int classId, int trainer, int room, int capacity,
                            LocalDateTime start, LocalDateTime end) throws SQLException {
        if (!exists(c, "SELECT 1 WHERE CAST(? AS timestamp)>LOCALTIMESTAMP AND CAST(? AS timestamp)>CAST(? AS timestamp)", start, end, start)) {
            throw new SQLException("Choose a future start and an end after the start.");
        }
        checkRoom(c, room, capacity);
        checkRoomConflicts(c, room, start, end, classId, 0);
        checkTrainer(c, trainer, start, end, classId);
        if (classId != 0) checkEnrolledMembers(c, classId, start, end);
    }

    public void assignRoomToSession(int sessionId, int roomId) throws SQLException {
        transaction(true, c -> {
            LocalDateTime start, end;
            try (PreparedStatement s = bind(c, """
                    SELECT start_at, end_at FROM PT_Session
                    WHERE session_id=? AND status='scheduled' AND start_at>LOCALTIMESTAMP
                    """, sessionId);
                 ResultSet r = s.executeQuery()) {
                if (!r.next()) throw new SQLException("Upcoming scheduled PT session not found.");
                start = r.getObject("start_at", LocalDateTime.class);
                end = r.getObject("end_at", LocalDateTime.class);
            }
            checkRoom(c, roomId, 2);
            checkRoomConflicts(c, roomId, start, end, 0, sessionId);
            change(c, "UPDATE PT_Session SET room_id=? WHERE session_id=?",
                   roomId, sessionId);
            return null;
        });
    }

    public void assignRoomToClass(int classId, int roomId) throws SQLException {
        transaction(true, c -> {
            LocalDateTime start, end;
            int capacity;
            try (PreparedStatement s = bind(c, """
                    SELECT start_at, end_at, class_capacity FROM Group_Fitness_Class
                    WHERE class_id=? AND status='scheduled' AND start_at>LOCALTIMESTAMP
                    """, classId);
                 ResultSet r = s.executeQuery()) {
                if (!r.next()) throw new SQLException("Upcoming scheduled class not found.");
                start = r.getObject("start_at", LocalDateTime.class);
                end = r.getObject("end_at", LocalDateTime.class);
                capacity = r.getInt("class_capacity");
            }
            checkRoom(c, roomId, capacity);
            checkRoomConflicts(c, roomId, start, end, classId, 0);
            change(c, "UPDATE Group_Fitness_Class SET room_id=? WHERE class_id=?",
                   roomId, classId);
            return null;
        });
    }

    // Equipment maintenance

    public void listEquipment() throws SQLException {
        list("""
            SELECT e.equipment_id, e.equipment_name, e.status,
                   r.room_id, r.room_name
            FROM Equipment e JOIN Room r USING(room_id)
            ORDER BY e.equipment_id
            """);
    }

    public void listMaintenance() throws SQLException {
        list("""
            SELECT m.issue_id, e.equipment_name, m.description, m.status,
                   m.assigned_admin_id, m.reported_at, m.resolved_at
            FROM Maintenance_Record m JOIN Equipment e USING(equipment_id)
            ORDER BY m.issue_id
            """);
    }

    public int logIssue(int equipmentId, String description, Integer assignedAdmin) throws SQLException {
        try (Connection c = Database.connect()) {
            if (!exists(c, "SELECT 1 FROM Equipment WHERE equipment_id=?", equipmentId)) {
                throw new SQLException("Equipment not found.");
            }
            if (assignedAdmin != null && !exists(c, "SELECT 1 FROM Admin WHERE admin_id=?", assignedAdmin)) {
                throw new SQLException("Assigned admin not found.");
            }
            return insertId(c, """
                INSERT INTO Maintenance_Record(equipment_id, description, assigned_admin_id)
                VALUES (?, ?, ?) RETURNING issue_id
                """, equipmentId, description, assignedAdmin);
        }
    }

    public void assignRepair(int issueId, int assignedAdmin) throws SQLException {
        try (Connection c = Database.connect()) {
            change(c, """
                UPDATE Maintenance_Record SET assigned_admin_id=?,
                     status=CASE WHEN status='reported' THEN 'in progress' ELSE status END
                WHERE issue_id=? AND status<>'resolved'
                """, assignedAdmin, issueId);
        }
    }

    public void updateRepairStatus(int issueId, String status) throws SQLException {
        try (Connection c = Database.connect()) {
            change(c, """
                UPDATE Maintenance_Record
                SET status=?,
                    resolved_at=CASE WHEN ?='resolved' THEN CURRENT_TIMESTAMP ELSE NULL END
                WHERE issue_id=? AND status<>'resolved'
                """, status, status, issueId);
        }
    }

    public void updateEquipmentStatus(int equipmentId, String status) throws SQLException {
        try (Connection c = Database.connect()) {
            change(c, "UPDATE Equipment SET status=? WHERE equipment_id=?", status, equipmentId);
        }
    }

    // Class management

    public void listTrainers() throws SQLException {
        list("""
            SELECT t.trainer_id, t.first_name, t.last_name, t.specialization,
                   a.start_at AS available_from, a.end_at AS available_until
            FROM Trainer t LEFT JOIN Trainer_Availability a USING(trainer_id)
            WHERE a.end_at>LOCALTIMESTAMP OR a.end_at IS NULL
            ORDER BY t.trainer_id, a.start_at
            """);
    }

    public void listClasses() throws SQLException {
        list("""
            SELECT g.class_id, g.class_name, g.trainer_id, g.room_id,
                   g.start_at, g.end_at, g.class_capacity, g.status,
                   (SELECT COUNT(*) FROM Class_Registration cr
                    WHERE cr.class_id=g.class_id) AS registered
            FROM Group_Fitness_Class g ORDER BY g.start_at, g.class_id
            """);
    }

    public int createClass(String name, int trainer, int room, LocalDateTime start,
                           LocalDateTime end, int capacity) throws SQLException {
        return transaction(true, c -> {
            checkClass(c, 0, trainer, room, capacity, start, end);
            return insertId(c, """
                INSERT INTO Group_Fitness_Class
                    (class_name, trainer_id, room_id, start_at, end_at, class_capacity)
                VALUES (?, ?, ?, ?, ?, ?) RETURNING class_id
                """, name, trainer, room, start, end, capacity);
        });
    }

    public void rescheduleClass(int classId, int trainer, int room, LocalDateTime start,
                                LocalDateTime end) throws SQLException {
        transaction(true, c -> {
            int capacity;
            try (PreparedStatement s = bind(c, """
                    SELECT class_capacity FROM Group_Fitness_Class
                    WHERE class_id=? AND status='scheduled' AND start_at>LOCALTIMESTAMP
                    """, classId);
                 ResultSet r = s.executeQuery()) {
                if (!r.next()) throw new SQLException("Upcoming scheduled class not found.");
                capacity = r.getInt(1);
            }
            checkClass(c, classId, trainer, room, capacity, start, end);
            change(c, """
                UPDATE Group_Fitness_Class
                SET trainer_id=?, room_id=?, start_at=?, end_at=?
                WHERE class_id=?
                """, trainer, room, start, end, classId);
            return null;
        });
    }

    public void updateClassCapacity(int classId, int capacity) throws SQLException {
        transaction(true, c -> {
            if (!exists(c, """
                SELECT 1 FROM Group_Fitness_Class g JOIN Room r USING(room_id)
                WHERE g.class_id=? AND g.status='scheduled'
                  AND g.start_at>LOCALTIMESTAMP AND r.status='available' AND r.capacity>=?
                  AND (SELECT COUNT(*) FROM Class_Registration cr
                       WHERE cr.class_id=g.class_id)<=?
                """, classId, capacity, capacity)) {
                throw new SQLException("Class unavailable, room too small, or too many registrations.");
            }
            change(c, "UPDATE Group_Fitness_Class SET class_capacity=? WHERE class_id=?",
                   capacity, classId);
            return null;
        });
    }

    public void cancelClass(int classId) throws SQLException {
        transaction(true, c -> {
            change(c, """
                UPDATE Group_Fitness_Class SET status='cancelled'
                WHERE class_id=? AND status='scheduled' AND start_at>LOCALTIMESTAMP
                """, classId);
            return null;
        });
    }

    // Billing and payment

    public void listInvoices() throws SQLException {
        list("""
            SELECT b.bill_id, b.member_id, b.issue_date, b.due_date,
                   b.payment_status, b.payment_method,
                   COALESCE(SUM(i.amount),0) AS invoice_total,
                   CASE WHEN b.payment_status='paid' THEN 0
                        ELSE COALESCE(SUM(i.amount),0) END AS amount_due
            FROM Billing_Invoice b LEFT JOIN Invoice_Item i USING(bill_id)
            GROUP BY b.bill_id ORDER BY b.bill_id
            """);
    }

    public void listInvoiceItems(int billId) throws SQLException {
        list("""
            SELECT item_id, bill_id, service_type, amount FROM Invoice_Item
            WHERE bill_id=? ORDER BY item_id
            """, billId);
    }

    public int createInvoice(int memberId, LocalDate issued, LocalDate due) throws SQLException {
        try (Connection c = Database.connect()) {
            if (!exists(c, "SELECT 1 FROM Member WHERE member_id=?", memberId)) {
                throw new SQLException("Member not found.");
            }
            return insertId(c, """
                INSERT INTO Billing_Invoice(member_id, issue_date, due_date)
                VALUES (?, ?, ?) RETURNING bill_id
                """, memberId, issued, due);
        }
    }

    public void addInvoiceItem(int billId, String serviceType, BigDecimal amount) throws SQLException {
        transaction(false, c -> {
            // Lock invoice before adding a charge
            if (!exists(c, """
                SELECT 1 FROM Billing_Invoice
                WHERE bill_id=? AND payment_status='unpaid' FOR UPDATE
                """, billId)) {
                throw new SQLException("Invoice not found or already paid.");
            }
            change(c, """
                INSERT INTO Invoice_Item(bill_id, service_type, amount)
                VALUES (?, ?, ?)
                """, billId, serviceType, amount);
            return null;
        });
    }

    public void recordPayment(int billId, String method) throws SQLException {
        transaction(false, c -> {
            if (!exists(c, """
                SELECT 1 FROM Billing_Invoice
                WHERE bill_id=? AND payment_status='unpaid' FOR UPDATE
                """, billId)) {
                throw new SQLException("Invoice not found or already paid.");
            }
            if (!exists(c, """
                SELECT 1 FROM Invoice_Item WHERE bill_id=?
                GROUP BY bill_id HAVING SUM(amount)>0
                """, billId)) {
                throw new SQLException("Add at least one positive invoice item before payment.");
            }
            change(c, """
                UPDATE Billing_Invoice
                SET payment_status='paid', payment_method=?
                WHERE bill_id=?
                """, method, billId);
            return null;
        });
    }
}
