import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class TrainerDAO {

        private void bindProfile(PreparedStatement s, String first, String last, LocalDate dob, String gender, String email, String phone) throws SQLException {
            s.setString(1, first);
            s.setString(2, last);
            s.setObject(3, dob);
            s.setString(4, gender);
            s.setString(5, email);
            s.setString(6, phone);
        }

    /**
     * Finds a specified member's current goal and last metric and returns its string value.
     * @param firstName of member (case-insensitive)
     * @param lastName of member (case-insensitive)
     * @return the current goal and last metric of said member, or null if member does not exist.
     * @throws SQLException
     */
        public String memberGoalAndMetric(String firstName, String lastName) throws SQLException {
            String sql = "SELECT fg.*, lhm.* " +
                    "FROM Member m " +
                    "JOIN Latest_Health_Metric lhm ON m.member_id = lhm.member_id " +
                    "JOIN Fitness_Goal fg ON m.member_id = fg.member_id " +
                    "WHERE m.first_name = ? AND m.last_name = ?";
            try (Connection c = Database.connect();
                 PreparedStatement s = c.prepareStatement(sql)) {
                s.setString(1, firstName);
                s.setString(2, lastName);
                //go through Members table to find if member exists
                try (ResultSet r = s.executeQuery()) {
                    //if they do, return complete string of their current goal and last metric
                    if (r.next()) {
                        return "Last Health Metric:\n" +
                                "   Weight (kg): " + r.getFloat("weight_kg") + "\n" +
                                "   Body fat percentage: " + r.getFloat("body_fat_percentage") + "\n" +
                                "   Pace (min/km): " + r.getFloat("pace_min_per_km") + "\n" +
                                "   Heart rate (bpm): " + r.getInt("heart_rate_bpm") + "\n" +
                                "   Notes: " + r.getString("notes") + "\n" +
                                "   Recorded at: " + r.getTimestamp("recorded_at") + "\n" +
                                "\nFitness Goal:\n" +
                                "   Weight (kg): " + r.getFloat("target_weight_kg") + "\n" +
                                "   Body fat percentage: " + r.getFloat("body_fat_percentage") + "\n" +
                                "   Pace (min/km): " + r.getFloat("pace_min_per_km") + "\n" +
                                "   Other goal: " + r.getString("other_goal") + "\n" +
                                "   Status: " + r.getString("status") + "\n";
                    }
                    //if there is no member, return null
                    return null;
                }
            }
        }

        public void updateProfile(int id, String first, String last, LocalDate dob, String gender, String email, String phone) throws SQLException {
            try (Connection c = Database.connect();
                 PreparedStatement s = c.prepareStatement("""
                UPDATE Member
                SET first_name = ?, last_name = ?, dob = ?, gender = ?, email = ?, phone_number = ?
                WHERE member_id = ?
                """)) {
                bindProfile(s, first, last, dob, gender, email, phone);
                s.setInt(7, id);
                if (s.executeUpdate() != 1) {
                    throw new SQLException("Member not found.");
                }
            }
        }

        public void viewProfile(int id) throws SQLException {
            show("""
            SELECT member_id, first_name, last_name, dob, gender, email, phone_number
            FROM Member
            WHERE member_id = ?
            """, id);
        }

        public void viewFitnessGoal(int id) throws SQLException {
            show("""
            SELECT target_weight_kg, body_fat_percentage, pace_min_per_km, other_goal, status
            FROM Fitness_Goal
            WHERE member_id = ?
            """, id);
        }

        public void completeGoal(int id) throws SQLException {
            try (Connection c = Database.connect();
                 PreparedStatement s = c.prepareStatement("UPDATE Fitness_Goal SET status=\'complete\' WHERE member_id=?")) {
                s.setInt(1, id);
                if (s.executeUpdate() != 1) {
                    throw new SQLException("No goal found.");
                }
            }
        }

        public void viewHealthHistory(int id) throws SQLException {
            show("""
            SELECT recorded_at, weight_kg, height_cm, body_fat_percentage, pace_min_per_km, heart_rate_bpm, notes
            FROM Health_Metric
            WHERE member_id = ?
            ORDER BY recorded_at DESC, metric_id DESC
            """, id);
        }

        // Dashboard queries
        public void viewDashboard(int id) throws SQLException {
            System.out.println("\n===== MEMBER DASHBOARD =====");
            System.out.println("\n--- Latest health measurements ---");
            show("""
            SELECT recorded_at, weight_kg, height_cm, body_fat_percentage, pace_min_per_km, heart_rate_bpm, notes
            FROM Latest_Health_Metric
            WHERE member_id = ?
            """, id);
            System.out.println("\n--- Active goals and progress ---");
            show("SELECT g.target_weight_kg, h.weight_kg AS latest_weight_kg,\n       h.weight_kg-g.target_weight_kg AS weight_difference_kg,\n       g.body_fat_percentage AS target_body_fat,\n       h.body_fat_percentage AS latest_body_fat,\n       h.body_fat_percentage-g.body_fat_percentage AS body_fat_difference,\n       g.pace_min_per_km AS target_pace,\n       h.pace_min_per_km AS latest_pace,\n       h.pace_min_per_km-g.pace_min_per_km AS pace_difference,\n       g.other_goal,g.status\nFROM Fitness_Goal g LEFT JOIN Latest_Health_Metric h\n    ON g.member_id=h.member_id\nWHERE g.member_id=? AND g.status=\'in progress\'\n", id);
            System.out.println("Differences are latest measurement minus target.");
            System.out.println("\n--- Past class participation ---");
            show("SELECT COUNT(*) AS classes_attended\nFROM Class_Registration cr JOIN Group_Fitness_Class gc\n    ON cr.class_id=gc.class_id\nWHERE cr.member_id=? AND cr.attended=TRUE\n    AND gc.end_at<=LOCALTIMESTAMP AND gc.status<>\'cancelled\'\n", id);
            System.out.println("\n--- Upcoming personal training sessions ---");
            show("SELECT p.session_id,t.first_name || \' \' || t.last_name AS trainer,\n       r.room_name,p.start_at,p.end_at,p.status\nFROM PT_Session p JOIN Trainer t ON p.trainer_id=t.trainer_id\n    JOIN Room r ON p.room_id=r.room_id\nWHERE p.member_id=? AND p.status=\'scheduled\'\n    AND p.start_at>=LOCALTIMESTAMP\nORDER BY p.start_at,p.session_id\n", id);
        }

        private void show(String sql, int id) throws SQLException {
            try (Connection c = Database.connect();
                 PreparedStatement s = c.prepareStatement(sql)) {
                s.setInt(1, id);
                try (ResultSet r = s.executeQuery()) {
                    ResultSetMetaData m = r.getMetaData();
                    boolean found = false;
                    while (r.next()) {
                        found = true;
                        System.out.println("--------------------");
                        for (int i = 1; i <= m.getColumnCount(); i++) {
                            Object v = r.getObject(i);
                            System.out.println(m.getColumnLabel(i) + ": " + (v == null ? "Not provided" : v));
                        }
                    }
                    if (!found) System.out.println("No records found.");
                }
            }
        }

        private interface Work {

            void run(Connection c) throws SQLException;
        }

        // Scheduling transactions: use a consistent lock order across roles.
        private void transaction(Work work) throws SQLException {
            try (Connection c = Database.connect()) {
                c.setAutoCommit(false);
                try {
                    try (Statement s = c.createStatement()) {
                        s.execute("""
                        LOCK TABLE Trainer_Availability, Room, Group_Fitness_Class, PT_Session, Class_Registration IN SHARE ROW EXCLUSIVE MODE
                        """);
                    }
                    work.run(c);
                    c.commit();
                } catch (SQLException | RuntimeException e) {
                    c.rollback();
                    throw e;
                }
            }
        }

        private PreparedStatement bind(Connection c, String sql, Object... args) throws SQLException {
            PreparedStatement s = c.prepareStatement(sql);
            try {
                for (int i = 0; i < args.length; i++) s.setObject(i + 1, args[i]);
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

        private void list(String sql, Object... args) throws SQLException {
            try (Connection c = Database.connect();
                 PreparedStatement s = bind(c, sql, args);
                 ResultSet r = s.executeQuery()) {
                ResultSetMetaData m = r.getMetaData();
                boolean found = false;
                while (r.next()) {
                    found = true;
                    System.out.println("--------------------");
                    for (int i = 1; i <= m.getColumnCount(); i++) System.out.println(m.getColumnLabel(i) + ": " + r.getObject(i));
                }
                if (!found) System.out.println("No records found.");
            }
        }

        // Personal training scheduling
        public void listAvailability() throws SQLException {
            list("""
            SELECT t.trainer_id, t.first_name, t.last_name, t.specialization, a.start_at, a.end_at
            FROM Trainer t
            JOIN Trainer_Availability a USING(trainer_id)
            WHERE a.end_at > LOCALTIMESTAMP
            ORDER BY t.trainer_id, a.start_at
            """);
            list("SELECT room_id,room_name,capacity FROM Room WHERE status=\'available\' AND capacity>=2 ORDER BY room_id");
        }

        public void listSessions(int id) throws SQLException {
            list("SELECT p.session_id,t.first_name || \' \' || t.last_name AS trainer,r.room_name,p.start_at,p.end_at,p.status FROM PT_Session p JOIN Trainer t USING(trainer_id) JOIN Room r USING(room_id) WHERE p.member_id=? ORDER BY p.start_at", id);
        }

        // Check the entire interval for availability and overlapping bookings.
        private void validateSlot(Connection c, int member, int trainer, int room, LocalDateTime start, LocalDateTime end, int excluded) throws SQLException {
            if (!exists(c, """
            SELECT 1
            WHERE CAST(? AS timestamp)>LOCALTIMESTAMP
            AND CAST(? AS timestamp)>CAST(? AS timestamp)
            """, start, end, start)) {
                throw new SQLException("Choose a future start and a later end.");
            }
            if (!exists(c, """
            SELECT 1
            FROM Trainer_Availability
            WHERE trainer_id = ?
            AND start_at <= ?
            AND end_at >= ?
            """, trainer, start, end)) {
                throw new SQLException("Trainer is unavailable for the entire requested interval.");
            }
            if (!exists(c, "SELECT 1 FROM Room WHERE room_id=? AND status=\'available\' AND capacity>=2", room)) {
                throw new SQLException("Room unavailable or too small for member and trainer.");
            }
            if (exists(c, "SELECT 1 FROM PT_Session WHERE status=\'scheduled\' AND session_id<>? AND start_at<? AND end_at>? AND (member_id=? OR trainer_id=? OR room_id=?)", excluded, end, start, member, trainer, room)) {
                throw new SQLException("Conflicting PT session for member, trainer or room.");
            }
            if (exists(c, "SELECT 1 FROM Group_Fitness_Class g WHERE g.status=\'scheduled\' AND g.start_at<? AND g.end_at>? AND (g.trainer_id=? OR g.room_id=? OR EXISTS(SELECT 1 FROM Class_Registration cr WHERE cr.class_id=g.class_id AND cr.member_id=?))", end, start, trainer, room, member)) {
                throw new SQLException("Conflicting group class for member, trainer or room.");
            }
        }

        public void bookSession(int member, int trainer, int room, LocalDateTime start, LocalDateTime end) throws SQLException {
            transaction((c)->{
                validateSlot(c, member, trainer, room, start, end, 0);
                change(c, """
                INSERT INTO PT_Session(member_id, trainer_id, room_id, start_at, end_at)
                VALUES(?, ?, ?, ?, ?)
                """, member, trainer, room, start, end);
            });
        }

        public void rescheduleSession(int member, int session, int trainer, int room, LocalDateTime start, LocalDateTime end) throws SQLException {
            transaction((c)->{
                if (!exists(c, "SELECT 1 FROM PT_Session WHERE session_id=? AND member_id=? AND status=\'scheduled\' AND start_at>LOCALTIMESTAMP", session, member)) {
                    throw new SQLException("Only your upcoming scheduled sessions can be changed.");
                }
                validateSlot(c, member, trainer, room, start, end, session);
                change(c, """
                UPDATE PT_Session
                SET trainer_id = ?, room_id = ?, start_at = ?, end_at = ?
                WHERE session_id = ?
                AND member_id = ?
                """, trainer, room, start, end, session, member);
            });
        }

        public void cancelSession(int member, int session) throws SQLException {
            transaction((c)->change(c, "UPDATE PT_Session SET status=\'cancelled\' WHERE member_id=? AND session_id=? AND status=\'scheduled\' AND start_at>LOCALTIMESTAMP", member, session));
        }

        // Group fitness class registration
        public void listClasses() throws SQLException {
            list("SELECT g.class_id,g.class_name,t.first_name || \' \' || t.last_name AS trainer,r.room_name,g.start_at,g.end_at,g.class_capacity,LEAST(g.class_capacity,r.capacity)-COUNT(cr.member_id) AS remaining FROM Group_Fitness_Class g JOIN Trainer t USING(trainer_id) JOIN Room r USING(room_id) LEFT JOIN Class_Registration cr USING(class_id) WHERE g.status=\'scheduled\' AND g.start_at>LOCALTIMESTAMP AND r.status=\'available\' GROUP BY g.class_id,t.trainer_id,r.room_id ORDER BY g.start_at");
        }

        public void listRegistrations(int member) throws SQLException {
            list("""
            SELECT g.class_id, g.class_name, g.start_at, g.end_at, g.status, cr.attended
            FROM Class_Registration cr
            JOIN Group_Fitness_Class g USING(class_id)
            WHERE cr.member_id = ?
            ORDER BY g.start_at
            """, member);
        }

        public void registerClass(int member, int classId) throws SQLException {
            transaction((c)->{
                if (exists(c, """
                SELECT 1
                FROM Class_Registration
                WHERE member_id = ?
                AND class_id = ?
                """, member, classId)) {
                    throw new SQLException("Already registered.");
                }
                if (!exists(c, "SELECT 1 FROM Group_Fitness_Class g JOIN Room r USING(room_id) WHERE g.class_id=? AND g.status=\'scheduled\' AND g.start_at>LOCALTIMESTAMP AND r.status=\'available\' AND g.class_capacity<=r.capacity AND (SELECT COUNT(*) FROM Class_Registration cr WHERE cr.class_id=g.class_id)<g.class_capacity", classId)) {
                    throw new SQLException("Class unavailable, full or room capacity invalid.");
                }
                if (!exists(c, """
                SELECT 1
                FROM Group_Fitness_Class g
                JOIN Trainer_Availability a USING(trainer_id)
                WHERE g.class_id = ?
                AND a.start_at <= g.start_at
                AND a.end_at >= g.end_at
                """, classId)) {
                    throw new SQLException("Class trainer unavailable.");
                }
                if (exists(c, "SELECT 1 FROM Group_Fitness_Class g JOIN PT_Session p ON p.start_at<g.end_at AND p.end_at>g.start_at WHERE g.class_id=? AND p.status=\'scheduled\' AND (p.member_id=? OR p.trainer_id=g.trainer_id OR p.room_id=g.room_id)", classId, member)) {
                    throw new SQLException("Conflicting PT session.");
                }
                if (exists(c, "SELECT 1 FROM Group_Fitness_Class g JOIN Group_Fitness_Class other ON other.class_id<>g.class_id AND other.start_at<g.end_at AND other.end_at>g.start_at WHERE g.class_id=? AND other.status=\'scheduled\' AND (other.trainer_id=g.trainer_id OR other.room_id=g.room_id OR EXISTS(SELECT 1 FROM Class_Registration cr WHERE cr.class_id=other.class_id AND cr.member_id=?))", classId, member)) {
                    throw new SQLException("Conflicting group class.");
                }
                change(c, """
                INSERT INTO Class_Registration(member_id, class_id)
                VALUES(?, ?)
                """, member, classId);
            });
        }

        public void withdrawClass(int member, int classId) throws SQLException {
            transaction((c)->change(c, "DELETE FROM Class_Registration cr USING Group_Fitness_Class g WHERE cr.class_id=g.class_id AND cr.member_id=? AND cr.class_id=? AND g.status=\'scheduled\' AND g.start_at>LOCALTIMESTAMP AND NOT cr.attended", member, classId));
        }
}
