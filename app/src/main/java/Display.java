import java.sql.SQLException;
import java.util.Locale;

/** Human-readable labels without changing SQL column names. */
public final class Display {
    private Display() {}
    public static String label(String column) {
        return switch (column.toLowerCase(Locale.ROOT)) {
            case "dob" -> "Date of Birth";
            case "start_at" -> "Start Time";
            case "end_at" -> "End Time";
            case "weight_kg" -> "Weight (kg)";
            case "target_weight_kg" -> "Target Weight (kg)";
            case "latest_weight_kg" -> "Latest Weight (kg)";
            case "weight_difference_kg" -> "Weight Difference (kg)";
            case "body_fat_percentage", "latest_body_fat" -> column.startsWith("latest") ? "Latest Body Fat (%)" : "Body Fat (%)";
            case "target_body_fat_percentage", "target_body_fat" -> "Target Body Fat (%)";
            case "body_fat_difference" -> "Body Fat Difference (percentage points)";
            case "pace_min_per_km" -> "Pace (min/km)";
            case "target_pace_min_per_km", "target_pace" -> "Target Pace (min/km)";
            case "latest_pace" -> "Latest Pace (min/km)";
            case "pace_difference" -> "Pace Difference (min/km)";
            case "heart_rate_bpm" -> "Heart Rate (BPM)";
            default -> words(column);
        };
    }
    private static String words(String value) {
        StringBuilder result = new StringBuilder();
        for (String word : value.split("_")) {
            if (word.isEmpty()) continue;
            if (result.length() > 0) result.append(' ');
            if (word.equalsIgnoreCase("id") || word.equalsIgnoreCase("pt")) result.append(word.toUpperCase(Locale.ROOT));
            else result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return result.toString();
    }
    public static String value(String column, Object value) {
        if (value == null || value.toString().isBlank()) return "Not provided";
        if (value instanceof Boolean b) return b ? "Yes" : "No";
        if (column.equalsIgnoreCase("gender")) return switch (value.toString().toLowerCase(Locale.ROOT)) {
            case "m", "male" -> "Male";
            case "f", "female" -> "Female";
            case "o", "other" -> "Other";
            case "p", "prefer not to say" -> "Prefer not to say";
            default -> value.toString();
        };
        return value.toString();
    }
    public static String field(String column, Object value) {
        return label(column) + ": " + value(column, value);
    }
    public static void error(Exception e) {
        String message = e.getMessage();
        if (e instanceof SQLException s) {
            String state = s.getSQLState();
            if ("23505".equals(state)) message = message != null && message.contains("unique_member_email") ? "This email is already registered." : "That record already exists.";
            else if ("23503".equals(state)) message = "A referenced record does not exist.";
            else if ("23514".equals(state)) message = "Input violates a database constraint. Check the values entered.";
            else if ("22003".equals(state)) message = "A number is outside the allowed range.";
        }
        System.out.println("Error: " + (message == null ? "Operation failed." : message));
    }
}
