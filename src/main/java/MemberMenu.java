import java.util.Scanner;
import java.time.LocalDate;
import java.sql.SQLException;

public class MemberMenu {

    private final Scanner scanner;
    private final MemberService service = new MemberService();

    public MemberMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    public void start() {

        while (true) {

            System.out.println("\n===== MEMBER ACCESS =====");
            System.out.println("1. Register");
            System.out.println("2. Select member account");
            System.out.println("0. Back");

            String choice = input("Select option: ");

            try {
                switch (choice) {
                    case "1" -> register();
                    case "2" -> selectAccount();
                    case "0" -> { return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException | RuntimeException e) {
                printError(e);
            }
        }
    }

    private void register() throws SQLException {

        System.out.println("\n===== REGISTRATION =====");

        String firstName = input("First name: ");
        String lastName = input("Last name: ");
        LocalDate dob = LocalDate.parse(
            input("DOB (YYYY-MM-DD): ")
        );
        String gender = input("Gender: ");
        String email = input("Email: ");
        String phone = input("Phone: ");

        int memberId = service.register(
            firstName, lastName, dob,
            gender, email, phone
        );

        System.out.println("Registration successful!");
        System.out.println("Your member ID: " + memberId);

        memberMenu(memberId);
    }

    private void selectAccount() throws SQLException {

        int memberId = Integer.parseInt(
            input("Enter member ID: ")
        );

        if (!service.memberExists(memberId)) {
            System.out.println("Member not found.");
            return;
        }

        memberMenu(memberId);
    }

    private void memberMenu(int memberId) {

        while (true) {

            System.out.println("\n===== MEMBER MENU =====");
            System.out.println("1. View profile");
            System.out.println("2. Update profile");
            System.out.println("0. Logout");

            String choice = input("Select option: ");

            try {
                switch (choice) {
                    case "1" -> service.viewProfile(memberId);
                    case "2" -> updateProfile(memberId);
                    case "0" -> { return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException | RuntimeException e) {
                printError(e);
            }
        }
    }

    private void updateProfile(int memberId)
            throws SQLException {

        service.viewProfile(memberId);

        System.out.println("\n===== UPDATE PROFILE =====");

        String firstName = input("First name: ");
        String lastName = input("Last name: ");
        LocalDate dob = LocalDate.parse(
            input("DOB (YYYY-MM-DD): ")
        );
        String gender = input("Gender: ");
        String email = input("Email: ");
        String phone = input("Phone: ");

        service.updateProfile(
            memberId, firstName, lastName,
            dob, gender, email, phone
        );

        System.out.println("Profile updated successfully!");
    }

    private String input(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private void printError(Exception e) {

        if (e instanceof SQLException sqlException
                && "23505".equals(sqlException.getSQLState())) {
            System.out.println("Error: Duplicate information.");
        } else {
            System.out.println("Error: " + e.getMessage());
        }
    }
}