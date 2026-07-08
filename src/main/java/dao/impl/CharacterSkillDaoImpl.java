package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import dao.CharacterSkillDao;
import util.DbConnection;

public class CharacterSkillDaoImpl implements CharacterSkillDao {

	private Connection conn;

	@Override
	public boolean insert_learned_skill(String character_id, String skill_id) {
		conn = DbConnection.get_db();
		if (conn == null) {
			return false;
		}

		String select_sql = "select id from character_skill where character_id=? and skill_id=?";
		String insert_sql = "insert into character_skill(character_id, skill_id, equipped, slot_number) "
				+ "values(?, ?, false, 0)";
		try {
			PreparedStatement select_ps = conn.prepareStatement(select_sql);
			select_ps.setString(1, character_id);
			select_ps.setString(2, skill_id);
			ResultSet rs = select_ps.executeQuery();
			if (rs.next()) {
				return false;
			}

			PreparedStatement insert_ps = conn.prepareStatement(insert_sql);
			insert_ps.setString(1, character_id);
			insert_ps.setString(2, skill_id);
			return insert_ps.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	@Override
	public boolean update_equipped_skills(String character_id, String skill_ids[]) {
		conn = DbConnection.get_db();
		if (conn == null) {
			return false;
		}

		String clear_sql = "update character_skill set equipped=false, slot_number=0 where character_id=?";
		String equip_sql = "update character_skill set equipped=true, slot_number=? "
				+ "where character_id=? and skill_id=?";
		try {
			PreparedStatement clear_ps = conn.prepareStatement(clear_sql);
			clear_ps.setString(1, character_id);
			clear_ps.executeUpdate();

			for (int i = 0; i < skill_ids.length; i++) {
				PreparedStatement equip_ps = conn.prepareStatement(equip_sql);
				equip_ps.setInt(1, i + 1);
				equip_ps.setString(2, character_id);
				equip_ps.setString(3, skill_ids[i]);
				equip_ps.executeUpdate();
			}
			return true;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	@Override
	public int learn_skill_from_scroll(String character_id, String item_id, String skill_id) {
		conn = DbConnection.get_db();
		if (conn == null) {
			return -1;
		}
		try {
			conn.setAutoCommit(false);
			PreparedStatement learned_ps = conn.prepareStatement(
					"select id from character_skill where character_id=? and skill_id=?");
			learned_ps.setString(1, character_id);
			learned_ps.setString(2, skill_id);
			ResultSet learned_rs = learned_ps.executeQuery();
			if (learned_rs.next()) {
				conn.rollback();
				conn.setAutoCommit(true);
				return 0;
			}

			PreparedStatement item_ps = conn.prepareStatement(
					"select id,quantity from character_item "
					+ "where character_id=? and item_id=? for update");
			item_ps.setString(1, character_id);
			item_ps.setString(2, item_id);
			ResultSet item_rs = item_ps.executeQuery();
			if (!item_rs.next() || item_rs.getInt("quantity") <= 0) {
				conn.rollback();
				conn.setAutoCommit(true);
				return -1;
			}

			PreparedStatement skill_ps = conn.prepareStatement(
					"insert into character_skill(character_id,skill_id,equipped,slot_number) "
					+ "values(?,?,false,0)");
			skill_ps.setString(1, character_id);
			skill_ps.setString(2, skill_id);
			skill_ps.executeUpdate();

			PreparedStatement consume_ps = conn.prepareStatement(
					"update character_item set quantity=quantity-1 where id=? and quantity>0");
			consume_ps.setInt(1, item_rs.getInt("id"));
			if (consume_ps.executeUpdate() == 0) {
				conn.rollback();
				conn.setAutoCommit(true);
				return -1;
			}
			conn.commit();
			conn.setAutoCommit(true);
			return 1;
		} catch (SQLException e) {
			try {
				conn.rollback();
				conn.setAutoCommit(true);
			} catch (SQLException ignored) {
			}
			e.printStackTrace();
			return -1;
		}
	}
}
