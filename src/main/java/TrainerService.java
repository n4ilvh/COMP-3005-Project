import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

/**
 * TrainerService manages interactions between TrainerMenu and TrainerDAO.
 *
 * @author Shivaani Thyagarajah
 * @version 2026-12-08
 */

public class TrainerService {
    private final TrainerDAO dao = new TrainerDAO();

    public TrainerService() {
    }

    /**
     * Checks if trainer's input is valid before changing availability in the DBMS.
     * Also returns whether action was successful or not.
     * @param trainer_id
     * @param startString
     * @param endString
     * @return session ID number, -1 if timestamp is invalid, -2 if class has overlapping times, -3 if failure to insert in DBMS
     */
    public int setAvailability(int trainer_id, String startString, String endString) {
        Timestamp startAt, endAt;

        //if timestamps are in incorrect format
        try {
            startAt = Timestamp.valueOf(startString);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid timestamp format for starting time: " + startString);
            return -1;
        }
        try {
            endAt = Timestamp.valueOf(endString);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid timestamp format for ending time: " + endString);
            return -1;
        }

        //if start timestamp is after or equal to end timestamp
        if (!endAt.after(startAt)) {
            System.out.println("End time must be after start time.");
            return -1;
        }

        //try to set availability
        return dao.setAvailability(trainer_id, startAt, endAt);
    }

    /**
     * Creates a String representation of the PT sessions and group classes assigned to the trainer.
     * @param trainer_id
     * @return string representation
     */
    public String scheduleView (int trainer_id) {
        List<PTSession> sessions;
        List<GroupFitnessClass> classes;
        String totalOutput = "";

        try {
            sessions = dao.viewPTSessions(trainer_id);
        } catch (SQLException e) {
            return "ErrorAn exception was thrown while selecting PT sessions assigned to you.";
        }

        try {
            classes = dao.viewGroupClasses(trainer_id);
        } catch (SQLException e) {
            return "ErrorAn exception was thrown while selecting group fitness classes assigned to you.";
        }

        //if trainer has no sessions nor classes
        if (sessions.isEmpty() && classes.isEmpty()) {
            return "There are no PT sessions nor group fitness classes assigned to your ID.";

        //if there are sessions and/or classes, add each string representation to each other
        } else {
            for (PTSession s : sessions) {
                totalOutput += s.toString();
            }
            for (GroupFitnessClass c : classes) {
                totalOutput += c.toString();
            }
        }
        return totalOutput;
    }

    /**
     * Creates a String representation of a members' current goal and last metric.
     * @param firstName of member
     * @param lastName of member
     * @return string representation
     */
    public String memberLookup (String firstName, String lastName) {
        FitnessGoal goal;
        HealthMetric metric;
        String totalOutput = "";

        try {
            goal = dao.viewFitnessGoal(firstName, lastName);
        } catch (SQLException e) {
            return "ErrorAn exception was thrown while selecting " + firstName + " " + lastName + "'s fitness goal.";
        }

        try {
            metric = dao.viewLatestHealthMetric(firstName, lastName);
        } catch (SQLException e) {
            return "ErrorAn exception was thrown while selecting " + firstName + " " + lastName + "'s latest health metric.";
        }

        //if member has no goal nor metric
        if (goal == null && metric == null) {
            return firstName + " " + lastName + " does not have a fitness goal nor health metric.";

            //if there is a goal and/or metric, add each string representation to each other
        } else {
            if (goal != null) {
                totalOutput += goal.toString();
            }
            if (metric != null) {
                totalOutput += metric.toString();
            }
        }
        return totalOutput;
    }

    /**
     * Checks if trainer ID is valid before allowing them to access trainer account.
     * @param id of trainer
     * @return 1 if trainer is registered, -1 if trainer is invalid, -2 if ID is not a positive integer, -3 if failure to check in DBMS
     */
    public int trainerIsRegistered(String id) {
        int intID;

        try {
            intID = Integer.parseInt(id);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return -2;
        }

        //check if trainer is registered
        try {
            if (dao.trainerIsRegistered(intID)) {
                return intID;
            } else {
                return -1;
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return -3;
    }

}
