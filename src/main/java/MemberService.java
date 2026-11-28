import java.sql.SQLException;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.Locale;

public class MemberService {
    private final MemberDAO dao=new MemberDAO();
    private String email(String first,String last,LocalDate dob,String gender,String email,String phone) {
        if(first.isBlank()||last.isBlank()||gender.isBlank()||first.length()>255||last.length()>255||gender.length()>255||dob.isAfter(LocalDate.now())) throw new IllegalArgumentException("Invalid profile details.");
        email=email.trim().toLowerCase(Locale.ROOT);
        if(email.length()>255||!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) throw new IllegalArgumentException("Invalid email.");
        if(phone!=null&&phone.length()>15) throw new IllegalArgumentException("Phone must be at most 15 characters.");
        return email;
    }
    private String optional(String s){return s==null||s.isBlank()?null:s.trim();}
    public int register(String first,String last,LocalDate dob,String gender,String email,String phone) throws SQLException {
        return dao.registerMember(first,last,dob,gender,email(first,last,dob,gender,email,phone),optional(phone));
    }
    public void updateProfile(int id,String first,String last,LocalDate dob,String gender,String email,String phone) throws SQLException {
        dao.updateProfile(id,first,last,dob,gender,email(first,last,dob,gender,email,phone),optional(phone));
    }
    public boolean memberExists(int id)throws SQLException{return dao.memberExists(id);}
    public void viewProfile(int id)throws SQLException{dao.viewProfile(id);}
    private void range(BigDecimal v,String label,String max,int scale,boolean zeroAllowed){
        if(v==null)return;
        if(v.signum()<0||(!zeroAllowed&&v.signum()==0)||v.compareTo(new BigDecimal(max))>0||v.stripTrailingZeros().scale()>scale) throw new IllegalArgumentException("Invalid "+label+" (maximum "+max+", up to "+scale+" decimal places).");
    }
    private void stats(BigDecimal weight,BigDecimal fat,BigDecimal pace){range(weight,"weight","999.99",2,false);range(fat,"body fat","100",1,true);range(pace,"pace","99.99",2,false);}
    public void saveFitnessGoal(int id,BigDecimal weight,BigDecimal fat,BigDecimal pace,String other,String status)throws SQLException{
        stats(weight,fat,pace);other=optional(other);
        if(weight==null&&fat==null&&pace==null&&other==null)throw new IllegalArgumentException("Enter at least one goal.");
        if(!"in progress".equals(status)&&!"complete".equals(status))throw new IllegalArgumentException("Invalid status.");
        dao.saveFitnessGoal(id,weight,fat,pace,other,status);
    }
    public void viewFitnessGoal(int id)throws SQLException{dao.viewFitnessGoal(id);}
    public void completeGoal(int id)throws SQLException{dao.completeGoal(id);}
    public void recordHealthMetric(int id,BigDecimal weight,BigDecimal height,BigDecimal fat,BigDecimal pace,Integer heart,String notes)throws SQLException{
        stats(weight,fat,pace);range(height,"height","999.99",2,false);notes=optional(notes);
        if(heart!=null&&heart<=0)throw new IllegalArgumentException("Heart rate must be positive.");
        if(weight==null&&height==null&&fat==null&&pace==null&&heart==null&&notes==null)throw new IllegalArgumentException("Enter at least one metric or note.");
        dao.recordHealthMetric(id,weight,height,fat,pace,heart,notes);
    }
    public void viewHealthHistory(int id)throws SQLException{dao.viewHealthHistory(id);}
    public void viewDashboard(int id) throws SQLException {
        if (!dao.memberExists(id)) throw new IllegalArgumentException("Member not found.");
        dao.viewDashboard(id);
    }
}
