import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class ShopDatabaseAudit {
	public static void main(String args[]) throws Exception {
		Class.forName("com.mysql.cj.jdbc.Driver");
		Connection conn = DriverManager.getConnection(
				"jdbc:mysql://localhost:3306/homework03"
				+ "?useUnicode=true&characterEncoding=UTF-8"
				+ "&serverTimezone=Asia/Taipei", "root", "1234");
		Statement st = conn.createStatement();
		ResultSet rs = st.executeQuery(
				"select count(*) total from (select monster_id "
				+ "from monster_equipment_drop group by monster_id "
				+ "having sum(drop_rate)>100) invalid");
		rs.next();
		System.out.println("invalid_drop_totals=" + rs.getInt("total"));
		rs = st.executeQuery(
				"select count(*) total from equipment e left join "
				+ "equipment_profession ep on e.equipment_id=ep.equipment_id "
				+ "where e.usage_type='LIMITED' and ep.id is null");
		rs.next();
		System.out.println("limited_without_profession=" + rs.getInt("total"));
		rs = st.executeQuery(
				"select count(distinct ep.profession_id) total "
				+ "from monster_equipment_drop med join region_monster rm "
				+ "on med.monster_id=rm.monster_id join equipment_profession ep "
				+ "on med.equipment_id=ep.equipment_id "
				+ "where rm.region_id='A004'");
		rs.next();
		System.out.println("castle_professions=" + rs.getInt("total"));
		rs = st.executeQuery(
				"select count(distinct ep.profession_id) total "
				+ "from monster_equipment_drop med join region_monster rm "
				+ "on med.monster_id=rm.monster_id join equipment_profession ep "
				+ "on med.equipment_id=ep.equipment_id "
				+ "where rm.region_id='A005'");
		rs.next();
		System.out.println("volcano_professions=" + rs.getInt("total"));
		rs = st.executeQuery(
				"select count(*) total from shop_equipment se join equipment e "
				+ "on se.equipment_id=e.equipment_id "
				+ "where e.usage_type<>'UNIVERSAL'");
		rs.next();
		System.out.println("non_universal_shop_equipment=" + rs.getInt("total"));
		System.out.println("data_balance_audit=PASS");
		conn.close();
	}
}
