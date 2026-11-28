import java.sql.*;
import java.time.LocalDate;
import java.math.BigDecimal;

public class MemberDAO {
    public int registerMember(String first, String last, LocalDate dob, String gender, String email, String phone) throws SQLException {
        String sql = "INSERT INTO Member(first_name,last_name,dob,gender,email,phone_number) VALUES (?,?,?,?,?,?) RETURNING member_id";
        try (Connection c = Database.connect(); PreparedStatement s = c.prepareStatement(sql)) {
            bindProfile(s, first,last,dob,gender,email,phone);
            try (ResultSet r = s.executeQuery()) { if (r.next()) return r.getInt(1); }
        }
        throw new SQLException("Registration failed.");
    }
    private void bindProfile(PreparedStatement s,String first,String last,LocalDate dob,String gender,String email,String phone) throws SQLException {
        s.setString(1,first); s.setString(2,last); s.setObject(3,dob); s.setString(4,gender); s.setString(5,email); s.setString(6,phone);
    }
    public boolean memberExists(int id) throws SQLException {
        try (Connection c=Database.connect(); PreparedStatement s=c.prepareStatement("SELECT 1 FROM Member WHERE member_id=?")) {
            s.setInt(1,id); try(ResultSet r=s.executeQuery()){return r.next();}
        }
    }
    public void updateProfile(int id,String first,String last,LocalDate dob,String gender,String email,String phone) throws SQLException {
        try(Connection c=Database.connect(); PreparedStatement s=c.prepareStatement("UPDATE Member SET first_name=?,last_name=?,dob=?,gender=?,email=?,phone_number=? WHERE member_id=?")) {
            bindProfile(s,first,last,dob,gender,email,phone); s.setInt(7,id);
            if(s.executeUpdate()!=1) throw new SQLException("Member not found.");
        }
    }
    public void viewProfile(int id) throws SQLException {
        show("SELECT member_id,first_name,last_name,dob,gender,email,phone_number FROM Member WHERE member_id=?",id);
    }
    public void saveFitnessGoal(int id,BigDecimal weight,BigDecimal fat,BigDecimal pace,String other,String status) throws SQLException {
        String sql="""
            INSERT INTO Fitness_Goal(member_id,target_weight_kg,body_fat_percentage,pace_min_per_km,other_goal,status)
            VALUES (?,?,?,?,?,?) ON CONFLICT(member_id) DO UPDATE SET
            target_weight_kg=EXCLUDED.target_weight_kg, body_fat_percentage=EXCLUDED.body_fat_percentage,
            pace_min_per_km=EXCLUDED.pace_min_per_km, other_goal=EXCLUDED.other_goal,status=EXCLUDED.status
            """;
        try(Connection c=Database.connect(); PreparedStatement s=c.prepareStatement(sql)) {
            s.setInt(1,id); s.setBigDecimal(2,weight); s.setBigDecimal(3,fat); s.setBigDecimal(4,pace); s.setString(5,other); s.setString(6,status); s.executeUpdate();
        }
    }
    public void viewFitnessGoal(int id) throws SQLException { show("SELECT target_weight_kg,body_fat_percentage,pace_min_per_km,other_goal,status FROM Fitness_Goal WHERE member_id=?",id); }
    public void completeGoal(int id) throws SQLException {
        try(Connection c=Database.connect(); PreparedStatement s=c.prepareStatement("UPDATE Fitness_Goal SET status='complete' WHERE member_id=?")) {
            s.setInt(1,id); if(s.executeUpdate()!=1) throw new SQLException("No goal found.");
        }
    }
    public void recordHealthMetric(int id,BigDecimal weight,BigDecimal height,BigDecimal fat,BigDecimal pace,Integer heart,String notes) throws SQLException {
        String sql="INSERT INTO Health_Metric(member_id,weight_kg,height_cm,body_fat_percentage,pace_min_per_km,heart_rate_bpm,notes) VALUES (?,?,?,?,?,?,?)";
        try(Connection c=Database.connect(); PreparedStatement s=c.prepareStatement(sql)) {
            s.setInt(1,id); s.setBigDecimal(2,weight); s.setBigDecimal(3,height); s.setBigDecimal(4,fat); s.setBigDecimal(5,pace); s.setObject(6,heart,Types.INTEGER); s.setString(7,notes); s.executeUpdate();
        }
    }
    public void viewHealthHistory(int id) throws SQLException {
        show("SELECT recorded_at,weight_kg,height_cm,body_fat_percentage,pace_min_per_km,heart_rate_bpm,notes FROM Health_Metric WHERE member_id=? ORDER BY recorded_at DESC,metric_id DESC",id);
    }
    public void viewDashboard(int id) throws SQLException {
        System.out.println("\n===== MEMBER DASHBOARD =====");
        System.out.println("\n--- Latest health measurements ---");
        show("SELECT recorded_at,weight_kg,height_cm,body_fat_percentage,pace_min_per_km,heart_rate_bpm,notes FROM Latest_Health_Metric WHERE member_id=?", id);
        System.out.println("\n--- Active goals and progress ---");
        show("""
            SELECT g.target_weight_kg, h.weight_kg AS latest_weight_kg,
                   h.weight_kg-g.target_weight_kg AS weight_difference_kg,
                   g.body_fat_percentage AS target_body_fat,
                   h.body_fat_percentage AS latest_body_fat,
                   h.body_fat_percentage-g.body_fat_percentage AS body_fat_difference,
                   g.pace_min_per_km AS target_pace,
                   h.pace_min_per_km AS latest_pace,
                   h.pace_min_per_km-g.pace_min_per_km AS pace_difference,
                   g.other_goal,g.status
            FROM Fitness_Goal g LEFT JOIN Latest_Health_Metric h
                ON g.member_id=h.member_id
            WHERE g.member_id=? AND g.status='in progress'
            """, id);
        System.out.println("Differences are latest measurement minus target.");
        System.out.println("\n--- Past class participation ---");
        show("""
            SELECT COUNT(*) AS classes_attended
            FROM Class_Registration cr JOIN Group_Fitness_Class gc
                ON cr.class_id=gc.class_id
            WHERE cr.member_id=? AND cr.attended=TRUE
                AND gc.end_at<=LOCALTIMESTAMP AND gc.status<>'cancelled'
            """, id);
        System.out.println("\n--- Upcoming personal training sessions ---");
        show("""
            SELECT p.session_id,t.first_name || ' ' || t.last_name AS trainer,
                   r.room_name,p.start_at,p.end_at,p.status
            FROM PT_Session p JOIN Trainer t ON p.trainer_id=t.trainer_id
                JOIN Room r ON p.room_id=r.room_id
            WHERE p.member_id=? AND p.status='scheduled'
                AND p.start_at>=LOCALTIMESTAMP
            ORDER BY p.start_at,p.session_id
            """, id);
    }
    private void show(String sql,int id) throws SQLException {
        try(Connection c=Database.connect(); PreparedStatement s=c.prepareStatement(sql)) {
            s.setInt(1,id); try(ResultSet r=s.executeQuery()) {
                ResultSetMetaData m=r.getMetaData(); boolean found=false;
                while(r.next()) { found=true; System.out.println("--------------------"); for(int i=1;i<=m.getColumnCount();i++){Object v=r.getObject(i); System.out.println(m.getColumnLabel(i)+": "+(v==null?"Not provided":v));} }
                if(!found) System.out.println("No records found.");
            }
        }
    }
}
