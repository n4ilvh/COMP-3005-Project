import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/** Trainer operations and input validation. */
public class TrainerService {
    private final TrainerDAO dao = new TrainerDAO();

    public boolean trainerIsRegistered(int id) throws SQLException {
        return dao.trainerIsRegistered(id);
    }
    public int setAvailability(int id, LocalDateTime start, LocalDateTime end) throws SQLException {
        Validation.timeRange(start, end);
        return dao.setAvailability(id, start, end);
    }
    public void listAvailability(int id) throws SQLException { dao.listAvailability(id); }
    public String scheduleView(int id) throws SQLException {
        List<PTSession> sessions=dao.viewPTSessions(id);
        List<GroupFitnessClass> classes=dao.viewGroupClasses(id);
        StringBuilder out=new StringBuilder("\n--- PERSONAL TRAINING SESSIONS ---\n");
        if (sessions.isEmpty()) out.append("No sessions assigned.\n");
        for (PTSession s:sessions) out.append(s).append('\n');
        out.append("\n--- GROUP FITNESS CLASSES ---\n");
        if (classes.isEmpty()) out.append("No classes assigned.\n");
        for (GroupFitnessClass c:classes) out.append(c).append('\n');
        return out.toString();
    }
    public List<Integer> findAssignedMembers(int id,String first,String last) throws SQLException {
        return dao.findAssignedMembers(id,Validation.required(first,"First Name",255),Validation.required(last,"Last Name",255));
    }
    public String memberDetails(int id,int member) throws SQLException { return dao.memberDetails(id,member); }
}
