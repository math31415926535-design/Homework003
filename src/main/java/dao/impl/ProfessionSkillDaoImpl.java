package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import dao.ProfessionSkillDao;
import model.skill.ProfessionSkill;
import util.DbConnection;

public class ProfessionSkillDaoImpl implements ProfessionSkillDao {

	private Connection conn;

	@Override
	public ProfessionSkill[] select_by_profession_id_and_max_level(String profession_id, int max_level) {
		conn = DbConnection.get_db();
		ArrayList<ProfessionSkill> profession_skill_list = new ArrayList<ProfessionSkill>();
		if (conn == null) {
			return new ProfessionSkill[0];
		}

		String sql = "select * from profession_skill where profession_id=? "
				+ "and learn_level<=? order by learn_level";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, profession_id);
			ps.setInt(2, max_level);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				ProfessionSkill profession_skill = new ProfessionSkill();
				profession_skill.set_id(rs.getInt("id"));
				profession_skill.set_profession_id(rs.getString("profession_id"));
				profession_skill.set_skill_id(rs.getString("skill_id"));
				profession_skill.set_learn_level(rs.getInt("learn_level"));
				profession_skill_list.add(profession_skill);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return profession_skill_list.toArray(new ProfessionSkill[profession_skill_list.size()]);
	}
}
