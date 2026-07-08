import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

import model.character.Character;
import service.impl.BattleServiceImpl;
import service.impl.ShopServiceImpl;

public class SpecialEquipmentAudit {
	public static void main(String args[]) throws Exception {
		Class.forName("com.mysql.cj.jdbc.Driver");
		Connection conn = DriverManager.getConnection(
				"jdbc:mysql://localhost:3306/homework03"
				+ "?useUnicode=true&characterEncoding=UTF-8"
				+ "&serverTimezone=Asia/Taipei", "root", "1234");
		Statement st = conn.createStatement();
		String character_id = "CFEATURETEST";
		cleanup(st, character_id);
		try {
			st.executeUpdate("insert into game_character(character_id,"
					+ "character_name,level,gold,base_hp,base_mp,base_speed,"
					+ "current_hp,current_mp) values('CFEATURETEST',"
					+ "'特色裝備驗證',20,50000,500,300,100,250,100)");
			st.executeUpdate("insert into character_item(character_id,item_id,quantity) "
					+ "values('CFEATURETEST','I107',99),"
					+ "('CFEATURETEST','I108',99),('CFEATURETEST','I109',99),"
					+ "('CFEATURETEST','I110',99),('CFEATURETEST','I111',99)");
			ShopServiceImpl shop_service = new ShopServiceImpl();
			for (int id = 11; id <= 15; id++) {
				String result = shop_service.buy_equipment(character_id, id);
				if (!result.startsWith("購買成功")) throw new Exception(result);
			}
			String limited = shop_service.buy_equipment(character_id, 11);
			if (!limited.startsWith("這件商會限定")) {
				throw new Exception("限購判定失敗：" + limited);
			}
			st.executeUpdate("update character_equipment set equipped_slot="
					+ "case equipment_id when 'EQ067' then 'ACCESSORY_1' "
					+ "when 'EQ068' then 'SHOES' when 'EQ069' then 'OFF_HAND' "
					+ "when 'EQ070' then 'ACCESSORY_2' else null end "
					+ "where character_id='CFEATURETEST'");
			BattleServiceImpl battle_service = new BattleServiceImpl();
			Character character = battle_service.load_character(character_id);
			if (character.get_battle_end_recover_percent() != 8
					|| character.get_battle_start_action_percent() != 15
					|| character.get_loot_drop_bonus_percent() != 15
					|| character.get_gold_reward_bonus_percent() != 15) {
				throw new Exception("商會裝備效果載入失敗");
			}
			st.executeUpdate("update character_equipment set equipped_slot=null "
					+ "where character_id='CFEATURETEST' and equipment_id='EQ070'");
			st.executeUpdate("update character_equipment set equipped_slot='ACCESSORY_2' "
					+ "where character_id='CFEATURETEST' and equipment_id='EQ071'");
			character = battle_service.load_character(character_id);
			if (character.get_experience_reward_bonus_percent() != 10) {
				throw new Exception("經驗裝備效果載入失敗");
			}
			ResultSet rs = st.executeQuery(
					"select count(*) total from character_shop_purchase "
					+ "where character_id='CFEATURETEST'");
			rs.next();
			System.out.println("limited_purchase_records=" + rs.getInt("total"));
			System.out.println("special_equipment_test=PASS");
		} finally {
			cleanup(st, character_id);
			conn.close();
		}
	}

	private static void cleanup(Statement st, String character_id)
			throws Exception {
		st.executeUpdate("delete from character_shop_purchase "
				+ "where character_id='" + character_id + "'");
		st.executeUpdate("delete from shop_buyback where character_id='"
				+ character_id + "'");
		st.executeUpdate("delete from character_equipment where character_id='"
				+ character_id + "'");
		st.executeUpdate("delete from character_item where character_id='"
				+ character_id + "'");
		st.executeUpdate("delete from game_character where character_id='"
				+ character_id + "'");
	}
}
