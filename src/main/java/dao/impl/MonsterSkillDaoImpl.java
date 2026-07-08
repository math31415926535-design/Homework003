package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import dao.MonsterSkillDao;
import model.monster.MonsterSkill;
import util.DbConnection;

public class MonsterSkillDaoImpl implements MonsterSkillDao {

	private Connection conn;

	@Override
	public MonsterSkill[] select_by_monster_id(String monster_id) {
		conn = DbConnection.get_db();
		ArrayList<MonsterSkill> monster_skill_list = new ArrayList<MonsterSkill>();
		if (conn == null) {
			return new MonsterSkill[0];
		}

		String sql = "select * from monster_skill where monster_id=? order by priority";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, monster_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				MonsterSkill monster_skill = new MonsterSkill();
				monster_skill.set_id(rs.getInt("id"));
				monster_skill.set_monster_id(rs.getString("monster_id"));
				monster_skill.set_skill_id(rs.getString("skill_id"));
				monster_skill.set_use_weight(rs.getInt("use_weight"));
				monster_skill.set_priority(rs.getInt("priority"));
				monster_skill_list.add(monster_skill);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return monster_skill_list.toArray(new MonsterSkill[monster_skill_list.size()]);
	}
}
