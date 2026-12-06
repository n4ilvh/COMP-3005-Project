import java.util.Scanner;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.sql.SQLException;

/**
 * @author Nailah Abel
 * @version 2026-12-08
 */

public class MemberMenu {
    private final Scanner scanner;
    private final MemberService service = new MemberService();

    public MemberMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    // Member account selection
    public void start() {
        while (true) {
            System.out.println("\n===== MEMBER ACCESS =====\n1. Register\n2. Select member account\n0. Back");
            if (!scanner.hasNextLine()) {
                return;
            }
            try {
                switch (input("Option: ")) {
                    case "1" -> profile(null);
                    case "2" -> {
                        int id = number("Member ID: ");
                        if (service.memberExists(id)) memberMenu(id); else System.out.println("Member not found.");
                    }
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException | RuntimeException e) {
                error(e);
            }
        }
    }

    // Main member menu
    private void memberMenu(int id) {
        while (true) {
            System.out.println("\n===== MEMBER MENU =====\n1. View profile\n2. Update profile\n3. View fitness goals\n4. Set/update fitness goals\n5. Record health metrics\n6. View health history\n7. Mark goal complete\n8. View dashboard\n9. Personal training sessions\n10. Group fitness classes\n0. Logout");
            if (!scanner.hasNextLine()) {
                return;
            }
            try {
                switch (input("Option: ")) {
                    case "1" -> service.viewProfile(id);
                    case "2" -> profile(id);
                    case "3" -> service.viewFitnessGoal(id);
                    case "4" -> goal(id);
                    case "5" -> metric(id);
                    case "6" -> service.viewHealthHistory(id);
                    case "7" -> {
                        service.completeGoal(id);
                        System.out.println("Goal completed!");
                    }
                    case "8" -> service.viewDashboard(id);
                    case "9" -> ptMenu(id);
                    case "10" -> classMenu(id);
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException | RuntimeException e) {
                error(e);
            }
        }
    }

    // Registration and profile editing
    private void profile(Integer id) throws SQLException {
        if (id != null) {
            service.viewProfile(id);
            System.out.println("Re-enter all profile fields.");
        }
        String first = Validation.required(input("First Name: "), "First Name", 255);
        String last = Validation.required(input("Last Name: "), "Last Name", 255);
        LocalDate dob = Validation.birthday(Validation.date(input("Date of Birth (YYYY-MM-DD): ")));
        String gender = Validation.gender(input("Gender (M/F/Other/P = prefer not to say): "));
        String email = Validation.email(input("Email: "));
        String phone = Validation.phone(input("Phone (optional): "));
        if (id == null) {
            int newId = service.register(first, last, dob, gender, email, phone);
            System.out.println("Registered! Member ID: " + newId);
            memberMenu(newId);
        } else {
            service.updateProfile(id, first, last, dob, gender, email, phone);
            System.out.println("Profile updated!");
        }
    }

    // Fitness goal input
    private void goal(int id) throws SQLException {
        System.out.println("Enter all desired targets; blank clears an existing target.");
        BigDecimal weight = decimal("Target weight (kg): ");
        BigDecimal fat = decimal("Target body fat (%): ");
        BigDecimal pace = decimal("Target pace (min/km): ");
        String other = input("Other goal: ");
        service.saveFitnessGoal(id, weight, fat, pace, other, "in progress");
        System.out.println("Goal saved!");
    }

    // Health metric input
    private void metric(int id) throws SQLException {
        System.out.println("Leave optional fields blank to skip.");
        BigDecimal weight = decimal("Weight (kg): ");
        BigDecimal fat = decimal("Body fat (%): ");
        BigDecimal pace = decimal("Pace (min/km): ");
        String heart = input("Heart rate (bpm): ");
        String notes = input("Notes: ");
        service.recordHealthMetric(id, weight, fat, pace, heart.isBlank() ? null : Validation.positiveInt(heart, "Heart rate"), notes);
        System.out.println("Health metric recorded!");
    }

    private String input(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private BigDecimal decimal(String prompt) {
        String s = input(prompt);
        return Validation.decimal(s, prompt.replace(": ", ""));
    }

    private void error(Exception e) {
        Display.error(e);
    }

    private int number(String prompt) {
        return Validation.positiveInt(input(prompt), prompt.replace(": ", ""));
    }

    private LocalDateTime dateTime(String prompt) {
        return Validation.dateTime(input(prompt + " (YYYY-MM-DD HH:MM): "));
    }

    // Booking and rescheduling input
    private void booking(int id, boolean reschedule) throws SQLException {
        int session = 0;
        if (reschedule) {
            service.listSessions(id);
            session = number("Session ID: ");
        }
        service.listAvailability();
        int trainer = number("Trainer ID: ");
        int room = number("Room ID: ");
        LocalDateTime start = dateTime("Start");
        LocalDateTime end = dateTime("End");
        if (reschedule) service.rescheduleSession(id, session, trainer, room, start, end); else service.bookSession(id, trainer, room, start, end);
        System.out.println(reschedule ? "Session rescheduled!" : "Session booked!");
    }

    // Personal training submenu
    private void ptMenu(int id) {
        while (true) {
            System.out.println("\n=== PERSONAL TRAINING ===\n1. Trainer availability and rooms\n2. My sessions\n3. Book\n4. Reschedule\n5. Cancel\n0. Back");
            if (!scanner.hasNextLine()) {
                return;
            }
            try {
                switch (input("Option: ")) {
                    case "1" -> service.listAvailability();
                    case "2" -> service.listSessions(id);
                    case "3" -> booking(id, false);
                    case "4" -> booking(id, true);
                    case "5" -> {
                        service.listSessions(id);
                        service.cancelSession(id, number("Session ID: "));
                        System.out.println("Session cancelled!");
                    }
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException | RuntimeException e) {
                error(e);
            }
        }
    }

    // Group class submenu
    private void classMenu(int id) {
        while (true) {
            System.out.println("\n=== GROUP FITNESS CLASSES ===\n1. Browse upcoming classes\n2. My registrations\n3. Register\n4. Withdraw\n0. Back");
            if (!scanner.hasNextLine()) {
                return;
            }
            try {
                switch (input("Option: ")) {
                    case "1" -> service.listClasses();
                    case "2" -> service.listRegistrations(id);
                    case "3" -> {
                        service.listClasses();
                        service.registerClass(id, number("Class ID: "));
                        System.out.println("Class registered!");
                    }
                    case "4" -> {
                        service.listRegistrations(id);
                        service.withdrawClass(id, number("Class ID: "));
                        System.out.println("Registration withdrawn!");
                    }
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException | RuntimeException e) {
                error(e);
            }
        }
    }
}
