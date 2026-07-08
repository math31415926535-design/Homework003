package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import dao.CharacterItemDao;
import util.DbConnection;

public class CharacterItemDaoImpl implements CharacterItemDao {

	private Connection conn;

	@Override
	public boolean consume_item_and_update_status(String character_id, String item_id,
			int current_hp, int current_mp) {
		conn = DbConnection.get_db();
		if (conn == null) {
			return false;
		}

		String sql = "update character_item ci join game_character c "
				+ "on ci.character_id=c.character_id "
				+ "set ci.quantity=ci.quantity-1, c.current_hp=?, c.current_mp=? "
				+ "where ci.character_id=? and ci.item_id=? and ci.quantity>0";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setInt(1, current_hp);
			ps.setInt(2, current_mp);
			ps.setString(3, character_id);
			ps.setString(4, item_id);
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	@Override
	public int add_quantity(String character_id, String item_id, int quantity) {
		conn = DbConnection.get_db();
		if (conn == null || quantity <= 0) {
			return 0;
		}
		String select_sql = "select ci.id,ci.quantity,i.max_stack "
				+ "from character_item ci join item i on ci.item_id=i.item_id "
				+ "where ci.character_id=? and ci.item_id=?";
		try {
			PreparedStatement select_ps = conn.prepareStatement(select_sql);
			select_ps.setString(1, character_id);
			select_ps.setString(2, item_id);
			ResultSet rs = select_ps.executeQuery();
			if (rs.next()) {
				int old_quantity = rs.getInt("quantity");
				int max_stack = rs.getInt("max_stack");
				int actual_add = Math.min(quantity, Math.max(0, max_stack - old_quantity));
				if (actual_add <= 0) return 0;
				String update_sql = "update character_item set quantity=quantity+? where id=?";
				PreparedStatement update_ps = conn.prepareStatement(update_sql);
				update_ps.setInt(1, actual_add);
				update_ps.setInt(2, rs.getInt("id"));
				return update_ps.executeUpdate() > 0 ? actual_add : 0;
			}

			PreparedStatement item_ps = conn.prepareStatement(
					"select max_stack from item where item_id=?");
			item_ps.setString(1, item_id);
			ResultSet item_rs = item_ps.executeQuery();
			if (!item_rs.next()) return 0;
			int actual_add = Math.min(quantity, item_rs.getInt("max_stack"));
			String insert_sql = "insert into character_item(character_id, item_id, quantity) values(?, ?, ?)";
			PreparedStatement insert_ps = conn.prepareStatement(insert_sql);
			insert_ps.setString(1, character_id);
			insert_ps.setString(2, item_id);
			insert_ps.setInt(3, actual_add);
			return insert_ps.executeUpdate() > 0 ? actual_add : 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return 0;
		}
	}
}
