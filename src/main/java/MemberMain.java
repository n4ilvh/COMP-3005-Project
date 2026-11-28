import java.util.Scanner;

public class MemberMain {

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {
            MemberMenu menu = new MemberMenu(scanner);
            menu.start();
        }
    }
}