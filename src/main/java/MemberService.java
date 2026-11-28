import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Locale;

public class MemberService {

    private final MemberDAO dao = new MemberDAO();

    private void validateProfile(
            String firstName, String lastName,
            LocalDate dob, String gender, String email
    ) {

        if (firstName.isBlank() || lastName.isBlank()) {
            throw new IllegalArgumentException(
                "Name cannot be empty.");
        }

        if (dob.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                "Invalid date of birth.");
        }

        if (gender.isBlank()) {
            throw new IllegalArgumentException(
                "Gender cannot be empty.");
        }

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException(
                "Invalid email address.");
        }
    }

    public int register(
            String firstName, String lastName,
            LocalDate dob, String gender,
            String email, String phone
    ) throws SQLException {

        email = email.trim().toLowerCase(Locale.ROOT);

        validateProfile(
            firstName, lastName, dob, gender, email
        );

        if (dao.emailExists(email)) {
            throw new IllegalArgumentException(
                "Email is already registered.");
        }

        return dao.registerMember(
            firstName, lastName, dob, gender,
            email, phone.isBlank() ? null : phone
        );
    }

    public boolean memberExists(int memberId)
            throws SQLException {
        return dao.memberExists(memberId);
    }

    public void viewProfile(int memberId)
            throws SQLException {
        dao.viewProfile(memberId);
    }

    public void updateProfile(
            int memberId, String firstName,
            String lastName, LocalDate dob,
            String gender, String email, String phone
    ) throws SQLException {

        email = email.trim().toLowerCase(Locale.ROOT);

        validateProfile(
            firstName, lastName, dob, gender, email
        );

        dao.updateProfile(
            memberId, firstName, lastName,
            dob, gender, email,
            phone.isBlank() ? null : phone
        );
    }
}