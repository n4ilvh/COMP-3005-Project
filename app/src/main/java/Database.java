import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import io.github.cdimascio.dotenv.Dotenv;

public class Database {

    private static final Dotenv dotenv = Dotenv.load();

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(
            dotenv.get("DB_URL"),
            dotenv.get("DB_USER"),
            dotenv.get("DB_PASSWORD")
        );
    }
}