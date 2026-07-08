package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 為既有玩家資料庫補上新版內容，不需要刪除或重建原有資料。
 */
public final class GameDataMigration {

	private static boolean completed;

	private GameDataMigration() {
	}

	public static synchronized void ensure_latest_content() {
		if (completed) return;
		Connection conn = DbConnection.get_db();
		if (conn == null) return;
		try {
			ensure_stage_monster_table(conn);
			ensure_character_stage_progress_table(conn);
			update_skill_descriptions(conn);
			save_skill(conn, "S040", "暴風脈動",
					"喚起風暴巨鷹的迅捷：本次行動後獲得50%行動值，之後3次行動結束再獲得50%。",
					"SUPPORT", 0, 0, 35);
			save_skill(conn, "S041", "古樹庇護",
					"召來古樹守衛的樹皮，獲得120點護盾與25%防禦，持續3回合。",
					"SUPPORT", 0, 0, 28);
			save_skill(conn, "S042", "晶核共鳴",
					"引動岩窟晶核，造成魔法傷害並提升25%速度、20%攻擊與20%魔力，持續3回合。",
					"MAGICAL", 55, 120, 30);
			save_skill(conn, "S043", "將軍戰意",
					"繼承亡國將軍的戰意，獲得90點護盾與25%攻擊，持續3回合。",
					"SUPPORT", 0, 0, 32);
			save_skill(conn, "S044", "赤龍怒焰",
					"釋放赤龍火焰造成魔法傷害，並降低敵人20%攻擊與20%魔力3回合。",
					"MAGICAL", 125, 205, 58);

			save_item(conn, "I301", "暴風脈動技能卷軸", "SKILL_SCROLL",
					"風暴巨鷹遺留的稀有卷軸，使用後學會全職業通用技能「暴風脈動」。", 1, 500);
			save_item(conn, "I302", "古樹庇護技能卷軸", "SKILL_SCROLL",
					"古樹守衛守護聖域的秘法，使用後學會全職業通用技能「古樹庇護」。", 1, 420);
			save_item(conn, "I303", "晶核共鳴技能卷軸", "SKILL_SCROLL",
					"岩窟魔像核心刻下的術式，使用後學會全職業通用技能「晶核共鳴」。", 1, 460);
			save_item(conn, "I304", "將軍戰意技能卷軸", "SKILL_SCROLL",
					"亡國將軍百年戰意凝成的卷軸，使用後學會全職業通用技能「將軍戰意」。", 1, 560);
			save_item(conn, "I305", "赤龍怒焰技能卷軸", "SKILL_SCROLL",
					"赤焰亞龍殘留的怒火凝成的卷軸，使用後學會全職業通用技能「赤龍怒焰」。", 1, 700);

			save_drop(conn, "M002", "I302", 3);
			save_drop(conn, "M003", "I302", 18);
			save_drop(conn, "M005", "I303", 3);
			save_drop(conn, "M006", "I303", 18);
			save_drop(conn, "M008", "I301", 4);
			save_drop(conn, "M009", "I301", 20);
			save_drop(conn, "M011", "I304", 4);
			save_drop(conn, "M012", "I304", 20);
			save_drop(conn, "M014", "I305", 4);
			save_drop(conn, "M015", "I305", 20);

			save_skill_buff(conn, "S040", "B006", 3);
			save_skill_buff_parameter(conn, "S040", "B006", "action_percent", "DOUBLE", "50", "BE006");
			save_skill_buff(conn, "S041", "B005", 3);
			save_skill_buff_parameter(conn, "S041", "B005", "flat_value", "INT", "120", "BE005");
			save_skill_buff(conn, "S041", "B003", 3);
			save_skill_buff_parameter(conn, "S041", "B003", "percent", "DOUBLE", "25", "BE003");
			save_skill_buff(conn, "S042", "B004", 3);
			save_skill_buff_parameter(conn, "S042", "B004", "percent", "DOUBLE", "25", "BE004");
			save_skill_buff(conn, "S042", "B001", 3);
			save_skill_buff_parameter(conn, "S042", "B001", "percent", "DOUBLE", "20", "BE001");
			save_skill_buff(conn, "S042", "B002", 3);
			save_skill_buff_parameter(conn, "S042", "B002", "percent", "DOUBLE", "20", "BE002");
			save_skill_buff(conn, "S043", "B005", 3);
			save_skill_buff_parameter(conn, "S043", "B005", "flat_value", "INT", "90", "BE005");
			save_skill_buff(conn, "S043", "B001", 3);
			save_skill_buff_parameter(conn, "S043", "B001", "percent", "DOUBLE", "25", "BE001");
			save_skill_buff(conn, "S044", "B007", 3);
			save_skill_buff_parameter(conn, "S044", "B007", "percent", "DOUBLE", "-20", "BE007");
			save_skill_buff(conn, "S044", "B008", 3);
			save_skill_buff_parameter(conn, "S044", "B008", "percent", "DOUBLE", "-20", "BE008");
			completed = true;
		} catch (SQLException e) {
			System.err.println("補充遊戲內容時發生錯誤：" + e.getMessage());
		}
	}

