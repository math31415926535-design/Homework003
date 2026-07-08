package service.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import dao.impl.CharacterDaoImpl;
import dao.impl.MemberDaoImpl;
import model.account.Member;
import model.character.Character;
import model.character.Profession;
import service.MemberService;
import util.DbConnection;

public class MemberServiceImpl implements MemberService {

	private MemberDaoImpl member_dao = new MemberDaoImpl();
	private CharacterDaoImpl character_dao = new CharacterDaoImpl();
	private TraitServiceImpl trait_service = new TraitServiceImpl();
	private EquipmentServiceImpl equipment_service = new EquipmentServiceImpl();

	@Override
	public Member login(String username, String password) {
		if (is_blank(username) || is_blank(password)) {
			return null;
		}
		return member_dao.select_by_username_and_password(username.trim(), password);
	}

	@Override
	public Member register(String username, String password, String name) {
		if (is_blank(username) || is_blank(password) || is_blank(name)
				|| username.trim().length() < 4 || password.length() < 4
				|| !username_is_available(username.trim())) {
			return null;
		}
		return member_dao.insert(new Member(username.trim(), password, name.trim()));
	}

	@Override
	public boolean username_is_available(String username) {
		return !is_blank(username) && member_dao.select_by_username(username.trim()) == null;
	}

	@Override
	public Character[] load_characters(int member_id) {
		Character characters[] = character_dao.select_by_member_id(member_id);
		for (int i = 0; i < characters.length; i++) {
			trait_service.apply_character_traits(characters[i]);
			equipment_service.apply_equipment(characters[i]);
		}
		return characters;
	}

	@Override
	public Profession[] load_professions() {
		ArrayList<Profession> professions = new ArrayList<Profession>();
		Connection conn = DbConnection.get_db();
		if (conn == null) {
			return new Profession[0];
		}
		try {
			PreparedStatement ps = conn.prepareStatement("select * from profession order by id");
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				Profession profession = new Profession();
				profession.set_id(rs.getInt("id"));
				profession.set_profession_id(rs.getString("profession_id"));
				profession.set_profession_name(rs.getString("profession_name"));
				profession.set_description(rs.getString("description"));
				profession.set_growth_hp(rs.getInt("growth_hp"));
				profession.set_growth_mp(rs.getInt("growth_mp"));
				profession.set_growth_atk(rs.getInt("growth_atk"));
				profession.set_growth_ap(rs.getInt("growth_ap"));
				profession.set_growth_def(rs.getInt("growth_def"));
				profession.set_growth_mdef(rs.getInt("growth_mdef"));
				profession.set_growth_speed(rs.getInt("growth_speed"));
				professions.add(profession);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return professions.toArray(new Profession[professions.size()]);
	}

	@Override
	public Character create_character(int member_id, String character_name, String profession_id) {
		if (member_id <= 0 || is_blank(character_name) || is_blank(profession_id)) {
			return null;
		}
		Connection conn = DbConnection.get_db();
		if (conn == null) {
			return null;
		}
		int values[] = base_values(profession_id);
		try {
			conn.setAutoCommit(false);
			String character_id = next_character_id(conn);
			String sql = "insert into game_character(character_id,member_id,character_name,profession_id,"
					+ "level,experience,base_skill_slot_count,base_hp,base_mp,base_atk,base_ap,base_def,"
					+ "base_mdef,base_speed,current_hp,current_mp) values(?,?,?,?,1,0,4,?,?,?,?,?,?,?,?,?)";
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, character_id);
			ps.setInt(2, member_id);
			ps.setString(3, character_name.trim());
			ps.setString(4, profession_id);
			for (int i = 0; i < 7; i++) {
				ps.setInt(5 + i, values[i]);
			}
			ps.setInt(12, values[0]);
			ps.setInt(13, values[1]);
			ps.executeUpdate();

			PreparedStatement skill = conn.prepareStatement(
					"insert into character_skill(character_id,skill_id,equipped,slot_number) "
					+ "select ?,skill_id,true,2 from profession_skill "
					+ "where profession_id=? and learn_level=1 order by id limit 1");
			skill.setString(1, character_id);
			skill.setString(2, profession_id);
			skill.executeUpdate();
			PreparedStatement heal = conn.prepareStatement(
					"insert into character_skill(character_id,skill_id,equipped,slot_number) values(?,'S001',true,1)");
			heal.setString(1, character_id);
			heal.executeUpdate();
			PreparedStatement items = conn.prepareStatement(
					"insert into character_item(character_id,item_id,quantity) values(?,'I001',5),(?,'I002',3)");
			items.setString(1, character_id);
			items.setString(2, character_id);
			items.executeUpdate();
			conn.commit();
			conn.setAutoCommit(true);
			Character character = character_dao.select_by_character_id(character_id);
			trait_service.apply_character_traits(character);
			equipment_service.apply_equipment(character);
			character.set_current_hp(character.get_hp().get_actual_value());
			character.set_current_mp(character.get_mp().get_actual_value());
			character_dao.update_current_status(character);
			return character;
		} catch (SQLException e) {
			try {
				conn.rollback();
				conn.setAutoCommit(true);
			} catch (SQLException ignored) {
			}
			e.printStackTrace();
			return null;
		}
	}

	private String next_character_id(Connection conn) throws SQLException {
		Statement statement = conn.createStatement();
		ResultSet rs = statement.executeQuery(
				"select coalesce(max(cast(substring(character_id,2) as unsigned)),0)+1 from game_character");
		rs.next();
		return String.format("C%03d", rs.getInt(1));
	}

	private int[] base_values(String profession_id) {
		if ("E002".equals(profession_id)) return new int[] {300, 300, 15, 60, 20, 35, 100};
		if ("E003".equals(profession_id)) return new int[] {350, 120, 45, 20, 25, 20, 120};
		if ("E004".equals(profession_id)) return new int[] {470, 150, 28, 45, 45, 50, 92};
		if ("E005".equals(profession_id)) return new int[] {365, 130, 48, 22, 28, 25, 118};
		if ("E006".equals(profession_id)) return new int[] {330, 280, 18, 55, 26, 35, 98};
		return new int[] {500, 80, 50, 10, 40, 28, 100};
	}

	private boolean is_blank(String value) {
		return value == null || value.trim().equals("");
	}
}
