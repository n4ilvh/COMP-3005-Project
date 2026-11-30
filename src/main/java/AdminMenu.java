import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Scanner;

public class AdminMenu {
    private final Scanner scanner;
    private final AdminService service = new AdminService();

    public AdminMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    // Admin account selection
    public void start() {
        while (true) {
            System.out.println("\n===== ADMIN ACCESS =====\n1. Select admin account\n0. Back");
            if (!scanner.hasNextLine()) return;
            try {
                switch (input("Option: ")) {
                    case "1" -> {
                        int id = number("Admin ID: ");
                        if (service.adminExists(id)) adminMenu(id);
                        else System.out.println("Admin not found.");
                    }
                    case "0" -> { return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException | RuntimeException e) {
                error(e);
            }
        }
    }

    private void adminMenu(int adminId) {
        while (true) {
            System.out.println("\n===== ADMIN MENU =====\n1. Room booking\n2. Equipment maintenance\n3. Class management\n4. Billing & payment\n0. Logout");
            if (!scanner.hasNextLine()) return;
            try {
                switch (input("Option: ")) {
                    case "1" -> roomMenu();
                    case "2" -> equipmentMenu(adminId);
                    case "3" -> classMenu();
                    case "4" -> billingMenu();
                    case "0" -> { return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (RuntimeException e) {
                error(e);
            }
        }
    }

    // Room booking
    private void roomMenu() {
        while (true) {
            System.out.println("\n=== ROOM BOOKING ===\n1. List rooms\n2. View bookings\n3. Assign room to PT session\n4. Assign room to class\n0. Back");
            if (!scanner.hasNextLine()) return;
            try {
                switch (input("Option: ")) {
                    case "1" -> service.listRooms();
                    case "2" -> service.listRoomSchedule();
                    case "3" -> {
                        service.listSessions();
                        int session = number("Session ID: ");
                        service.listRooms();
                        service.assignRoomToSession(session, number("New room ID: "));
                        System.out.println("PT session room updated!");
                    }
                    case "4" -> {
                        service.listClasses();
                        int classId = number("Class ID: ");
                        service.listRooms();
                        service.assignRoomToClass(classId, number("New room ID: "));
                        System.out.println("Class room updated!");
                    }
                    case "0" -> { return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException | RuntimeException e) { error(e); }
        }
    }

    // Equipment maintenance
    private void equipmentMenu(int currentAdmin) {
        while (true) {
            System.out.println("\n=== EQUIPMENT MAINTENANCE ===\n1. List equipment\n2. View maintenance records\n3. Log issue\n4. Assign repair\n5. Update repair status\n6. Update equipment status\n0. Back");
            if (!scanner.hasNextLine()) return;
            try {
                switch (input("Option: ")) {
                    case "1" -> service.listEquipment();
                    case "2" -> service.listMaintenance();
                    case "3" -> {
                        service.listEquipment();
                        int equipment = number("Equipment ID: ");
                        String description = input("Issue description: ");
                        String assignee = input("Assigned admin ID (blank = unassigned): ");
                        Integer admin = assignee.isBlank() ? null : Integer.valueOf(assignee);
                        int issueId = service.logIssue(equipment, description, admin);
                        System.out.println("Issue logged! Issue ID: " + issueId);
                    }
                    case "4" -> {
                        service.listMaintenance();
                        int issue = number("Issue ID: ");
                        String admin = input("Assign to admin ID (blank = your ID " + currentAdmin + "): ");
                        service.assignRepair(issue, admin.isBlank() ? currentAdmin : Integer.parseInt(admin));
                        System.out.println("Repair assigned!");
                    }
                    case "5" -> {
                        service.listMaintenance();
                        int issue = number("Issue ID: ");
                        System.out.println("1. reported  2. in progress  3. resolved");
                        String status = switch (input("Status: ")) {
                            case "1" -> "reported";
                            case "2" -> "in progress";
                            case "3" -> "resolved";
                            default -> throw new IllegalArgumentException("Invalid status.");
                        };
                        service.updateRepairStatus(issue, status);
                        System.out.println("Maintenance status updated!");
                    }
                    case "6" -> {
                        service.listEquipment();
                        int equipment = number("Equipment ID: ");
                        System.out.println("1. full availability  2. partial availability  3. unavailable  4. under maintenance");
                        String status = switch (input("Status: ")) {
                            case "1" -> "full availability";
                            case "2" -> "partial availability";
                            case "3" -> "unavailable";
                            case "4" -> "under maintenance";
                            default -> throw new IllegalArgumentException("Invalid status.");
                        };
                        service.updateEquipmentStatus(equipment, status);
                        System.out.println("Equipment status updated!");
                    }
                    case "0" -> { return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException | RuntimeException e) { error(e); }
        }
    }

    // Class management
    private void classMenu() {
        while (true) {
            System.out.println("\n=== CLASS MANAGEMENT ===\n1. View classes\n2. Create class\n3. Reschedule/reassign class\n4. Change class capacity\n5. Cancel class\n6. View trainers and availability\n0. Back");
            if (!scanner.hasNextLine()) return;
            try {
                switch (input("Option: ")) {
                    case "1" -> service.listClasses();
                    case "2" -> {
                        String name = input("Class name: ");
                        service.listTrainers();
                        int trainer = number("Trainer ID: ");
                        service.listRooms();
                        int room = number("Room ID: ");
                        LocalDateTime start = dateTime("Start");
                        LocalDateTime end = dateTime("End");
                        int capacity = number("Capacity: ");
                        int id = service.createClass(name, trainer, room, start, end, capacity);
                        System.out.println("Class created! Class ID: " + id);
                    }
                    case "3" -> {
                        service.listClasses();
                        int id = number("Class ID: ");
                        service.listTrainers();
                        int trainer = number("Trainer ID: ");
                        service.listRooms();
                        int room = number("Room ID: ");
                        LocalDateTime start = dateTime("New start");
                        LocalDateTime end = dateTime("New end");
                        service.rescheduleClass(id, trainer, room, start, end);
                        System.out.println("Class updated!");
                    }
                    case "4" -> {
                        service.listClasses();
                        service.updateClassCapacity(number("Class ID: "), number("New capacity: "));
                        System.out.println("Class capacity updated!");
                    }
                    case "5" -> {
                        service.listClasses();
                        service.cancelClass(number("Class ID: "));
                        System.out.println("Class cancelled!");
                    }
                    case "6" -> service.listTrainers();
                    case "0" -> { return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException | RuntimeException e) { error(e); }
        }
    }

    // Billing and payment
    private void billingMenu() {
        while (true) {
            System.out.println("\n=== BILLING & PAYMENT ===\n1. View invoices\n2. View invoice items\n3. Generate invoice\n4. Add line item\n5. Record full simulated payment\n0. Back");
            if (!scanner.hasNextLine()) return;
            try {
                switch (input("Option: ")) {
                    case "1" -> service.listInvoices();
                    case "2" -> {
                        service.listInvoices();
                        service.listInvoiceItems(number("Bill ID: "));
                    }
                    case "3" -> {
                        int member = number("Member ID: ");
                        LocalDate issueDate = LocalDate.parse(input("Issue date (YYYY-MM-DD): "));
                        LocalDate dueDate = LocalDate.parse(input("Due date (YYYY-MM-DD): "));
                        int id = service.createInvoice(member, issueDate, dueDate);
                        System.out.println("Invoice generated! Bill ID: " + id);
                    }
                    case "4" -> {
                        service.listInvoices();
                        int bill = number("Bill ID: ");
                        System.out.println("1. Membership  2. PT session  3. Class enrollment");
                        String type = switch (input("Service: ")) {
                            case "1" -> "membership";
                            case "2" -> "pt session";
                            case "3" -> "class enrollment";
                            default -> throw new IllegalArgumentException("Invalid service type.");
                        };
                        BigDecimal amount = new BigDecimal(input("Charge amount: "));
                        service.addInvoiceItem(bill, type, amount);
                        System.out.println("Line item added!");
                    }
                    case "5" -> {
                        service.listInvoices();
                        int bill = number("Bill ID: ");
                        String method = input("Payment method (credit/debit/cash): ");
                        service.recordPayment(bill, method);
                        System.out.println("Full payment recorded (simulated)!");
                    }
                    case "0" -> { return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (SQLException | RuntimeException e) { error(e); }
        }
    }

    private String input(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int number(String prompt) {
        return Integer.parseInt(input(prompt));
    }

    private LocalDateTime dateTime(String prompt) {
        return LocalDateTime.parse(input(prompt + " (YYYY-MM-DD HH:MM): ").replace(' ', 'T'));
    }

    private void error(Exception e) {
        if (e instanceof SQLException s && "23505".equals(s.getSQLState())) {
            System.out.println("Error: Duplicate record.");
        } else {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
