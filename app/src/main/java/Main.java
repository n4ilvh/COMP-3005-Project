import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Connection conn=Database.connect()) {
            System.out.println("Connected to PostgreSQL!");
        } catch (SQLException | RuntimeException e) {
            Display.error(e); return;
        }
        try (Scanner scanner=new Scanner(System.in)) {
            while (true) {
                System.out.println("\n===== GYM MANAGEMENT =====\n1. Member\n2. Trainer\n3. Admin\n0. Exit");
                if (!scanner.hasNextLine()) return;
                System.out.print("Option: ");
                switch (scanner.nextLine().trim()) {
                    case "1" -> new MemberMenu(scanner).start();
                    case "2" -> new TrainerMenu(scanner).start();
                    case "3" -> new AdminMenu(scanner).start();
                    case "0" -> { System.out.println("Goodbye!"); return; }
                    default -> System.out.println("Invalid option.");
                }
            }
        }
    }
}