	private static void ensure_stage_monster_table(Connection conn) throws SQLException {
		conn.createStatement().executeUpdate("create table if not exists stage_monster("
				+ "id int primary key auto_increment,"
				+ "stage_id varchar(45),monster_id varchar(45),"
				+ "min_level int default 1,max_level int default 1,"
				+ "spawn_weight int default 0)");
		conn.createStatement().executeUpdate(
				"insert into stage_monster(stage_id,monster_id,min_level,max_level,spawn_weight) "
				+ "select s.stage_id,rm.monster_id,rm.min_level,rm.max_level,rm.spawn_weight "
				+ "from adventure_stage s join region_monster rm on s.region_id=rm.region_id "
				+ "join monster m on rm.monster_id=m.monster_id and s.rank_id=m.rank_id "
				+ "where not exists(select 1 from stage_monster)");
	}

	private static void ensure_character_stage_progress_table(Connection conn)
			throws SQLException {
		conn.createStatement().executeUpdate(
				"create table if not exists character_stage_progress("
				+ "id int not null auto_increment,"
				+ "character_id varchar(45) not null,"
				+ "stage_id varchar(45) not null,"
				+ "clear_count int default 0,"
				+ "first_clear_time datetime null,"
				+ "last_clear_time datetime null,"
				+ "primary key(id),"
				+ "unique key uk_character_stage(character_id,stage_id)) "
				+ "engine=InnoDB default charset=utf8mb4 "
				+ "collate=utf8mb4_unicode_ci");
	}

	private static void update_skill_descriptions(Connection conn) throws SQLException {
		String values[][] = {
			{"S001", "立即恢復自身生命值，恢復量會隨 AP 提升。"},
			{"S002", "以武器攻擊一名敵人，造成穩定的物理傷害。"},
			{"S003", "沉重打擊敵人，同時獲得60點護盾與20%防禦，持續2回合。"},
			{"S004", "發射火球造成魔法傷害，行動後保留10%行動值。"},
			{"S005", "釋放強力魔法衝擊，並使自身 AP 提升20%，持續2回合。"},
			{"S006", "連續揮動武器造成傷害，行動結束後保留20%行動值。"},
			{"S007", "快速接近敵人造成傷害，行動後保留20%行動值並提升30%速度3回合。"},
			{"S008", "以利齒撕咬目標，造成物理傷害。"},
			{"S009", "猛然撲向目標，造成較高的物理傷害。"},
			{"S010", "以藤蔓抽擊目標，造成物理傷害。"},
			{"S011", "凝聚自然魔力攻擊目標，造成魔法傷害。"},
			{"S012", "旋轉武器造成強力傷害，並提升20%攻擊2回合。"},
			{"S013", "消耗目前生命重創敵人，傷害會隨已損失生命值大幅提高。"},
			{"S014", "以冰槍貫穿敵人造成魔法傷害，並提升20%速度2回合。"},
			{"S015", "召喚隕石造成巨大魔法傷害，並提升30% AP 2回合。"},
			{"S016", "高速刃舞造成傷害，行動後保留35%行動值並提升40%速度3回合。"},
			{"S017", "瞄準弱點發動致命攻擊，行動後保留50%行動值。"},
			{"S018", "以盾牌撞擊敵人，造成物理傷害。"},
			{"S019", "將聖光附於武器造成魔法傷害，並提升15%防禦2回合。"},
			{"S020", "獲得150點護盾，護盾存在期間反彈30%受到的傷害，持續3回合。"},
			{"S021", "降下神聖審判重創敵人，同時獲得80點護盾2回合。"},
			{"S022", "精準射穿敵人的護甲，造成物理傷害。"},
			{"S023", "高速連射壓制敵人，行動後保留25%行動值。"},
			{"S024", "與獵鷹協同攻擊，行動後保留25%行動值並提升30%速度3回合。"},
			{"S025", "從高空落下密集箭雨，行動後保留40%行動值。"},
			{"S026", "以聖光恢復自身生命值，並獲得30點護盾2回合。"},
			{"S027", "以聖言造成魔法傷害，並提升15% AP 2回合。"},
			{"S028", "大幅恢復自身生命值，並獲得80點護盾與20%防禦3回合。"},
			{"S029", "召喚天光造成強力魔法傷害，並提升25% AP 2回合。"}
		};
		PreparedStatement ps = conn.prepareStatement(
				"update skill set description=? where skill_id=?");
		for (int i = 0; i < values.length; i++) {
			ps.setString(1, values[i][1]);
			ps.setString(2, values[i][0]);
			ps.executeUpdate();
		}
	}

