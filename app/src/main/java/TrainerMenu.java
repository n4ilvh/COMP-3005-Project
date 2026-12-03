import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

/** Read-only client lookup and trainer scheduling menu. */
public class TrainerMenu {
    private final Scanner scanner;
    private final TrainerService service = new TrainerService();
    public TrainerMenu(Scanner scanner) { this.scanner=scanner; }

    public void start() {
        while (true) {
            System.out.println("\n===== TRAINER ACCESS =====\n1. Select trainer account\n0. Back");
            if (!scanner.hasNextLine()) return;
            try {
                switch (input("Option: ")) {
                    case "1" -> {
                        int id=Validation.positiveInt(input("Trainer ID: "),"Trainer ID");
                        if (service.trainerIsRegistered(id)) trainerMenu(id);
                        else System.out.println("Trainer not found.");
                    }
                    case "0" -> { return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException | RuntimeException e) { Display.error(e); }
        }
    }
    private void trainerMenu(int id) {
        while (true) {
            System.out.println("\n===== TRAINER MENU =====\n1. Set availability\n2. View schedule\n3. Member lookup\n4. View availability\n0. Logout");
            if (!scanner.hasNextLine()) return;
            try {
                switch (input("Option: ")) {
                    case "1" -> {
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
    private void lookup(int id) throws SQLException {
        String first=Validation.required(input("First Name: "),"First Name",255);
        String last=Validation.required(input("Last Name: "),"Last Name",255);
        List<Integer> matches=service.findAssignedMembers(id,first,last);
        if (matches.isEmpty()) { System.out.println("No assigned member found with that name."); return; }
        int member=matches.get(0);
        if (matches.size()>1) {
            System.out.println("Multiple assigned members match. Matching Member IDs: "+matches);
            member=Validation.positiveInt(input("Member ID: "),"Member ID");
            if (!matches.contains(member)) throw new IllegalArgumentException("Choose one of the matching IDs.");
        }
        System.out.println(service.memberDetails(id,member));
    }
    private String input(String prompt) { System.out.print(prompt); return scanner.nextLine().trim(); }
}
