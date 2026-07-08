package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import dao.CharacterEquipmentDao;
import model.equipment.CharacterEquipment;
import model.equipment.Equipment;
import util.DbConnection;

public class CharacterEquipmentDaoImpl implements CharacterEquipmentDao {

	@Override
	public CharacterEquipment[] select_inventory(String character_id) {
		return select_many(character_id, false);
	}

	@Override
	public CharacterEquipment[] select_equipped(String character_id) {
		return select_many(character_id, true);
	}

	private CharacterEquipment[] select_many(String character_id, boolean equipped_only) {
		ArrayList<CharacterEquipment> list = new ArrayList<CharacterEquipment>();
		Connection conn = DbConnection.get_db();
		if (conn == null) return new CharacterEquipment[0];
		String sql = "select ce.id as character_equipment_id,ce.character_id,"
				+ "ce.equipment_id,ce.equipped_slot,e.* "
				+ "from character_equipment ce join equipment e "
				+ "on ce.equipment_id=e.equipment_id where ce.character_id=? "
				+ (equipped_only ? "and ce.equipped_slot is not null "
						: "and ce.equipped_slot is null ")
				+ "order by ce.id";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, character_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) list.add(read_character_equipment(rs));
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return list.toArray(new CharacterEquipment[list.size()]);
	}

	@Override
	public boolean equip(int character_equipment_id, String character_id, String slot) {
		Connection conn = DbConnection.get_db();
		if (conn == null) return false;
		try {
			conn.setAutoCommit(false);
			PreparedStatement clear = conn.prepareStatement(
					"update character_equipment set equipped_slot=null "
					+ "where character_id=? and equipped_slot=?");
			clear.setString(1, character_id);
			clear.setString(2, slot);
			clear.executeUpdate();
			PreparedStatement equip = conn.prepareStatement(
					"update character_equipment set equipped_slot=? "
					+ "where id=? and character_id=?");
			equip.setString(1, slot);
			equip.setInt(2, character_equipment_id);
			equip.setString(3, character_id);
			boolean success = equip.executeUpdate() > 0;
			if (success) conn.commit();
			else conn.rollback();
			conn.setAutoCommit(true);
			return success;
		} catch (SQLException e) {
			try {
				conn.rollback();
				conn.setAutoCommit(true);
			} catch (SQLException ignored) {
			}
			e.printStackTrace();
			return false;
		}
	}

	@Override
	public boolean unequip(int character_equipment_id, String character_id) {
		Connection conn = DbConnection.get_db();
		if (conn == null) return false;
		try {
			PreparedStatement ps = conn.prepareStatement(
					"update character_equipment set equipped_slot=null "
					+ "where id=? and character_id=?");
			ps.setInt(1, character_equipment_id);
			ps.setString(2, character_id);
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	@Override
	public boolean insert_equipment(String character_id, String equipment_id) {
		Connection conn = DbConnection.get_db();
		if (conn == null) return false;
		try {
			PreparedStatement ps = conn.prepareStatement(
					"insert into character_equipment(character_id,equipment_id) values(?,?)");
			ps.setString(1, character_id);
			ps.setString(2, equipment_id);
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	private CharacterEquipment read_character_equipment(ResultSet rs) throws SQLException {
		CharacterEquipment character_equipment = new CharacterEquipment();
		character_equipment.set_id(rs.getInt("character_equipment_id"));
		character_equipment.set_character_id(rs.getString("character_id"));
		character_equipment.set_equipment_id(rs.getString("equipment_id"));
		character_equipment.set_equipped_slot(rs.getString("equipped_slot"));
		Equipment equipment = new Equipment();
		equipment.set_id(rs.getInt("id"));
		equipment.set_equipment_id(rs.getString("equipment_id"));
		equipment.set_equipment_name(rs.getString("equipment_name"));
		equipment.set_equipment_type(rs.getString("equipment_type"));
		equipment.set_usage_type(rs.getString("usage_type"));
		equipment.set_required_level(rs.getInt("required_level"));
		equipment.set_description(rs.getString("description"));
		equipment.set_sell_price(rs.getInt("sell_price"));
		character_equipment.set_equipment(equipment);
		return character_equipment;
	}
}
