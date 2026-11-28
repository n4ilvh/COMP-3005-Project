import java.sql.*;
import java.time.LocalDate;

public class MemberDAO {

    // Register a new member
    public int registerMember(
            String firstName, String lastName,
            LocalDate dob, String gender,
            String email, String phone
    ) throws SQLException {

        String sql = """
            INSERT INTO Member
                (full_name, dob, gender, contact)
            VALUES
                (ROW(?, ?)::f_name, ?, ?, 
                 ROW(?, ?)::contact_details)
            RETURNING member_id
            """;

        try (Connection conn = Database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setDate(3, Date.valueOf(dob));
            stmt.setString(4, gender);
            stmt.setString(5, email);
            stmt.setString(6, phone);

            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return rs.getInt("member_id");
            }
        }
    }

    // Check whether an email is already registered
    public boolean emailExists(String email)
            throws SQLException {

        String sql = """
            SELECT 1 FROM Member
            WHERE LOWER((contact).email) = LOWER(?)
            """;

        try (Connection conn = Database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Check whether a member exists
    public boolean memberExists(int memberId)
            throws SQLException {

        String sql = """
            SELECT 1 FROM Member WHERE member_id = ?
            """;

        try (Connection conn = Database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, memberId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    // View personal profile
    public void viewProfile(int memberId)
            throws SQLException {

        String sql = """
            SELECT
                (full_name).first_name AS first_name,
                (full_name).last_name AS last_name,
                dob,
                gender,
                (contact).email AS email,
                (contact).phone_number AS phone
            FROM Member
            WHERE member_id = ?
            """;

        try (Connection conn = Database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, memberId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    System.out.println("\n===== PROFILE =====");
                    System.out.println("Member ID: " + memberId);
                    System.out.println("Name: " +
                        rs.getString("first_name") + " " +
                        rs.getString("last_name"));
                    System.out.println("DOB: " + rs.getDate("dob"));
                    System.out.println("Gender: " + rs.getString("gender"));
                    System.out.println("Email: " + rs.getString("email"));
                    System.out.println("Phone: " + rs.getString("phone"));
                }
            }
        }
    }

    // Update personal details
    public void updateProfile(
            int memberId, String firstName,
            String lastName, LocalDate dob,
            String gender, String email, String phone
    ) throws SQLException {

        String sql = """
            UPDATE Member
            SET full_name = ROW(?, ?)::f_name,
                dob = ?,
                gender = ?,
                contact = ROW(?, ?)::contact_details
            WHERE member_id = ?
            """;

        try (Connection conn = Database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setDate(3, Date.valueOf(dob));
            stmt.setString(4, gender);
            stmt.setString(5, email);
            stmt.setString(6, phone);
            stmt.setInt(7, memberId);

            stmt.executeUpdate();
        }
    }
}