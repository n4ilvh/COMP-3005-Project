import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

/**
 * Read-only client lookup and trainer scheduling menu.
 *
 * @author Shivaani Thyagarajah
 * @version 2026-12-08
 */

public class TrainerMenu {
    private final Scanner scanner;
    private final TrainerService service = new TrainerService();
    public TrainerMenu(Scanner scanner) { this.scanner=scanner; }

    /**
     * Allows the user to select a trainer account or return to the previous menu.
     */
    public void start() {
        while (true) {
            System.out.println("\n===== TRAINER ACCESS =====\n1. Select trainer account\n0. Back");
            if (!scanner.hasNextLine()) return;
            try {
                switch (input("Option: ")) {
                    case "1" -> {
                        int id=Validation.positiveInt(input("Trainer ID: "),"Trainer ID");
                        //check if trainer is registered
                        if (service.trainerIsRegistered(id)) trainerMenu(id);
                        else System.out.println("Trainer not found.");
                    }
                    case "0" -> { return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException | RuntimeException e) { Display.error(e); }
        }
    }

    /**
     * Allows the user to see the Trainer menu and choose trainer functions until they log out.
     */
    private void trainerMenu(int id) {
        while (true) {
            System.out.println("\n===== TRAINER MENU =====\n1. Set availability\n2. View schedule\n3. Member lookup\n4. View availability\n0. Logout");
            if (!scanner.hasNextLine()) return;
            try {
                switch (input("Option: ")) {
                    case "1" -> {
                        //show existing availability before asking for a new time period
                        service.listAvailability(id);
                        LocalDateTime start=Validation.dateTime(input("Start (YYYY-MM-DD HH:MM): "));
                        LocalDateTime end=Validation.dateTime(input("End (YYYY-MM-DD HH:MM): "));
                        System.out.println("Availability saved! Availability ID: "+service.setAvailability(id,start,end));
                    }
                    case "2" -> System.out.println(service.scheduleView(id));
                    case "3" -> lookup(id);
                    case "4" -> service.listAvailability(id);
                    case "0" -> { return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException | RuntimeException e) { Display.error(e); }
        }
    }

    /**
     * Outputs the latest health metric and fitness goal of a specified member,
     * or explains why it can't be done.
     */
    private void lookup(int id) throws SQLException {
        String first=Validation.required(input("First Name: "),"First Name",255);
        String last=Validation.required(input("Last Name: "),"Last Name",255);
        List<Integer> matches=service.findAssignedMembers(id,first,last);
        if (matches.isEmpty()) { System.out.println("No assigned member found with that name."); return; }
        int member=matches.get(0);
        //if more than one assigned member has this name, ask for the member ID
        if (matches.size()>1) {
            System.out.println("Multiple assigned members match. Matching Member IDs: "+matches);
            member=Validation.positiveInt(input("Member ID: "),"Member ID");
            if (!matches.contains(member)) throw new IllegalArgumentException("Choose one of the matching IDs.");
        }
        System.out.println(service.memberDetails(id,member));
    }

    /**
     * Outputs a prompt by the menu and takes input from the user.
     * @param prompt by menu
     * @return input from user with leading and trailing whitespace removed
     */
    private String input(String prompt) { System.out.print(prompt); return scanner.nextLine().trim(); }
}
