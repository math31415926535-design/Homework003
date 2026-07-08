package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import dao.SkillDao;
import model.skill.Skill;
import util.DbConnection;

public class SkillDaoImpl implements SkillDao {

	private Connection conn;

	@Override
	public Skill select_by_skill_id(String skill_id) {
		conn = DbConnection.get_db();
		Skill skill = null;
		if (conn == null) {
			return null;
		}

		String sql = "select * from skill where skill_id=?";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, skill_id);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				skill = read_skill(rs);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return skill;
	}

	@Override
	public Skill[] select_learned_by_character_id(String character_id) {
		conn = DbConnection.get_db();
		ArrayList<Skill> skill_list = new ArrayList<Skill>();
		if (conn == null) {
			return new Skill[0];
		}

		String sql = "select s.* from character_skill cs join skill s on cs.skill_id=s.skill_id "
				+ "where cs.character_id=? order by cs.id";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, character_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				skill_list.add(read_skill(rs));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return skill_list.toArray(new Skill[skill_list.size()]);
	}

	@Override
	public Skill[] select_equipped_by_character_id(String character_id) {
		conn = DbConnection.get_db();
		ArrayList<Skill> skill_list = new ArrayList<Skill>();
		if (conn == null) {
			return new Skill[0];
		}

		String sql = "select s.* from character_skill cs join skill s on cs.skill_id=s.skill_id "
				+ "where cs.character_id=? and cs.equipped=true order by cs.slot_number";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, character_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				skill_list.add(read_skill(rs));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return skill_list.toArray(new Skill[skill_list.size()]);
	}

	private Skill read_skill(ResultSet rs) throws SQLException {
		Skill skill = new Skill();
		skill.set_id(rs.getInt("id"));
		skill.set_skill_id(rs.getString("skill_id"));
		skill.set_skill_name(rs.getString("skill_name"));
		skill.set_description(rs.getString("description"));
		skill.set_skill_type(rs.getString("skill_type"));
		skill.set_base_power(rs.getInt("base_power"));
		skill.set_scaling_percent(rs.getDouble("scaling_percent"));
		skill.set_mp_cost(rs.getInt("mp_cost"));
		return skill;
	}
}
