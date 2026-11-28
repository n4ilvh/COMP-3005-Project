import java.util.Scanner;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.sql.SQLException;

public class MemberMenu {
    private final Scanner scanner;
    private final MemberService service=new MemberService();
    public MemberMenu(Scanner scanner){this.scanner=scanner;}
    public void start(){
        while(true){
            System.out.println("\n===== MEMBER ACCESS =====\n1. Register\n2. Select member account\n0. Back");
            if(!scanner.hasNextLine())return;
            try{switch(input("Option: ")){
                case "1" -> profile(null);
                case "2" -> {int id=Integer.parseInt(input("Member ID: "));if(service.memberExists(id))memberMenu(id);else System.out.println("Member not found.");}
                case "0" -> {return;}
                default -> System.out.println("Invalid option.");
            }}catch(SQLException|RuntimeException e){error(e);}
        }
    }
    private void memberMenu(int id){
        while(true){
            System.out.println("\n===== MEMBER MENU =====\n1. View profile\n2. Update profile\n3. View fitness goals\n4. Set/update fitness goals\n5. Record health metrics\n6. View health history\n7. Mark goal complete\n8. View dashboard\n0. Logout");
            if(!scanner.hasNextLine())return;
            try{switch(input("Option: ")){
                case "1" -> service.viewProfile(id);
                case "2" -> profile(id);
                case "3" -> service.viewFitnessGoal(id);
                case "4" -> goal(id);
                case "5" -> metric(id);
                case "6" -> service.viewHealthHistory(id);
                case "7" -> {service.completeGoal(id);System.out.println("Goal completed!");}
                case "8" -> service.viewDashboard(id);
                case "0" -> {return;}
                default -> System.out.println("Invalid option.");
            }}catch(SQLException|RuntimeException e){error(e);}
        }
    }
    private void profile(Integer id)throws SQLException{
        if(id!=null){service.viewProfile(id);System.out.println("Re-enter all profile fields.");}
        String first=input("First name: "),last=input("Last name: ");LocalDate dob=LocalDate.parse(input("DOB (YYYY-MM-DD): "));
        String gender=input("Gender: "),email=input("Email: "),phone=input("Phone (optional): ");
        if(id==null){int newId=service.register(first,last,dob,gender,email,phone);System.out.println("Registered! Member ID: "+newId);memberMenu(newId);}
        else{service.updateProfile(id,first,last,dob,gender,email,phone);System.out.println("Profile updated!");}
    }
    private void goal(int id)throws SQLException{
        System.out.println("Enter all desired targets; blank clears an existing target.");
        BigDecimal weight=decimal("Target weight (kg): "),fat=decimal("Target body fat (%): "),pace=decimal("Target pace (min/km): ");
        String other=input("Other goal: ");service.saveFitnessGoal(id,weight,fat,pace,other,"in progress");System.out.println("Goal saved!");
    }
    private void metric(int id)throws SQLException{
        System.out.println("Leave optional fields blank to skip.");
        BigDecimal weight=decimal("Weight (kg): "),height=decimal("Height (cm): "),fat=decimal("Body fat (%): "),pace=decimal("Pace (min/km): ");
        String heart=input("Heart rate (bpm): "),notes=input("Notes: ");service.recordHealthMetric(id,weight,height,fat,pace,heart.isBlank()?null:Integer.valueOf(heart),notes);System.out.println("Health metric recorded!");
    }
    private String input(String prompt){System.out.print(prompt);return scanner.nextLine().trim();}
    private BigDecimal decimal(String prompt){String s=input(prompt);return s.isBlank()?null:new BigDecimal(s);}
    private void error(Exception e){if(e instanceof SQLException s && "23505".equals(s.getSQLState()))System.out.println("Error: Duplicate email or record.");else System.out.println("Error: "+e.getMessage());}
}
