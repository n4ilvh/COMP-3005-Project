import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * TrainerService manages interactions between TrainerMenu and TrainerDAO.
 *
 * @author Shivaani Thyagarajah
 * @version 2026-12-08
 */

public class TrainerService {
    private final TrainerDAO dao = new TrainerDAO();

    /**
     * Checks if the trainer ID is registered before allowing access to the trainer account.
     * @param id of trainer
     * @return true if the trainer is registered, false otherwise
     * @throws SQLException
     */
    public boolean trainerIsRegistered(int id) throws SQLException {
        return dao.trainerIsRegistered(id);
    }

    /**
     * Checks if the availability time is valid before changing availability in the DBMS.
     * @param id of trainer
     * @param start start time of the availability period
     * @param end end time of the availability period
     * @return the new availability ID
     * @throws SQLException if the availability cannot be saved
     */
    public int setAvailability(int id, LocalDateTime start, LocalDateTime end) throws SQLException {
        Validation.timeRange(start, end);
        return dao.setAvailability(id, start, end);
    }
    public void listAvailability(int id) throws SQLException { dao.listAvailability(id); }
    /**
     * Creates a String representation of the PT sessions and group classes assigned to the trainer.
     * @param id of trainer
     * @return the schedule, with a message for each section that has no entries
     * @throws SQLException
     */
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

    /**
     * Checks the first and last name before looking up assigned members.
     * @param id of trainer
     * @param first first name of the member
     * @param last last name of the member
     * @return the IDs of assigned members with the given name
     * @throws SQLException
     */
    public List<Integer> findAssignedMembers(int id,String first,String last) throws SQLException {
        return dao.findAssignedMembers(id,Validation.required(first,"First Name",255),Validation.required(last,"Last Name",255));
    }

    /**
     * Gets a String representation of a member's current goal and latest health metric.
     * @param id of trainer
     * @param member ID of member
     * @return the member details, or a message if the member is not assigned to the trainer
     * @throws SQLException
     */
    public String memberDetails(int id,int member) throws SQLException { return dao.memberDetails(id,member); }
}
