package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import dao.ItemDao;
import model.item.CharacterItem;
import model.item.Item;
import util.DbConnection;

public class ItemDaoImpl implements ItemDao {

	private Connection conn;

	@Override
	public CharacterItem[] select_inventory(String character_id, String item_type) {
		conn = DbConnection.get_db();
		ArrayList<CharacterItem> inventory = new ArrayList<CharacterItem>();
		if (conn == null) {
			return new CharacterItem[0];
		}

		String sql = "select ci.id as character_item_id, ci.character_id, ci.item_id, ci.quantity, "
				+ "i.id as item_table_id, i.item_name, i.item_type, i.description, i.max_stack, i.sell_price "
				+ "from character_item ci join item i on ci.item_id=i.item_id "
				+ "where ci.character_id=? and i.item_type=? and ci.quantity>0 order by ci.id";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, character_id);
			ps.setString(2, item_type);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				Item item = new Item();
				item.set_id(rs.getInt("item_table_id"));
				item.set_item_id(rs.getString("item_id"));
				item.set_item_name(rs.getString("item_name"));
				item.set_item_type(rs.getString("item_type"));
				item.set_description(rs.getString("description"));
				item.set_max_stack(rs.getInt("max_stack"));
				item.set_sell_price(rs.getInt("sell_price"));

				CharacterItem character_item = new CharacterItem();
				character_item.set_id(rs.getInt("character_item_id"));
				character_item.set_character_id(rs.getString("character_id"));
				character_item.set_item_id(rs.getString("item_id"));
				character_item.set_quantity(rs.getInt("quantity"));
				character_item.set_item(item);
				inventory.add(character_item);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return inventory.toArray(new CharacterItem[inventory.size()]);
	}

	@Override
	public Item select_by_item_id(String item_id) {
		conn = DbConnection.get_db();
		if (conn == null) {
			return null;
		}
		String sql = "select * from item where item_id=?";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, item_id);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				Item item = new Item();
				item.set_id(rs.getInt("id"));
				item.set_item_id(rs.getString("item_id"));
				item.set_item_name(rs.getString("item_name"));
				item.set_item_type(rs.getString("item_type"));
				item.set_description(rs.getString("description"));
				item.set_max_stack(rs.getInt("max_stack"));
				item.set_sell_price(rs.getInt("sell_price"));
				return item;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	@Override
	public Item[] select_all() {
		conn = DbConnection.get_db();
		ArrayList<Item> items = new ArrayList<Item>();
		if (conn == null) {
			return new Item[0];
		}
		try {
			PreparedStatement ps = conn.prepareStatement(
					"select * from item order by id");
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				Item item = new Item();
				item.set_id(rs.getInt("id"));
				item.set_item_id(rs.getString("item_id"));
				item.set_item_name(rs.getString("item_name"));
				item.set_item_type(rs.getString("item_type"));
				item.set_description(rs.getString("description"));
				item.set_max_stack(rs.getInt("max_stack"));
				item.set_sell_price(rs.getInt("sell_price"));
				items.add(item);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return items.toArray(new Item[items.size()]);
	}
}
