import java.sql.Connection;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        try (Connection conn = Database.connect()) {

            System.out.println("Connected to PostgreSQL!");

        } catch (SQLException e) {

            System.out.println("Connection failed.");
            e.printStackTrace();

        }
    }
}