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

    /**
     * Finds a specified member's current fitness goal and returns its values.
     * @param firstName of member (case-insensitive)
     * @param lastName of member (case-insensitive)
     * @return the current goal of said member, or null if member does not exist.
     * @throws SQLException
     */
    public FitnessGoal viewFitnessGoal(String firstName, String lastName) throws SQLException {
        String sql = "SELECT fg.* " +
                "FROM Member m " +
                "JOIN Fitness_Goal fg ON m.member_id = fg.member_id " +
                "WHERE m.first_name = ? AND m.last_name = ?";
        try (Connection c = Database.connect();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, firstName);
            s.setString(2, lastName);

            //go through Member table to find any goals with the member's name
            try (ResultSet r = s.executeQuery()) {
                //for the first (and only) match, add the PT session to the array
                if (r.next()) {
                    FitnessGoal goal = new FitnessGoal();
                    goal.setMemberID(r.getInt("member_id"));
                    goal.setTargetWeight(r.getFloat("target_weight_kg"));
                    goal.setTargetBFP(r.getFloat("target_body_fat_percentage"));
                    goal.setTargetPace(r.getFloat("target_pace_min_per_km"));
                    goal.setOtherGoal(r.getString("other_goal"));
                    goal.setStatus(r.getString("status"));
                    return goal;
                }
                //if there is no match, return null
                return null;
            }
        }
    }

    /**
     * Finds a specified member's last health metric and returns its values.
     * @param firstName of member (case-insensitive)
     * @param lastName of member (case-insensitive)
     * @return the last metric of said member, or null if member does not exist.
     * @throws SQLException
     */
    public HealthMetric viewLatestHealthMetric(String firstName, String lastName) throws SQLException {
        String sql = "SELECT lhm.* " +
                "FROM Member m " +
                "JOIN Latest_Health_Metric lhm ON m.member_id = lhm.member_id " +
                "WHERE m.first_name = ? AND m.last_name = ?";
        try (Connection c = Database.connect();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, firstName);
            s.setString(2, lastName);

            //go through Member table to find any goals with the member's name
            try (ResultSet r = s.executeQuery()) {
                //for the first (and only) match, add the PT session to the array
                if (r.next()) {
                    HealthMetric metric = new HealthMetric();
                    metric.setMetricID(r.getInt("metric_id"));
                    metric.setMemberID(r.getInt("member_id"));
                    metric.setWeight(r.getFloat("weight_kg"));
                    metric.setBfp(r.getFloat("body_fat_percentage"));
                    metric.setPace(r.getFloat("pace_min_per_km"));
                    metric.setNotes(r.getString("notes"));
                    metric.setRecordedAt(r.getTimestamp("recorded_at"));
                    return metric;
                }
                //if there is no match, return null
                return null;
            }
        }
    }

    /**
     * Finds a specified trainer's assigned PT sessions and returns a list of each session and its values.
     * @param trainer_id
     * @return the PT sessions said trainer in a list, or null list if trainer does not exist.
     * @throws SQLException
     */
    public List<PTSession> viewPTSessions(int trainer_id) throws SQLException {
        List<PTSession> sessions = new ArrayList<>();
        String sql = "SELECT * FROM PT_Session WHERE trainer_id = ?";
        try (Connection c = Database.connect();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setInt(1, trainer_id);

            //go through Trainer table to find any sessions with the trainer's ID
            try (ResultSet r = s.executeQuery()) {
                //for each match, add the PT session to the array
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
     * @return the classes of said trainer in a list, or null list if trainer does not exist.
     * @throws SQLException
     */
    public List<GroupFitnessClass> viewGroupClasses(int trainer_id) throws SQLException {
        List<GroupFitnessClass> classes = new ArrayList<>();
        String sql = "SELECT * FROM Group_Fitness_Class WHERE trainer_id = ?";
        try (Connection c = Database.connect();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setInt(1, trainer_id);

            //go through Trainer table to find any classes with the trainer's ID
            try (ResultSet r = s.executeQuery()) {
                //for each match, add the class to the array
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
     * Registers a new group fitness class created by a trainer
     * if it does not overlap with said trainer's other classes or PT sessions.
     * @param trainer_id
     * @return class ID number, or -1 if class is invalid
     * @throws SQLException
     */
    public int setGroupClass(int trainer_id, GroupFitnessClass gfc) throws SQLException {
        //if time is overlapping with another class/session, return invalid class ID
        if (isOverlapping(trainer_id, gfc.getStartAt(), gfc.getEndAt())) {
            return -1;
        }

        //try to insert new class into Group_Fitness_Class table
        String sql = "INSERT INTO Group_Fitness_Class (class_name, trainer_id, room_id, start_at, end_at, status, class_capacity) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                "RETURNING class_id";
        try (Connection c = Database.connect();
             PreparedStatement s = c.prepareStatement(sql)) {
                s.setString(1, gfc.getClassName());
                s.setInt(2, trainer_id);
                s.setInt(3, gfc.getRoomID());
                s.setTimestamp(4, gfc.getStartAt());
                s.setTimestamp(5, gfc.getEndAt());
                s.setString(6, gfc.getStatus());
                s.setInt(7, gfc.getCapacity());
            //if insertion worked, return class ID
            try (ResultSet r = s.executeQuery()) {
                if (r.next()) {
                    return r.getInt(1);
                }
            }
        }
        throw new SQLException("Registration failed.");
    }

    /**
     * Registers a new PT session created by a trainer
     * if it does not overlap with said trainer's other classes or PT sessions.
     * @param trainer_id
     * @return session ID number, or -1 if class is invalid
     * @throws SQLException
     */
    public int setPTSession(int trainer_id, PTSession pts) throws SQLException {
        //if time is overlapping with another class/session, return invalid class ID
        if (isOverlapping(trainer_id, pts.getStartAt(), pts.getEndAt())) {
            return -1;
        }

        //try to insert new session into PT_Session table
        String sql = "INSERT INTO PT_Session (room_id, trainer_id, member_id, start_at, end_at, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                "RETURNING class_id";
        try (Connection c = Database.connect();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setInt(1, pts.getRoomID());
            s.setInt(2, trainer_id);
            s.setInt(3, pts.getMemberID());
            s.setTimestamp(4, pts.getStartAt());
            s.setTimestamp(5, pts.getEndAt());
            s.setString(6, pts.getStatus());
            //if insertion worked, return session ID
            try (ResultSet r = s.executeQuery()) {
                if (r.next()) {
                    return r.getInt(1);
                }
            }
        }
        //if insertion did not work, throw exception
        throw new SQLException("Registration failed.");
    }

    /**
     * Checks if the time period of a trainer's new class/session overlaps with any of said trainer's
     * other classes or sessions. Includes equal starting or ending timestamps as overlapping.
     * @param trainer_id
     * @param newStartAt - start time of class/session
     * @param newEndAt - end time of class/session
     * @return true if time is overlapping, false if not
     * @throws SQLException
     */
    private boolean isOverlapping(int trainer_id, Timestamp newStartAt, Timestamp newEndAt) throws SQLException {
        List<GroupFitnessClass> classes = viewGroupClasses(trainer_id);
        List<PTSession> sessions = viewPTSessions(trainer_id);
        Timestamp currStartAt, currEndAt;

        //if trainer already has at least one class or at least one PT session
        if (!(classes.isEmpty() && sessions.isEmpty())) {
            //check each class to make sure there are no time overlaps nor equal ends with the new class
            for (GroupFitnessClass c : classes) {
                currStartAt = c.getStartAt();
                currEndAt = c.getEndAt();
                //if overlap without equal ends occurs, return true
                if (newStartAt.after(currEndAt) && newEndAt.before(currStartAt)) {
                    return true;
                //if equal end occurs, return true
                } else if (newStartAt.equals(currStartAt) || newStartAt.equals(currEndAt) || newEndAt.equals(currStartAt) || newEndAt.equals(currEndAt)) {
                    return true;
                }
            }
            //check each session for overlaps too
            for (PTSession s : sessions) {
                currStartAt = s.getStartAt();
                currEndAt = s.getEndAt();
                //if overlap without equal ends occurs, return true
                if (newStartAt.after(currEndAt) && newEndAt.before(currStartAt)) {
                    return true;
                //if equal end occurs, return true
                } else if (newStartAt.equals(currStartAt) || newStartAt.equals(currEndAt) || newEndAt.equals(currStartAt) || newEndAt.equals(currEndAt)) {
                    return true;
                }
            }
        }
        //if no overlaps, return false
        return false;
    }

}
