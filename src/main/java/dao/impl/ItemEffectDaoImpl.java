package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import dao.ItemEffectDao;
import model.item.ItemEffect;
import model.item.ItemEffectParameter;
import util.DbConnection;

public class ItemEffectDaoImpl implements ItemEffectDao {

	private Connection conn;

	@Override
	public ItemEffect[] select_by_item_id(String item_id) {
		conn = DbConnection.get_db();
		ArrayList<ItemEffect> effects = new ArrayList<ItemEffect>();
		if (conn == null) {
			return new ItemEffect[0];
		}

		String sql = "select * from item_effect where item_id=? order by effect_order, id";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, item_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				ItemEffect effect = new ItemEffect();
				effect.set_id(rs.getInt("id"));
				effect.set_item_effect_id(rs.getString("item_effect_id"));
				effect.set_item_id(rs.getString("item_id"));
				effect.set_effect_type(rs.getString("effect_type"));
				effect.set_effect_order(rs.getInt("effect_order"));
				effects.add(effect);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return effects.toArray(new ItemEffect[effects.size()]);
	}

	@Override
	public ItemEffectParameter[] select_parameters(String item_effect_id) {
		conn = DbConnection.get_db();
		ArrayList<ItemEffectParameter> parameters = new ArrayList<ItemEffectParameter>();
		if (conn == null) {
			return new ItemEffectParameter[0];
		}

		String sql = "select * from item_effect_parameter where item_effect_id=? order by id";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, item_effect_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				ItemEffectParameter parameter = new ItemEffectParameter();
				parameter.set_id(rs.getInt("id"));
				parameter.set_item_effect_id(rs.getString("item_effect_id"));
				parameter.set_parameter_name(rs.getString("parameter_name"));
				parameter.set_parameter_type(rs.getString("parameter_type"));
				parameter.set_parameter_value(rs.getString("parameter_value"));
				parameters.add(parameter);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return parameters.toArray(new ItemEffectParameter[parameters.size()]);
	}
}
