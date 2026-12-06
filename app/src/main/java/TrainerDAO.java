import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * TrainerDAO reads and writes to the database tables pertaining to trainers' functions.
 *
 * @author Shivaani Thyagarajah
 * @version 2026-12-08
 */

public class TrainerDAO {

    // A member is assigned through a non-cancelled PT session or a registration in a non-cancelled class.
    private static final String CLIENT = """
        (EXISTS (SELECT 1 FROM PT_Session p WHERE p.member_id=m.member_id
            AND p.trainer_id=? AND p.status<>'cancelled')
         OR EXISTS (SELECT 1 FROM Class_Registration cr JOIN Group_Fitness_Class g USING(class_id)
            WHERE cr.member_id=m.member_id AND g.trainer_id=? AND g.status<>'cancelled'))
        """;
    /**
     * Finds assigned members by first and last name (case-insensitive).
     * @param trainerId ID of the trainer
     * @param first first name of the member
     * @param last last name of the member
     * @return the matching member IDs, or an empty list if there are no matches
     * @throws SQLException
     */
    public List<Integer> findAssignedMembers(int trainerId, String first, String last) throws SQLException {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT m.member_id FROM Member m WHERE lower(m.first_name)=lower(?) AND lower(m.last_name)=lower(?) AND " + CLIENT + " ORDER BY m.member_id";
        try (Connection c=Database.connect(); PreparedStatement s=c.prepareStatement(sql)) {
            s.setString(1, first); s.setString(2, last); s.setInt(3, trainerId); s.setInt(4, trainerId);
            try (ResultSet r=s.executeQuery()) { while (r.next()) ids.add(r.getInt(1)); }
        }
        return ids;
    }

    /**
     * Finds a specified member's current fitness goal and latest health metric
     * and returns their values for display.
     * @param trainerId ID of the trainer
     * @param memberId ID of the member
     * @return the member details, or a message if the member is not assigned to the trainer
     * @throws SQLException
     */
    public String memberDetails(int trainerId, int memberId) throws SQLException {
        String sql = """
            SELECT m.member_id,m.first_name,m.last_name,
                fg.member_id AS goal_exists,fg.target_weight_kg,fg.target_body_fat_percentage,
                fg.target_pace_min_per_km,fg.other_goal,fg.status AS goal_status,
                h.metric_id,h.weight_kg,h.body_fat_percentage,h.pace_min_per_km,h.heart_rate_bpm,h.notes,h.recorded_at
            FROM Member m LEFT JOIN Fitness_Goal fg USING(member_id)
            LEFT JOIN Latest_Health_Metric h USING(member_id)
            WHERE m.member_id=? AND
            """ + CLIENT;
        try (Connection c=Database.connect(); PreparedStatement s=c.prepareStatement(sql)) {
            s.setInt(1,memberId); s.setInt(2,trainerId); s.setInt(3,trainerId);
            try (ResultSet r=s.executeQuery()) {
                if (!r.next()) return "No assigned member found.";
                StringBuilder out=new StringBuilder("\n--- MEMBER ---\n");
                for (String col : List.of("member_id","first_name","last_name")) out.append(Display.field(col,r.getObject(col))).append('\n');
                out.append("\n--- FITNESS GOAL ---\n");
                if (r.getObject("goal_exists")==null) out.append("No goal recorded.\n");
                else for (String col : List.of("target_weight_kg","target_body_fat_percentage","target_pace_min_per_km","other_goal","goal_status")) out.append(Display.field(col,r.getObject(col))).append('\n');
                out.append("\n--- LATEST HEALTH METRIC ---\n");
                if (r.getObject("metric_id")==null) out.append("No measurements recorded.\n");
                else for (String col : List.of("weight_kg","body_fat_percentage","pace_min_per_km","heart_rate_bpm","notes","recorded_at")) out.append(Display.field(col,r.getObject(col))).append('\n');
                return out.toString();
            }
        }
    }

    /**
     * Finds a specified trainer's assigned PT sessions and returns a list of each session and its values.
     * @param trainer_id
     * @return the PT sessions in order of start time, or an empty list if there are none
     * @throws SQLException
     */
    public List<PTSession> viewPTSessions(int trainer_id) throws SQLException {
        List<PTSession> sessions = new ArrayList<>();
        String sql = "SELECT * FROM PT_Session WHERE trainer_id = ? ORDER BY start_at";
        try (Connection c = Database.connect();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setInt(1, trainer_id);

            //find any PT sessions with the trainer's ID
            try (ResultSet r = s.executeQuery()) {
                //for each match, add the PT session to the list
                while (r.next()) {
                    PTSession pts = new PTSession();
                    pts.setSessionID(r.getInt("session_id"));
                    pts.setRoomID(r.getInt("room_id"));
                    pts.setMemberID(r.getInt("member_id"));
                    pts.setStartAt(r.getTimestamp("start_at"));
                    pts.setEndAt(r.getTimestamp("end_at"));
                    pts.setStatus(r.getString("status"));
                    sessions.add(pts);
                }
            }
        }
        return sessions;
    }

