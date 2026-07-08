
import java.sql.*;
public class UpdateKillingIntentBuff {
 public static void main(String[] args)throws Exception{
  Class.forName("com.mysql.cj.jdbc.Driver");
  Connection c=DriverManager.getConnection("jdbc:mysql://localhost:3306/homework03?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Taipei","root","1234");
  c.setAutoCommit(false);
  PreparedStatement b=c.prepareStatement("insert into buff(id,buff_id,buff_name,buff_description,stack_type,max_stack) values(?,?,?,?,?,?) on duplicate key update buff_name=values(buff_name),buff_description=values(buff_description),stack_type=values(stack_type),max_stack=values(max_stack)");
  b.setInt(1,22);b.setString(2,"B015");b.setString(3,"殺意");b.setString(4,"爆擊時獲得1層殺意，最高3層；每層使本次傷害追加10%真實傷害。");b.setString(5,"STACK");b.setInt(6,3);b.executeUpdate();
  PreparedStatement e=c.prepareStatement("insert into buff_effect(id,buff_effect_id,buff_id,buff_effect_name,trigger_type,effect_type,effect_description) values(?,?,?,?,?,?,?) on duplicate key update buff_id=values(buff_id),buff_effect_name=values(buff_effect_name),trigger_type=values(trigger_type),effect_type=values(effect_type),effect_description=values(effect_description)");
  e.setInt(1,31);e.setString(2,"BE015");e.setString(3,"B015");e.setString(4,"殺意");e.setString(5,"PASSIVE");e.setString(6,"KILLING_INTENT");e.setString(7,"每層殺意使本次傷害追加10%真實傷害");e.executeUpdate();
  Statement s=c.createStatement();s.executeUpdate("alter table buff auto_increment=23");s.executeUpdate("alter table buff_effect auto_increment=32");
  c.commit();c.close();System.out.println("db updated");
 }
}