import java.util.Scanner;

/**
 * @author Lauren Nicholas
 * @version 2026-12-08
 */

public class AdminMain {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            new AdminMenu(scanner).start();
        }
    }
}
