import java.util.Scanner;

/**
 * @author Nailah Abel
 * @version 2026-12-08
 */

public class MemberMain {

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            new MemberMenu(scanner).start();
        }
    }
}
