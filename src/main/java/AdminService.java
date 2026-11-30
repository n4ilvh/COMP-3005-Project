import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

public class AdminService {
    private final AdminDAO dao = new AdminDAO();

    private void positive(int id, String label) {
        if (id <= 0) throw new IllegalArgumentException(label + " must be positive.");
    }

    private String required(String s, String label, int maxLength) {
        if (s == null || s.isBlank() || s.length() > maxLength) {
            throw new IllegalArgumentException(label + " is required (max " + maxLength + " characters).");
        }
        return s.trim();
    }

    private void dateRange(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !end.isAfter(start) || !start.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Choose a future start and an end after the start.");
        }
    }

    public boolean adminExists(int id) throws SQLException {
        positive(id, "Admin ID");
        return dao.adminExists(id);
    }

    // Room booking
    public void listRooms() throws SQLException { dao.listRooms(); }
    public void listRoomSchedule() throws SQLException { dao.listRoomSchedule(); }
    public void listSessions() throws SQLException { dao.listSessions(); }
    public void assignRoomToSession(int session, int room) throws SQLException {
        positive(session, "Session ID");
        positive(room, "Room ID");
        dao.assignRoomToSession(session, room);
    }
    public void assignRoomToClass(int classId, int room) throws SQLException {
        positive(classId, "Class ID");
        positive(room, "Room ID");
        dao.assignRoomToClass(classId, room);
    }

    // Equipment maintenance
    public void listEquipment() throws SQLException { dao.listEquipment(); }
    public void listMaintenance() throws SQLException { dao.listMaintenance(); }
    public int logIssue(int equipment, String description, Integer assignedAdmin) throws SQLException {
        positive(equipment, "Equipment ID");
        if (assignedAdmin != null) positive(assignedAdmin, "Assigned admin ID");
        return dao.logIssue(equipment, required(description, "Issue description", 10000), assignedAdmin);
    }
    public void assignRepair(int issue, int admin) throws SQLException {
        positive(issue, "Issue ID");
        positive(admin, "Admin ID");
        dao.assignRepair(issue, admin);
    }
    public void updateRepairStatus(int issue, String status) throws SQLException {
        positive(issue, "Issue ID");
        if (!Set.of("reported", "in progress", "resolved").contains(status)) {
            throw new IllegalArgumentException("Status must be reported, in progress, or resolved.");
        }
        dao.updateRepairStatus(issue, status);
    }
    public void updateEquipmentStatus(int equipment, String status) throws SQLException {
        positive(equipment, "Equipment ID");
        if (!Set.of("full availability", "partial availability", "unavailable", "under maintenance").contains(status)) {
            throw new IllegalArgumentException("Use full availability, partial availability, unavailable, or under maintenance.");
        }
        dao.updateEquipmentStatus(equipment, status);
    }

    // Class management
    public void listTrainers() throws SQLException { dao.listTrainers(); }
    public void listClasses() throws SQLException { dao.listClasses(); }
    public int createClass(String name, int trainer, int room,
                           LocalDateTime start, LocalDateTime end, int capacity) throws SQLException {
        positive(trainer, "Trainer ID");
        positive(room, "Room ID");
        positive(capacity, "Capacity");
        dateRange(start, end);
        return dao.createClass(required(name, "Class name", 255), trainer, room, start, end, capacity);
    }
    public void rescheduleClass(int classId, int trainer, int room,
                                LocalDateTime start, LocalDateTime end) throws SQLException {
        positive(classId, "Class ID");
        positive(trainer, "Trainer ID");
        positive(room, "Room ID");
        dateRange(start, end);
        dao.rescheduleClass(classId, trainer, room, start, end);
    }
    public void updateClassCapacity(int classId, int capacity) throws SQLException {
        positive(classId, "Class ID");
        positive(capacity, "Capacity");
        dao.updateClassCapacity(classId, capacity);
    }
    public void cancelClass(int classId) throws SQLException {
        positive(classId, "Class ID");
        dao.cancelClass(classId);
    }

    // Billing and payment
    public void listInvoices() throws SQLException { dao.listInvoices(); }
    public void listInvoiceItems(int billId) throws SQLException {
        positive(billId, "Bill ID");
        dao.listInvoiceItems(billId);
    }
    public int createInvoice(int memberId, LocalDate issued, LocalDate due) throws SQLException {
        positive(memberId, "Member ID");
        if (issued == null || due == null || due.isBefore(issued)) {
            throw new IllegalArgumentException("Due date cannot be earlier than issue date.");
        }
        return dao.createInvoice(memberId, issued, due);
    }
    public void addInvoiceItem(int billId, String serviceType, BigDecimal amount) throws SQLException {
        positive(billId, "Bill ID");
        String type = required(serviceType, "Service type", 255);
        if (amount == null || amount.signum() < 0 || amount.compareTo(new BigDecimal("99999999.99")) > 0
                || amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Amount must be non-negative, with at most two decimal places.");
        }
        dao.addInvoiceItem(billId, type, amount);
    }
    public void recordPayment(int billId, String method) throws SQLException {
        positive(billId, "Bill ID");
        dao.recordPayment(billId, required(method, "Payment method", 255));
    }
}