    /**
     * Finds a specified trainer's assigned group fitness classes and returns a list of each class and its values.
     * @param trainer_id
     * @return the classes in order of start time, or an empty list if there are none
     * @throws SQLException
     */
    public List<GroupFitnessClass> viewGroupClasses(int trainer_id) throws SQLException {
        List<GroupFitnessClass> classes = new ArrayList<>();
        String sql = "SELECT * FROM Group_Fitness_Class WHERE trainer_id = ? ORDER BY start_at";
        try (Connection c = Database.connect();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setInt(1, trainer_id);

            //find any group fitness classes with the trainer's ID
            try (ResultSet r = s.executeQuery()) {
                //for each match, add the class to the list
                while (r.next()) {
                    GroupFitnessClass gfc = new GroupFitnessClass();
                    gfc.setClassID(r.getInt("class_id"));
                    gfc.setClassName(r.getString("class_name"));
                    gfc.setRoomID(r.getInt("room_id"));
                    gfc.setStartAt(r.getTimestamp("start_at"));
                    gfc.setEndAt(r.getTimestamp("end_at"));
                    gfc.setStatus(r.getString("status"));
                    gfc.setCapacity(r.getInt("class_capacity"));
                    classes.add(gfc);
                }
            }
        }
        return classes;
    }

    /**
     * Sets availability of a trainer if the start is in the future,
     * the end is after the start, and the time does not overlap with existing availability.
     * @param trainerId ID of the trainer
     * @param start start time of the availability period
     * @param end end time of the availability period
     * @return the new availability ID
     * @throws SQLException if the time is invalid, overlaps, or cannot be saved
     */
    public int setAvailability(int trainerId, java.time.LocalDateTime start, java.time.LocalDateTime end) throws SQLException {
        try (Connection c=Database.connect()) {
            c.setAutoCommit(false);
            try {
                //lock the scheduling tables until the availability is saved or the transaction is rolled back
                try (Statement st=c.createStatement()) {
                    st.execute("LOCK TABLE Trainer_Availability, Room, Group_Fitness_Class, PT_Session, Class_Registration IN SHARE ROW EXCLUSIVE MODE");
                }
                try (PreparedStatement s=c.prepareStatement("SELECT CAST(? AS timestamp)>LOCALTIMESTAMP AND CAST(? AS timestamp)>CAST(? AS timestamp)")) {
                    s.setObject(1,start); s.setObject(2,end); s.setObject(3,start);
                    try (ResultSet r=s.executeQuery()) { r.next(); if (!r.getBoolean(1)) throw new SQLException("Choose a future start and an end after the start."); }
                }
                //check if the time overlaps with an existing availability period
                try (PreparedStatement s=c.prepareStatement("SELECT 1 FROM Trainer_Availability WHERE trainer_id=? AND start_at<? AND end_at>?")) {
                    s.setInt(1,trainerId); s.setObject(2,end); s.setObject(3,start);
                    try (ResultSet r=s.executeQuery()) { if (r.next()) throw new SQLException("Availability overlaps an existing availability period."); }
                }
                int id;
                try (PreparedStatement s=c.prepareStatement("INSERT INTO Trainer_Availability(trainer_id,start_at,end_at) VALUES (?,?,?) RETURNING availability_id")) {
                    s.setInt(1,trainerId); s.setObject(2,start); s.setObject(3,end);
                    try (ResultSet r=s.executeQuery()) { if (!r.next()) throw new SQLException("Unable to save availability."); id=r.getInt(1); }
                }
                c.commit(); return id;
            } catch (SQLException | RuntimeException e) { c.rollback(); throw e; }
        }
    }

    /**
     * Outputs the trainer's availability periods in order of start time.
     */
    public void listAvailability(int trainerId) throws SQLException {
        try (Connection c=Database.connect(); PreparedStatement s=c.prepareStatement("SELECT availability_id,start_at,end_at FROM Trainer_Availability WHERE trainer_id=? ORDER BY start_at")) {
            s.setInt(1,trainerId);
            try (ResultSet r=s.executeQuery()) {
                boolean found=false;
                while (r.next()) {
                    found=true; System.out.println("--------------------");
                    for (String col : List.of("availability_id","start_at","end_at")) System.out.println(Display.field(col,r.getObject(col)));
                }
                if (!found) System.out.println("No availability recorded.");
            }
        }
    }

    /**
     * Checks to see if a trainer's ID exists in the DBMS.
     * @param trainer_id
     * @return true if trainer is registered, false if not
     * @throws SQLException
     */
    public boolean trainerIsRegistered(int trainer_id) throws SQLException {
        String sql = """
            SELECT EXISTS (
            SELECT 1 FROM Trainer
            WHERE trainer_id = ?)
        """;
        try (Connection c = Database.connect();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setInt(1, trainer_id);
            //if trainer exists, return true, otherwise return false
            try (ResultSet r = s.executeQuery()) {
                if (r.next()) {
                    return r.getBoolean(1);
                }
            }
        }
        return false;
    }


}
