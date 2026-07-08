package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import dao.EquipmentDao;
import model.equipment.Equipment;
import model.equipment.EquipmentStat;
import model.trait.Trait;
import util.DbConnection;

public class EquipmentDaoImpl implements EquipmentDao {

	@Override
	public Equipment select_by_equipment_id(String equipment_id) {
		Connection conn = DbConnection.get_db();
		if (conn == null) return null;
		try {
			PreparedStatement ps = conn.prepareStatement(
					"select * from equipment where equipment_id=?");
			ps.setString(1, equipment_id);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) return read_equipment(rs);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	@Override
	public EquipmentStat[] select_stats(String equipment_id) {
		ArrayList<EquipmentStat> list = new ArrayList<EquipmentStat>();
		Connection conn = DbConnection.get_db();
		if (conn == null) return new EquipmentStat[0];
		try {
			PreparedStatement ps = conn.prepareStatement(
					"select * from equipment_stat where equipment_id=? order by id");
			ps.setString(1, equipment_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				EquipmentStat stat = new EquipmentStat();
				stat.set_id(rs.getInt("id"));
				stat.set_equipment_id(rs.getString("equipment_id"));
				stat.set_stat_type(rs.getString("stat_type"));
				stat.set_modifier_type(rs.getString("modifier_type"));
				stat.set_modifier_value(rs.getDouble("modifier_value"));
				list.add(stat);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return list.toArray(new EquipmentStat[list.size()]);
	}

	@Override
	public Trait[] select_traits(String equipment_id) {
		ArrayList<Trait> list = new ArrayList<Trait>();
		Connection conn = DbConnection.get_db();
		if (conn == null) return new Trait[0];
		try {
			PreparedStatement ps = conn.prepareStatement(
					"select t.* from equipment_trait et join trait t "
					+ "on et.trait_id=t.trait_id where et.equipment_id=? order by et.id");
			ps.setString(1, equipment_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				Trait trait = new Trait();
				trait.set_id(rs.getInt("id"));
				trait.set_trait_id(rs.getString("trait_id"));
				trait.set_trait_name(rs.getString("trait_name"));
				trait.set_trigger_type(rs.getString("trigger_type"));
				trait.set_effect_type(rs.getString("effect_type"));
				trait.set_description(rs.getString("description"));
				list.add(trait);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return list.toArray(new Trait[list.size()]);
	}

	@Override
	public boolean profession_can_equip(String equipment_id, String profession_id) {
		Equipment equipment = select_by_equipment_id(equipment_id);
		if (equipment == null) return false;
		if ("UNIVERSAL".equals(equipment.get_usage_type())) return true;
		Connection conn = DbConnection.get_db();
		if (conn == null) return false;
		try {
			PreparedStatement ps = conn.prepareStatement(
					"select id from equipment_profession "
					+ "where equipment_id=? and profession_id=?");
			ps.setString(1, equipment_id);
			ps.setString(2, profession_id);
			return ps.executeQuery().next();
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	@Override
	public String[] select_profession_ids(String equipment_id) {
		ArrayList<String> list = new ArrayList<String>();
		Connection conn = DbConnection.get_db();
		if (conn == null) return new String[0];
		try {
			PreparedStatement ps = conn.prepareStatement(
					"select profession_id from equipment_profession "
					+ "where equipment_id=? order by id");
			ps.setString(1, equipment_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) list.add(rs.getString("profession_id"));
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return list.toArray(new String[list.size()]);
	}

	private Equipment read_equipment(ResultSet rs) throws SQLException {
		Equipment equipment = new Equipment();
		equipment.set_id(rs.getInt("id"));
		equipment.set_equipment_id(rs.getString("equipment_id"));
		equipment.set_equipment_name(rs.getString("equipment_name"));
		equipment.set_equipment_type(rs.getString("equipment_type"));
		equipment.set_usage_type(rs.getString("usage_type"));
		equipment.set_required_level(rs.getInt("required_level"));
		equipment.set_description(rs.getString("description"));
		equipment.set_sell_price(rs.getInt("sell_price"));
		return equipment;
	}
}
