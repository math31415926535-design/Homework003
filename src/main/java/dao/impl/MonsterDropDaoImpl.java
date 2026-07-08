package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import dao.MonsterDropDao;
import model.monster.MonsterDrop;
import util.DbConnection;

public class MonsterDropDaoImpl implements MonsterDropDao {

	private Connection conn;

	@Override
	public MonsterDrop[] select_by_monster_id(String monster_id) {
		conn = DbConnection.get_db();
		ArrayList<MonsterDrop> drops = new ArrayList<MonsterDrop>();
		if (conn == null) {
			return new MonsterDrop[0];
		}

		String sql = "select * from monster_drop where monster_id=? order by id";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, monster_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				MonsterDrop drop = new MonsterDrop();
				drop.set_id(rs.getInt("id"));
				drop.set_monster_id(rs.getString("monster_id"));
				drop.set_item_id(rs.getString("item_id"));
				drop.set_drop_rate(rs.getDouble("drop_rate"));
				drop.set_min_quantity(rs.getInt("min_quantity"));
				drop.set_max_quantity(rs.getInt("max_quantity"));
				drops.add(drop);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return drops.toArray(new MonsterDrop[drops.size()]);
	}
}
