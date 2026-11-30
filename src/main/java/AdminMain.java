import java.util.Scanner;

public class AdminMain {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            new AdminMenu(scanner).start();
        }
    }
}
