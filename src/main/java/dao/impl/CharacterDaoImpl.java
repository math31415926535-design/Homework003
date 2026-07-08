package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import dao.CharacterDao;
import model.character.Character;
import util.DbConnection;

public class CharacterDaoImpl implements CharacterDao {

	private Connection conn;

	@Override
	public Character select_by_character_id(String character_id) {
		conn = DbConnection.get_db();
		Character character = null;
		if (conn == null) {
			return null;
		}

		String sql = "select c.*, "
				+ "p.growth_hp as profession_growth_hp, "
				+ "p.growth_mp as profession_growth_mp, "
				+ "p.growth_atk as profession_growth_atk, "
				+ "p.growth_ap as profession_growth_ap, "
				+ "p.growth_def as profession_growth_def, "
				+ "p.growth_mdef as profession_growth_mdef, "
				+ "p.growth_speed as profession_growth_speed "
				+ "from game_character c left join profession p "
				+ "on c.profession_id=p.profession_id where c.character_id=?";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, character_id);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				character = read_character(rs);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return character;
	}

	@Override
	public Character[] select_all() {
		return select_many(null);
	}

	@Override
	public Character[] select_by_member_id(int member_id) {
		return select_many(Integer.valueOf(member_id));
	}

	private Character[] select_many(Integer member_id) {
		conn = DbConnection.get_db();
		ArrayList<Character> character_list = new ArrayList<Character>();
		if (conn == null) {
			return new Character[0];
		}

		String sql = "select c.*, "
				+ "p.growth_hp as profession_growth_hp, "
				+ "p.growth_mp as profession_growth_mp, "
				+ "p.growth_atk as profession_growth_atk, "
				+ "p.growth_ap as profession_growth_ap, "
				+ "p.growth_def as profession_growth_def, "
				+ "p.growth_mdef as profession_growth_mdef, "
				+ "p.growth_speed as profession_growth_speed "
				+ "from game_character c left join profession p "
				+ "on c.profession_id=p.profession_id "
				+ (member_id == null ? "" : "where c.member_id=? ")
				+ "order by c.id";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			if (member_id != null) {
				ps.setInt(1, member_id.intValue());
			}
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				character_list.add(read_character(rs));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return character_list.toArray(new Character[character_list.size()]);
	}

	@Override
	public boolean update_current_status(Character character) {
		conn = DbConnection.get_db();
		if (conn == null || character == null) {
			return false;
		}
		String sql = "update game_character set current_hp=?, current_mp=? where character_id=?";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setInt(1, character.get_current_hp());
			ps.setInt(2, character.get_current_mp());
			ps.setString(3, character.get_character_id());
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	@Override
	public boolean update_progress(Character character) {
		conn = DbConnection.get_db();
		if (conn == null || character == null) {
			return false;
		}
		String sql = "update game_character set level=?,experience=?,gold=?,current_hp=?,current_mp=? "
				+ "where character_id=?";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setInt(1, character.get_level());
			ps.setLong(2, character.get_experience());
			ps.setLong(3, character.get_gold());
			ps.setInt(4, character.get_current_hp());
			ps.setInt(5, character.get_current_mp());
			ps.setString(6, character.get_character_id());
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	private Character read_character(ResultSet rs) throws SQLException {
		Character character = new Character();
		character.set_id(rs.getInt("id"));
		character.set_character_id(rs.getString("character_id"));
		character.set_member_id(rs.getInt("member_id"));
		character.set_character_name(rs.getString("character_name"));
		character.set_profession_id(rs.getString("profession_id"));
		character.set_level(rs.getInt("level"));
		character.set_experience(rs.getLong("experience"));
		character.set_gold(rs.getLong("gold"));
		character.set_base_skill_slot_count(rs.getInt("base_skill_slot_count"));
		character.set_base_hp(rs.getInt("base_hp"));
		character.set_base_mp(rs.getInt("base_mp"));
		character.set_base_atk(rs.getInt("base_atk"));
		character.set_base_ap(rs.getInt("base_ap"));
		character.set_base_def(rs.getInt("base_def"));
		character.set_base_mdef(rs.getInt("base_mdef"));
		character.set_base_speed(rs.getInt("base_speed"));
		character.set_growth_hp(rs.getInt("profession_growth_hp"));
		character.set_growth_mp(rs.getInt("profession_growth_mp"));
		character.set_growth_atk(rs.getInt("profession_growth_atk"));
		character.set_growth_ap(rs.getInt("profession_growth_ap"));
		character.set_growth_def(rs.getInt("profession_growth_def"));
		character.set_growth_mdef(rs.getInt("profession_growth_mdef"));
		character.set_growth_speed(rs.getInt("profession_growth_speed"));
		character.calculate_level_stats();
		character.set_current_hp(rs.getInt("current_hp"));
		character.set_current_mp(rs.getInt("current_mp"));
		return character;
	}
}
