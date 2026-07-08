package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import dao.MonsterEquipmentDropDao;
import model.equipment.MonsterEquipmentDrop;
import util.DbConnection;

public class MonsterEquipmentDropDaoImpl implements MonsterEquipmentDropDao {

	@Override
	public MonsterEquipmentDrop[] select_by_monster_id(String monster_id) {
		ArrayList<MonsterEquipmentDrop> list = new ArrayList<MonsterEquipmentDrop>();
		Connection conn = DbConnection.get_db();
		if (conn == null) return new MonsterEquipmentDrop[0];
		try {
			PreparedStatement ps = conn.prepareStatement(
					"select * from monster_equipment_drop where monster_id=? order by id");
			ps.setString(1, monster_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				MonsterEquipmentDrop drop = new MonsterEquipmentDrop();
				drop.set_id(rs.getInt("id"));
				drop.set_monster_id(rs.getString("monster_id"));
				drop.set_equipment_id(rs.getString("equipment_id"));
				drop.set_drop_rate(rs.getDouble("drop_rate"));
				list.add(drop);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return list.toArray(new MonsterEquipmentDrop[list.size()]);
	}
}
