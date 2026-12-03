import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Input validation shared by the three terminal interfaces. */
public final class Validation {
    private Validation() {}

    public static String required(String value, String field, int max) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " cannot be blank.");
        value = value.trim();
        if (value.length() > max) throw new IllegalArgumentException(field + " must be at most " + max + " characters.");
        return value;
    }

    public static LocalDate date(String value) {
        try {
            if (!value.matches("\\d{4}-\\d{2}-\\d{2}")) throw new IllegalArgumentException();
            LocalDate date = LocalDate.parse(value);
            if (date.getYear() < 1) throw new IllegalArgumentException();
            return date;
        } catch (DateTimeParseException | IllegalArgumentException e) {
            throw new IllegalArgumentException("Enter a valid date (YYYY-MM-DD).");
        }
    }

    public static LocalDate birthday(LocalDate dob) {
        if (dob == null || dob.getYear() < 1 || dob.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Date of birth must be a valid date on or before today.");
        return dob;
    }

    public static String gender(String value) {
        return switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "m", "male" -> "m";
            case "f", "female" -> "f";
            case "o", "other" -> "other";
            case "p", "prefer not to say" -> "prefer not to say";
            default -> throw new IllegalArgumentException("Enter M, F, Other or P (prefer not to say).");
        };
    }

    public static String email(String value) {
        value = required(value, "Email", 255);
        if (!value.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new IllegalArgumentException("Enter a valid email address (e.g. name@example.com).");
        return value.toLowerCase(Locale.ROOT);
    }

    public static String phone(String value) {
        if (value == null || value.isBlank()) return null;
        value = value.trim();
        if (value.length() > 15 || !value.matches("\\+?[0-9 ()-]+") || value.replaceAll("[^0-9]", "").length() < 7)
            throw new IllegalArgumentException("Enter a valid phone number (7 or more digits, at most 15 characters), or leave blank.");
        return value;
    }

    public static int positiveInt(String value, String field) {
        try {
            int n = Integer.parseInt(value.trim());
            if (n > 0) return n;
        } catch (NumberFormatException ignored) {}
        throw new IllegalArgumentException(field + " must be a positive whole number.");
    }

    public static BigDecimal decimal(String value, String field) {
        if (value.isBlank()) return null;
        try { return new BigDecimal(value.trim()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException(field + " must be a number."); }
    }

    public static LocalDateTime dateTime(String value) {
        try {
            if (!value.matches("\\d{4}-\\d{2}-\\d{2}[ T]\\d{2}:\\d{2}(:\\d{2})?")) throw new IllegalArgumentException();
            LocalDateTime date = LocalDateTime.parse(value.replace(' ', 'T'));
            if (date.getYear() < 1) throw new IllegalArgumentException();
            return date;
        } catch (DateTimeParseException | IllegalArgumentException e) {
            throw new IllegalArgumentException("Enter a valid date and time (YYYY-MM-DD HH:MM, optional seconds).");
        }
    }

    public static void timeRange(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !end.isAfter(start))
            throw new IllegalArgumentException("End time must be after start time.");
        // Future checks for scheduling use the PostgreSQL clock in the DAO.
    }

    public static String paymentMethod(String value) {
        return switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "credit", "debit", "cash" -> value.trim().toLowerCase(Locale.ROOT);
            default -> throw new IllegalArgumentException("Payment method must be credit, debit or cash.");
        };
    }
}