	private static void save_skill(Connection conn, String id, String name, String description,
			String type, int power, double scaling, int mp) throws SQLException {
		PreparedStatement find = conn.prepareStatement("select id from skill where skill_id=? limit 1");
		find.setString(1, id);
		ResultSet rs = find.executeQuery();
		PreparedStatement ps;
		if (rs.next()) {
			ps = conn.prepareStatement("update skill set skill_name=?,description=?,skill_type=?,"
					+ "base_power=?,scaling_percent=?,mp_cost=? where id=?");
			ps.setInt(7, rs.getInt(1));
		} else {
			ps = conn.prepareStatement("insert into skill(skill_name,description,skill_type,"
					+ "base_power,scaling_percent,mp_cost,skill_id) values(?,?,?,?,?,?,?)");
			ps.setString(7, id);
		}
		ps.setString(1, name); ps.setString(2, description); ps.setString(3, type);
		ps.setInt(4, power); ps.setDouble(5, scaling); ps.setInt(6, mp);
		ps.executeUpdate();
	}

	private static void save_item(Connection conn, String id, String name, String type,
			String description, int max_stack, int price) throws SQLException {
		PreparedStatement find = conn.prepareStatement("select id from item where item_id=? limit 1");
		find.setString(1, id);
		ResultSet rs = find.executeQuery();
		PreparedStatement ps;
		if (rs.next()) {
			ps = conn.prepareStatement("update item set item_name=?,item_type=?,description=?,"
					+ "max_stack=?,sell_price=? where id=?");
			ps.setInt(6, rs.getInt(1));
		} else {
			ps = conn.prepareStatement("insert into item(item_name,item_type,description,max_stack,"
					+ "sell_price,item_id) values(?,?,?,?,?,?)");
			ps.setString(6, id);
		}
		ps.setString(1, name); ps.setString(2, type); ps.setString(3, description);
		ps.setInt(4, max_stack); ps.setInt(5, price);
		ps.executeUpdate();
	}

	private static void save_drop(Connection conn, String monster_id, String item_id,
			double rate) throws SQLException {
		PreparedStatement find = conn.prepareStatement(
				"select id from monster_drop where monster_id=? and item_id=? limit 1");
		find.setString(1, monster_id); find.setString(2, item_id);
		ResultSet rs = find.executeQuery();
		if (rs.next()) {
			PreparedStatement ps = conn.prepareStatement(
					"update monster_drop set drop_rate=?,min_quantity=1,max_quantity=1 where id=?");
			ps.setDouble(1, rate); ps.setInt(2, rs.getInt(1)); ps.executeUpdate();
		} else {
			PreparedStatement ps = conn.prepareStatement("insert into monster_drop"
					+ "(monster_id,item_id,drop_rate,min_quantity,max_quantity) values(?,?,?,1,1)");
			ps.setString(1, monster_id); ps.setString(2, item_id); ps.setDouble(3, rate);
			ps.executeUpdate();
		}
	}

	private static void save_skill_buff(Connection conn, String skill_id, String buff_id,
			int duration) throws SQLException {
		PreparedStatement find = conn.prepareStatement(
				"select id from skill_buff where skill_id=? and buff_id=? limit 1");
		find.setString(1, skill_id); find.setString(2, buff_id);
		ResultSet rs = find.executeQuery();
		if (rs.next()) {
			PreparedStatement ps = conn.prepareStatement(
					"update skill_buff set duration_turn=? where id=?");
			ps.setInt(1, duration); ps.setInt(2, rs.getInt(1)); ps.executeUpdate();
		} else {
			PreparedStatement ps = conn.prepareStatement(
					"insert into skill_buff(skill_id,buff_id,duration_turn) values(?,?,?)");
			ps.setString(1, skill_id); ps.setString(2, buff_id); ps.setInt(3, duration);
			ps.executeUpdate();
		}
	}

	private static void save_skill_buff_parameter(Connection conn, String skill_id, String buff_id,
			String name, String type, String value, String effect_id) throws SQLException {
		PreparedStatement find = conn.prepareStatement(
				"select id from skill_buff_parameter where skill_id=? and buff_id=? "
				+ "and parameter_name=? and buff_effect_id=? limit 1");
		find.setString(1, skill_id); find.setString(2, buff_id);
		find.setString(3, name); find.setString(4, effect_id);
		ResultSet rs = find.executeQuery();
		if (rs.next()) {
			PreparedStatement ps = conn.prepareStatement(
					"update skill_buff_parameter set parameter_type=?,parameter_value=? where id=?");
			ps.setString(1, type); ps.setString(2, value); ps.setInt(3, rs.getInt(1));
			ps.executeUpdate();
		} else {
			PreparedStatement ps = conn.prepareStatement(
					"insert into skill_buff_parameter(skill_id,buff_id,parameter_name,"
					+ "parameter_type,parameter_value,buff_effect_id) values(?,?,?,?,?,?)");
			ps.setString(1, skill_id); ps.setString(2, buff_id); ps.setString(3, name);
			ps.setString(4, type); ps.setString(5, value); ps.setString(6, effect_id);
			ps.executeUpdate();
		}
	}
}
