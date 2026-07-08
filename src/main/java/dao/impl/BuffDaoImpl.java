package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import dao.BuffDao;
import model.buff.Buff;
import model.buff.BuffEffect;
import model.buff.BuffEffectParameter;
import model.buff.SkillBuff;
import util.DbConnection;

public class BuffDaoImpl implements BuffDao {

	private Connection conn;

	@Override
	public SkillBuff[] select_by_skill_id(String skill_id) {
		conn = DbConnection.get_db();
		ArrayList<SkillBuff> skill_buffs = new ArrayList<SkillBuff>();
		if (conn == null) return new SkillBuff[0];
		String sql = "select sb.id skill_buff_id,sb.skill_id,"
				+ "sb.buff_id,sb.duration_turn,b.* from skill_buff sb "
				+ "join buff b on sb.buff_id=b.buff_id "
				+ "where sb.skill_id=? order by sb.id";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, skill_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				Buff buff = new Buff();
				buff.set_id(rs.getInt("id"));
				buff.set_buff_id(rs.getString("buff_id"));
				buff.set_buff_name(rs.getString("buff_name"));
				buff.set_buff_description(rs.getString("buff_description"));
				buff.set_stack_type(rs.getString("stack_type"));
				buff.set_max_stack(rs.getInt("max_stack"));
				buff.set_effects(select_effects(
						buff.get_buff_id(), skill_id));
				SkillBuff skill_buff = new SkillBuff();
				skill_buff.set_id(rs.getInt("skill_buff_id"));
				skill_buff.set_skill_id(rs.getString("skill_id"));
				skill_buff.set_buff_id(rs.getString("buff_id"));
				skill_buff.set_duration_turn(rs.getInt("duration_turn"));
				skill_buff.set_buff(buff);
				skill_buffs.add(skill_buff);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return skill_buffs.toArray(new SkillBuff[skill_buffs.size()]);
	}

	private BuffEffect[] select_effects(String buff_id, String skill_id)
			throws SQLException {
		ArrayList<BuffEffect> effects = new ArrayList<BuffEffect>();
		PreparedStatement ps = conn.prepareStatement(
				"select * from buff_effect where buff_id=? order by id");
		ps.setString(1, buff_id);
		ResultSet rs = ps.executeQuery();
		while (rs.next()) {
			BuffEffect effect = new BuffEffect();
			effect.set_id(rs.getInt("id"));
			effect.set_buff_effect_id(rs.getString("buff_effect_id"));
			effect.set_buff_id(rs.getString("buff_id"));
			effect.set_buff_effect_name(rs.getString("buff_effect_name"));
			effect.set_trigger_type(rs.getString("trigger_type"));
			effect.set_effect_type(rs.getString("effect_type"));
			effect.set_effect_description(rs.getString("effect_description"));
			BuffEffectParameter base_parameters[] =
					select_parameters(effect.get_buff_effect_id());
			BuffEffectParameter skill_parameters[] =
					select_skill_parameters(skill_id, buff_id,
							effect.get_buff_effect_id());
			effect.set_parameters(merge_parameters(
					base_parameters, skill_parameters));
			effects.add(effect);
		}
		return effects.toArray(new BuffEffect[effects.size()]);
	}

	private BuffEffectParameter[] select_parameters(String buff_effect_id)
			throws SQLException {
		ArrayList<BuffEffectParameter> parameters =
				new ArrayList<BuffEffectParameter>();
		PreparedStatement ps = conn.prepareStatement(
				"select * from buff_effect_parameter "
				+ "where buff_effect_id=? order by id");
		ps.setString(1, buff_effect_id);
		ResultSet rs = ps.executeQuery();
		while (rs.next()) {
			BuffEffectParameter parameter = new BuffEffectParameter();
			parameter.set_id(rs.getInt("id"));
			parameter.set_buff_effect_id(rs.getString("buff_effect_id"));
			parameter.set_parameter_name(rs.getString("parameter_name"));
			parameter.set_parameter_type(rs.getString("parameter_type"));
			parameter.set_parameter_value(rs.getString("parameter_value"));
			parameters.add(parameter);
		}
		return parameters.toArray(
				new BuffEffectParameter[parameters.size()]);
	}

	private BuffEffectParameter[] select_skill_parameters(
			String skill_id, String buff_id, String buff_effect_id) {
		ArrayList<BuffEffectParameter> parameters =
				new ArrayList<BuffEffectParameter>();
		try {
			PreparedStatement ps = conn.prepareStatement(
					"select * from skill_buff_parameter "
					+ "where skill_id=? and buff_id=? "
					+ "and buff_effect_id=? order by id");
			ps.setString(1, skill_id);
			ps.setString(2, buff_id);
			ps.setString(3, buff_effect_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				BuffEffectParameter parameter = new BuffEffectParameter();
				parameter.set_id(rs.getInt("id"));
				parameter.set_buff_effect_id(
						rs.getString("buff_effect_id"));
				parameter.set_parameter_name(rs.getString("parameter_name"));
				parameter.set_parameter_type(rs.getString("parameter_type"));
				parameter.set_parameter_value(rs.getString("parameter_value"));
				parameters.add(parameter);
			}
		} catch (SQLException e) {
			// 技能沒有個別覆寫資料時，仍使用 Buff 本身的基礎參數。
		}
		return parameters.toArray(
				new BuffEffectParameter[parameters.size()]);
	}

	private BuffEffectParameter[] merge_parameters(
			BuffEffectParameter base_parameters[],
			BuffEffectParameter skill_parameters[]) {
		ArrayList<BuffEffectParameter> merged =
				new ArrayList<BuffEffectParameter>();
		for (int i = 0; i < base_parameters.length; i++) {
			merged.add(base_parameters[i]);
		}
		for (int i = 0; i < skill_parameters.length; i++) {
			boolean replaced = false;
			for (int j = 0; j < merged.size(); j++) {
				if (skill_parameters[i].get_parameter_name().equals(
						merged.get(j).get_parameter_name())) {
					merged.set(j, skill_parameters[i]);
					replaced = true;
					break;
				}
			}
			if (!replaced) {
				merged.add(skill_parameters[i]);
			}
		}
		return merged.toArray(new BuffEffectParameter[merged.size()]);
	}
}
