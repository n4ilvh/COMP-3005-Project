import java.sql.*;
import java.util.ArrayList;
import java.util.List;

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
     * @param id of trainer
     * @return the PT sessions said trainer in a list, or null list if trainer does not exist.
     * @throws SQLException
     */
    public List<PTSession> viewPTSessions(int id) throws SQLException {
        List<PTSession> sessions = new ArrayList<>();
        String sql = "SELECT * FROM PT_Session WHERE trainer_id = ?";
        try (Connection c = Database.connect();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setInt(1, id);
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
     * @param id of trainer
     * @return the classes of said trainer in a list, or null list if trainer does not exist.
     * @throws SQLException
     */
    public List<GroupFitnessClass> viewGroupClasses(int id) throws SQLException {
        List<GroupFitnessClass> classes = new ArrayList<>();
        String sql = "SELECT * FROM Group_Fitness_Class WHERE trainer_id = ?";
        try (Connection c = Database.connect();
             PreparedStatement s = c.prepareStatement(sql)) {
            s.setInt(1, id);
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

}
