package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;

import dao.DatabaseTableDao;
import model.system.DatabaseTableData;
import util.DbConnection;

public class DatabaseTableDaoImpl implements DatabaseTableDao {

	private Connection conn;
	private String table_names[] = {
			"member_rank", "member", "profession", "game_character", "skill",
			"effect", "skill_effect", "skill_effect_parameter",
			"buff", "buff_effect", "buff_effect_parameter", "skill_buff",
			"skill_buff_parameter",
			"profession_skill", "character_skill",
			"item", "item_effect", "item_effect_parameter", "character_item",
			"equipment", "equipment_stat", "equipment_profession", "equipment_trait",
			"character_equipment", "monster_equipment_drop", "trait",
			"profession_trait", "trait_parameter", "level_exp_setting", "monster_rank",
			"monster_race", "race_trait", "monster_trait", "monster",
			"monster_skill", "monster_drop", "region", "adventure_stage",
			"character_stage_progress", "region_monster", "stage_monster", "shop", "shop_item",
			"shop_equipment", "shop_material_requirement", "shop_buyback",
			"character_shop_purchase"
	};

	@Override
	public String[] get_table_names() {
		return table_names;
	}

	@Override
	public DatabaseTableData select_table_data(String table_name) {
		conn = DbConnection.get_db();
		if (conn == null || !is_allowed_table(table_name)) {
			return new DatabaseTableData(new String[0], new String[0][0]);
		}

		ArrayList<String[]> row_list = new ArrayList<String[]>();
		String column_names[] = new String[0];
		String sql = "select * from " + table_name;
		try {
			Statement statement = conn.createStatement();
			ResultSet rs = statement.executeQuery(sql);
			ResultSetMetaData meta_data = rs.getMetaData();
			int column_count = meta_data.getColumnCount();
			column_names = new String[column_count];
			for (int i = 0; i < column_count; i++) {
				column_names[i] = meta_data.getColumnName(i + 1);
			}

			while (rs.next()) {
				String row[] = new String[column_count];
				for (int i = 0; i < column_count; i++) {
					row[i] = rs.getString(i + 1);
				}
				row_list.add(row);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		String rows[][] = row_list.toArray(new String[row_list.size()][]);
		return new DatabaseTableData(column_names, rows);
	}

	@Override
	public boolean insert_row(String table_name, String column_names[], String values[]) {
		conn = DbConnection.get_db();
		if (conn == null || !is_allowed_table(table_name) || column_names.length <= 1) {
			return false;
		}

		String sql = "insert into " + table_name + "(";
		for (int i = 1; i < column_names.length; i++) {
			sql += column_names[i];
			if (i < column_names.length - 1) {
				sql += ",";
			}
		}
		sql += ") values(";
		for (int i = 1; i < column_names.length; i++) {
			sql += "?";
			if (i < column_names.length - 1) {
				sql += ",";
			}
		}
		sql += ")";

		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			for (int i = 1; i < values.length; i++) {
				set_value(ps, i, values[i]);
			}
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	@Override
	public boolean update_row(String table_name, String column_names[], String values[], int id) {
		conn = DbConnection.get_db();
		if (conn == null || !is_allowed_table(table_name) || column_names.length <= 1) {
			return false;
		}

		String sql = "update " + table_name + " set ";
		for (int i = 1; i < column_names.length; i++) {
			sql += column_names[i] + "=?";
			if (i < column_names.length - 1) {
				sql += ",";
			}
		}
		sql += " where id=?";

		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			for (int i = 1; i < values.length; i++) {
				set_value(ps, i, values[i]);
			}
			ps.setInt(values.length, id);
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	@Override
	public boolean delete_row(String table_name, int id) {
		conn = DbConnection.get_db();
		if (conn == null || !is_allowed_table(table_name)) {
			return false;
		}

		String sql = "delete from " + table_name + " where id=?";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setInt(1, id);
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}

	private void set_value(PreparedStatement ps, int index, String value) throws SQLException {
		if (value == null || value.trim().equals("")) {
			ps.setNull(index, Types.NULL);
		} else {
			ps.setString(index, value);
		}
	}

	private boolean is_allowed_table(String table_name) {
		for (int i = 0; i < table_names.length; i++) {
			if (table_names[i].equals(table_name)) {
				return true;
			}
		}
		return false;
	}
}
