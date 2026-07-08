package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import dao.SkillEffectDao;
import model.skill.SkillEffect;
import model.skill.SkillEffectParameter;
import util.DbConnection;

public class SkillEffectDaoImpl implements SkillEffectDao {

	private Connection conn;

	@Override
	public SkillEffect[] select_by_skill_id(String skill_id) {
		conn = DbConnection.get_db();
		ArrayList<SkillEffect> effects = new ArrayList<SkillEffect>();
		if (conn == null) return new SkillEffect[0];
		String sql = "select se.id skill_effect_row_id,se.skill_effect_id,"
				+ "se.skill_id,se.effect_id,se.effect_order,se.target_type,"
				+ "e.effect_name,e.effect_type,e.effect_description,e.icon_index "
				+ "from skill_effect se join effect e "
				+ "on se.effect_id=e.effect_id "
				+ "where se.skill_id=? order by se.effect_order,se.id";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, skill_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				SkillEffect effect = new SkillEffect();
				effect.set_id(rs.getInt("skill_effect_row_id"));
				effect.set_skill_effect_id(rs.getString("skill_effect_id"));
				effect.set_skill_id(rs.getString("skill_id"));
				effect.set_effect_id(rs.getString("effect_id"));
				effect.set_effect_order(rs.getInt("effect_order"));
				effect.set_target_type(rs.getString("target_type"));
				effect.set_effect_name(rs.getString("effect_name"));
				effect.set_effect_type(rs.getString("effect_type"));
				effect.set_effect_description(
						rs.getString("effect_description"));
				effect.set_icon_index(rs.getInt("icon_index"));
				effect.set_parameters(select_parameters(
						effect.get_skill_effect_id()));
				effects.add(effect);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return effects.toArray(new SkillEffect[effects.size()]);
	}

	private SkillEffectParameter[] select_parameters(String skill_effect_id)
			throws SQLException {
		ArrayList<SkillEffectParameter> parameters =
				new ArrayList<SkillEffectParameter>();
		PreparedStatement ps = conn.prepareStatement(
				"select * from skill_effect_parameter "
				+ "where skill_effect_id=? order by id");
		ps.setString(1, skill_effect_id);
		ResultSet rs = ps.executeQuery();
		while (rs.next()) {
			SkillEffectParameter parameter = new SkillEffectParameter();
			parameter.set_id(rs.getInt("id"));
			parameter.set_skill_effect_id(rs.getString("skill_effect_id"));
			parameter.set_parameter_name(rs.getString("parameter_name"));
			parameter.set_parameter_type(rs.getString("parameter_type"));
			parameter.set_parameter_value(rs.getString("parameter_value"));
			parameters.add(parameter);
		}
		return parameters.toArray(
				new SkillEffectParameter[parameters.size()]);
	}
}
