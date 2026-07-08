package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import dao.ShopDao;
import model.equipment.CharacterEquipment;
import model.equipment.Equipment;
import model.item.CharacterItem;
import model.item.Item;
import model.shop.Shop;
import model.shop.ShopBuyback;
import model.shop.ShopEquipment;
import model.shop.ShopItem;
import model.shop.ShopMaterialRequirement;
import util.DbConnection;

public class ShopDaoImpl implements ShopDao {

	@Override
	public Shop select_by_shop_id(String shop_id) {
		Connection conn = DbConnection.get_db();
		if (conn == null) return null;
		try {
			PreparedStatement ps = conn.prepareStatement(
					"select * from shop where shop_id=?");
			ps.setString(1, shop_id);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				Shop shop = new Shop();
				shop.set_id(rs.getInt("id"));
				shop.set_shop_id(rs.getString("shop_id"));
				shop.set_shop_name(rs.getString("shop_name"));
				return shop;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	@Override
	public ShopItem[] select_items(String shop_id, String character_id) {
		ArrayList<ShopItem> list = new ArrayList<ShopItem>();
		Connection conn = DbConnection.get_db();
		if (conn == null) return new ShopItem[0];
		try {
			PreparedStatement ps = conn.prepareStatement(
					"select si.id as shop_item_id,si.shop_id,si.item_id,"
					+ "si.buy_price,i.* from shop_item si join item i "
					+ "on si.item_id=i.item_id where si.shop_id=? order by si.id");
			ps.setString(1, shop_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				ShopItem shop_item = new ShopItem();
				shop_item.set_id(rs.getInt("shop_item_id"));
				shop_item.set_shop_id(rs.getString("shop_id"));
				shop_item.set_item_id(rs.getString("item_id"));
				shop_item.set_buy_price(rs.getInt("buy_price"));
				shop_item.set_item(read_item(rs));
				shop_item.set_material_requirements(select_requirements(
						conn, shop_id, "ITEM", shop_item.get_item_id(), character_id));
				list.add(shop_item);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return list.toArray(new ShopItem[list.size()]);
	}

	@Override
	public ShopEquipment[] select_equipments(String shop_id,
			String character_id) {
		ArrayList<ShopEquipment> list = new ArrayList<ShopEquipment>();
		Connection conn = DbConnection.get_db();
		if (conn == null) return new ShopEquipment[0];
		try {
			PreparedStatement ps = conn.prepareStatement(
					"select se.id as shop_equipment_id,se.shop_id,"
					+ "se.equipment_id,se.buy_price,se.purchase_limit,"
					+ "coalesce(csp.quantity,0) purchased_quantity,e.* "
					+ "from shop_equipment se join equipment e "
					+ "on se.equipment_id=e.equipment_id "
					+ "left join character_shop_purchase csp "
					+ "on csp.shop_equipment_id=se.id "
					+ "and csp.character_id=? "
					+ "where se.shop_id=? order by e.required_level,se.id");
			ps.setString(1, character_id);
			ps.setString(2, shop_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				ShopEquipment shop_equipment = new ShopEquipment();
				shop_equipment.set_id(rs.getInt("shop_equipment_id"));
				shop_equipment.set_shop_id(rs.getString("shop_id"));
				shop_equipment.set_equipment_id(rs.getString("equipment_id"));
				shop_equipment.set_buy_price(rs.getInt("buy_price"));
				shop_equipment.set_purchase_limit(rs.getInt("purchase_limit"));
				shop_equipment.set_purchased_quantity(
						rs.getInt("purchased_quantity"));
				shop_equipment.set_equipment(read_equipment(rs));
				shop_equipment.set_material_requirements(select_requirements(
						conn, shop_id, "EQUIPMENT",
						shop_equipment.get_equipment_id(), character_id));
				list.add(shop_equipment);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return list.toArray(new ShopEquipment[list.size()]);
	}

	private ShopMaterialRequirement[] select_requirements(Connection conn,
			String shop_id, String product_type, String product_id,
			String character_id) throws SQLException {
		ArrayList<ShopMaterialRequirement> list =
				new ArrayList<ShopMaterialRequirement>();
		PreparedStatement ps = conn.prepareStatement(
				"select r.*,i.item_name,coalesce(ci.quantity,0) owned_quantity "
				+ "from shop_material_requirement r join item i "
				+ "on r.material_item_id=i.item_id left join character_item ci "
				+ "on ci.item_id=r.material_item_id and ci.character_id=? "
				+ "where r.shop_id=? and r.product_type=? and r.product_id=? "
				+ "order by r.id");
		ps.setString(1, character_id);
		ps.setString(2, shop_id);
		ps.setString(3, product_type);
		ps.setString(4, product_id);
		ResultSet rs = ps.executeQuery();
		while (rs.next()) {
			ShopMaterialRequirement requirement =
					new ShopMaterialRequirement();
			requirement.set_id(rs.getInt("id"));
			requirement.set_shop_id(rs.getString("shop_id"));
			requirement.set_product_type(rs.getString("product_type"));
			requirement.set_product_id(rs.getString("product_id"));
			requirement.set_material_item_id(rs.getString("material_item_id"));
			requirement.set_material_name(rs.getString("item_name"));
			requirement.set_required_quantity(rs.getInt("required_quantity"));
			requirement.set_owned_quantity(rs.getInt("owned_quantity"));
			list.add(requirement);
		}
		return list.toArray(new ShopMaterialRequirement[list.size()]);
	}

	@Override
	public CharacterItem[] select_sellable_items(String character_id) {
		ArrayList<CharacterItem> list = new ArrayList<CharacterItem>();
		Connection conn = DbConnection.get_db();
		if (conn == null) return new CharacterItem[0];
		try {
			PreparedStatement ps = conn.prepareStatement(
					"select ci.id as character_item_id,ci.character_id,"
					+ "ci.item_id,ci.quantity,i.* from character_item ci "
					+ "join item i on ci.item_id=i.item_id "
					+ "where ci.character_id=? and ci.quantity>0 "
					+ "and i.sell_price>0 and i.item_type<>'QUEST' order by ci.id");
			ps.setString(1, character_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				CharacterItem character_item = new CharacterItem();
				character_item.set_id(rs.getInt("character_item_id"));
				character_item.set_character_id(rs.getString("character_id"));
				character_item.set_item_id(rs.getString("item_id"));
				character_item.set_quantity(rs.getInt("quantity"));
				character_item.set_item(read_item(rs));
				list.add(character_item);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return list.toArray(new CharacterItem[list.size()]);
	}

	@Override
	public CharacterEquipment[] select_sellable_equipments(String character_id) {
		ArrayList<CharacterEquipment> list =
				new ArrayList<CharacterEquipment>();
		Connection conn = DbConnection.get_db();
		if (conn == null) return new CharacterEquipment[0];
		try {
			PreparedStatement ps = conn.prepareStatement(
					"select ce.id as character_equipment_id,ce.character_id,"
					+ "ce.equipment_id,ce.equipped_slot,e.* "
					+ "from character_equipment ce join equipment e "
					+ "on ce.equipment_id=e.equipment_id "
					+ "where ce.character_id=? and ce.equipped_slot is null "
					+ "and e.sell_price>0 order by ce.id");
			ps.setString(1, character_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				CharacterEquipment character_equipment =
						new CharacterEquipment();
				character_equipment.set_id(rs.getInt("character_equipment_id"));
				character_equipment.set_character_id(rs.getString("character_id"));
				character_equipment.set_equipment_id(rs.getString("equipment_id"));
				character_equipment.set_equipped_slot(rs.getString("equipped_slot"));
				character_equipment.set_equipment(read_equipment(rs));
				list.add(character_equipment);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return list.toArray(new CharacterEquipment[list.size()]);
	}

	@Override
	public ShopBuyback[] select_buybacks(String character_id) {
		ArrayList<ShopBuyback> list = new ArrayList<ShopBuyback>();
		Connection conn = DbConnection.get_db();
		if (conn == null) return new ShopBuyback[0];
		try {
			PreparedStatement ps = conn.prepareStatement(
					"select * from shop_buyback where character_id=? order by id desc");
			ps.setString(1, character_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				ShopBuyback buyback = new ShopBuyback();
				buyback.set_id(rs.getInt("id"));
				buyback.set_character_id(rs.getString("character_id"));
				buyback.set_product_type(rs.getString("product_type"));
				buyback.set_product_id(rs.getString("product_id"));
				buyback.set_quantity(rs.getInt("quantity"));
				buyback.set_sell_price(rs.getInt("sell_price"));
				buyback.set_buyback_price(rs.getInt("sell_price"));
				if ("ITEM".equals(buyback.get_product_type())) {
					buyback.set_item(select_item(conn, buyback.get_product_id()));
				} else {
					buyback.set_equipment(select_equipment(
							conn, buyback.get_product_id()));
				}
				list.add(buyback);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return list.toArray(new ShopBuyback[list.size()]);
	}

	@Override
	public int buy_item(String character_id, int shop_item_id) {
		Connection conn = DbConnection.get_db();
		if (conn == null) return DATABASE_ERROR;
		try {
			conn.setAutoCommit(false);
			PreparedStatement ps = conn.prepareStatement(
					"select shop_id,item_id,buy_price from shop_item where id=?");
			ps.setInt(1, shop_item_id);
			ResultSet rs = ps.executeQuery();
			if (!rs.next()) return fail(conn, NOT_FOUND);
			String shop_id = rs.getString("shop_id");
			String item_id = rs.getString("item_id");
			int buy_price = rs.getInt("buy_price");
			int check = check_payment(conn, character_id, shop_id,
					"ITEM", item_id, buy_price);
			if (check != SUCCESS) return fail(conn, check);
			if (!can_add_item(conn, character_id, item_id, 1)) {
				return fail(conn, INVENTORY_FULL);
			}
			consume_payment(conn, character_id, shop_id,
					"ITEM", item_id, buy_price);
			add_item(conn, character_id, item_id, 1);
			return success(conn);
		} catch (SQLException e) {
			return database_error(conn, e);
		}
	}

	@Override
	public int buy_equipment(String character_id, int shop_equipment_id) {
		Connection conn = DbConnection.get_db();
		if (conn == null) return DATABASE_ERROR;
		try {
			conn.setAutoCommit(false);
			PreparedStatement ps = conn.prepareStatement(
					"select shop_id,equipment_id,buy_price,purchase_limit "
					+ "from shop_equipment where id=?");
			ps.setInt(1, shop_equipment_id);
			ResultSet rs = ps.executeQuery();
			if (!rs.next()) return fail(conn, NOT_FOUND);
			String shop_id = rs.getString("shop_id");
			String equipment_id = rs.getString("equipment_id");
			int buy_price = rs.getInt("buy_price");
			int purchase_limit = rs.getInt("purchase_limit");
			if (purchase_limit > 0) {
				PreparedStatement limit_ps = conn.prepareStatement(
						"select quantity from character_shop_purchase "
						+ "where character_id=? and shop_equipment_id=? "
						+ "for update");
				limit_ps.setString(1, character_id);
				limit_ps.setInt(2, shop_equipment_id);
				ResultSet limit_rs = limit_ps.executeQuery();
				if (limit_rs.next()
						&& limit_rs.getInt("quantity") >= purchase_limit) {
					return fail(conn, PURCHASE_LIMIT_REACHED);
				}
			}
			int check = check_payment(conn, character_id, shop_id,
					"EQUIPMENT", equipment_id, buy_price);
			if (check != SUCCESS) return fail(conn, check);
			consume_payment(conn, character_id, shop_id,
					"EQUIPMENT", equipment_id, buy_price);
			PreparedStatement insert_ps = conn.prepareStatement(
					"insert into character_equipment(character_id,equipment_id) "
					+ "values(?,?)");
			insert_ps.setString(1, character_id);
			insert_ps.setString(2, equipment_id);
			insert_ps.executeUpdate();
			if (purchase_limit > 0) {
				PreparedStatement update_limit_ps = conn.prepareStatement(
						"update character_shop_purchase set quantity=quantity+1 "
						+ "where character_id=? and shop_equipment_id=?");
				update_limit_ps.setString(1, character_id);
				update_limit_ps.setInt(2, shop_equipment_id);
				if (update_limit_ps.executeUpdate() == 0) {
					PreparedStatement insert_limit_ps = conn.prepareStatement(
							"insert into character_shop_purchase("
							+ "character_id,shop_equipment_id,quantity) "
							+ "values(?,?,1)");
					insert_limit_ps.setString(1, character_id);
					insert_limit_ps.setInt(2, shop_equipment_id);
					insert_limit_ps.executeUpdate();
				}
			}
			return success(conn);
		} catch (SQLException e) {
			return database_error(conn, e);
		}
	}

	private int check_payment(Connection conn, String character_id,
			String shop_id, String product_type, String product_id,
			int buy_price) throws SQLException {
		PreparedStatement gold_ps = conn.prepareStatement(
				"select gold from game_character where character_id=? for update");
		gold_ps.setString(1, character_id);
		ResultSet gold_rs = gold_ps.executeQuery();
		if (!gold_rs.next()) return NOT_FOUND;
		if (gold_rs.getLong("gold") < buy_price) return NOT_ENOUGH_GOLD;

		PreparedStatement material_ps = conn.prepareStatement(
				"select r.material_item_id,r.required_quantity,"
				+ "coalesce(ci.quantity,0) owned_quantity "
				+ "from shop_material_requirement r left join character_item ci "
				+ "on ci.item_id=r.material_item_id and ci.character_id=? "
				+ "where r.shop_id=? and r.product_type=? and r.product_id=?");
		material_ps.setString(1, character_id);
		material_ps.setString(2, shop_id);
		material_ps.setString(3, product_type);
		material_ps.setString(4, product_id);
		ResultSet material_rs = material_ps.executeQuery();
		while (material_rs.next()) {
			if (material_rs.getInt("owned_quantity")
					< material_rs.getInt("required_quantity")) {
				return NOT_ENOUGH_MATERIAL;
			}
		}
		return SUCCESS;
	}

	private void consume_payment(Connection conn, String character_id,
			String shop_id, String product_type, String product_id,
			int buy_price) throws SQLException {
		PreparedStatement gold_ps = conn.prepareStatement(
				"update game_character set gold=gold-? where character_id=?");
		gold_ps.setInt(1, buy_price);
		gold_ps.setString(2, character_id);
		gold_ps.executeUpdate();

		PreparedStatement material_ps = conn.prepareStatement(
				"select material_item_id,required_quantity "
				+ "from shop_material_requirement "
				+ "where shop_id=? and product_type=? and product_id=?");
		material_ps.setString(1, shop_id);
		material_ps.setString(2, product_type);
		material_ps.setString(3, product_id);
		ResultSet rs = material_ps.executeQuery();
		while (rs.next()) {
			PreparedStatement update_ps = conn.prepareStatement(
					"update character_item set quantity=quantity-? "
					+ "where character_id=? and item_id=?");
			update_ps.setInt(1, rs.getInt("required_quantity"));
			update_ps.setString(2, character_id);
			update_ps.setString(3, rs.getString("material_item_id"));
			update_ps.executeUpdate();
		}
	}

	@Override
	public int sell_item(String character_id, int character_item_id) {
		Connection conn = DbConnection.get_db();
		if (conn == null) return DATABASE_ERROR;
		try {
			conn.setAutoCommit(false);
			PreparedStatement ps = conn.prepareStatement(
					"select ci.item_id,ci.quantity,i.sell_price,i.item_type "
					+ "from character_item ci join item i "
					+ "on ci.item_id=i.item_id where ci.id=? "
					+ "and ci.character_id=? for update");
			ps.setInt(1, character_item_id);
			ps.setString(2, character_id);
			ResultSet rs = ps.executeQuery();
			if (!rs.next()) return fail(conn, NOT_FOUND);
			int sell_price = rs.getInt("sell_price");
			if (sell_price <= 0 || "QUEST".equals(rs.getString("item_type"))
					|| rs.getInt("quantity") <= 0) {
				return fail(conn, NOT_SELLABLE);
			}
			PreparedStatement update_ps = conn.prepareStatement(
					"update character_item set quantity=quantity-1 where id=?");
			update_ps.setInt(1, character_item_id);
			update_ps.executeUpdate();
			add_gold(conn, character_id, sell_price);
			add_buyback(conn, character_id, "ITEM", rs.getString("item_id"),
					1, sell_price);
			return success(conn);
		} catch (SQLException e) {
			return database_error(conn, e);
		}
	}

	@Override
	public int sell_equipment(String character_id, int character_equipment_id) {
		Connection conn = DbConnection.get_db();
		if (conn == null) return DATABASE_ERROR;
		try {
			conn.setAutoCommit(false);
			PreparedStatement ps = conn.prepareStatement(
					"select ce.equipment_id,e.sell_price "
					+ "from character_equipment ce join equipment e "
					+ "on ce.equipment_id=e.equipment_id where ce.id=? "
					+ "and ce.character_id=? and ce.equipped_slot is null for update");
			ps.setInt(1, character_equipment_id);
			ps.setString(2, character_id);
			ResultSet rs = ps.executeQuery();
			if (!rs.next()) return fail(conn, NOT_FOUND);
			int sell_price = rs.getInt("sell_price");
			if (sell_price <= 0) return fail(conn, NOT_SELLABLE);
			PreparedStatement delete_ps = conn.prepareStatement(
					"delete from character_equipment where id=?");
			delete_ps.setInt(1, character_equipment_id);
			delete_ps.executeUpdate();
			add_gold(conn, character_id, sell_price);
			add_buyback(conn, character_id, "EQUIPMENT",
					rs.getString("equipment_id"), 1, sell_price);
			return success(conn);
		} catch (SQLException e) {
			return database_error(conn, e);
		}
	}

	private void add_gold(Connection conn, String character_id,
			int gold) throws SQLException {
		PreparedStatement ps = conn.prepareStatement(
				"update game_character set gold=gold+? where character_id=?");
		ps.setInt(1, gold);
		ps.setString(2, character_id);
		ps.executeUpdate();
	}

	private void add_buyback(Connection conn, String character_id,
			String product_type, String product_id, int quantity,
			int sell_price) throws SQLException {
		PreparedStatement ps = conn.prepareStatement(
				"insert into shop_buyback(character_id,product_type,product_id,"
				+ "quantity,sell_price,buyback_price) values(?,?,?,?,?,?)");
		ps.setString(1, character_id);
		ps.setString(2, product_type);
		ps.setString(3, product_id);
		ps.setInt(4, quantity);
		ps.setInt(5, sell_price);
		ps.setInt(6, sell_price);
		ps.executeUpdate();
	}

	@Override
	public int buy_back(String character_id, int buyback_id) {
		Connection conn = DbConnection.get_db();
		if (conn == null) return DATABASE_ERROR;
		try {
			conn.setAutoCommit(false);
			PreparedStatement ps = conn.prepareStatement(
					"select * from shop_buyback where id=? "
					+ "and character_id=? for update");
			ps.setInt(1, buyback_id);
			ps.setString(2, character_id);
			ResultSet rs = ps.executeQuery();
			if (!rs.next()) return fail(conn, NOT_FOUND);
			int buyback_price = rs.getInt("sell_price");
			PreparedStatement gold_ps = conn.prepareStatement(
					"select gold from game_character "
					+ "where character_id=? for update");
			gold_ps.setString(1, character_id);
			ResultSet gold_rs = gold_ps.executeQuery();
			if (!gold_rs.next()) return fail(conn, NOT_FOUND);
			if (gold_rs.getLong("gold") < buyback_price) {
				return fail(conn, NOT_ENOUGH_GOLD);
			}
			String product_type = rs.getString("product_type");
			String product_id = rs.getString("product_id");
			int quantity = rs.getInt("quantity");
			if ("ITEM".equals(product_type)) {
				if (!can_add_item(conn, character_id, product_id, quantity)) {
					return fail(conn, INVENTORY_FULL);
				}
				add_item(conn, character_id, product_id, quantity);
			} else {
				PreparedStatement insert_ps = conn.prepareStatement(
						"insert into character_equipment(character_id,equipment_id) "
						+ "values(?,?)");
				insert_ps.setString(1, character_id);
				insert_ps.setString(2, product_id);
				insert_ps.executeUpdate();
			}
			PreparedStatement update_gold_ps = conn.prepareStatement(
					"update game_character set gold=gold-? where character_id=?");
			update_gold_ps.setInt(1, buyback_price);
			update_gold_ps.setString(2, character_id);
			update_gold_ps.executeUpdate();
			PreparedStatement delete_ps = conn.prepareStatement(
					"delete from shop_buyback where id=?");
			delete_ps.setInt(1, buyback_id);
			delete_ps.executeUpdate();
			return success(conn);
		} catch (SQLException e) {
			return database_error(conn, e);
		}
	}

	private boolean can_add_item(Connection conn, String character_id,
			String item_id, int quantity) throws SQLException {
		PreparedStatement ps = conn.prepareStatement(
				"select i.max_stack,coalesce(ci.quantity,0) quantity "
				+ "from item i left join character_item ci "
				+ "on ci.item_id=i.item_id and ci.character_id=? "
				+ "where i.item_id=?");
		ps.setString(1, character_id);
		ps.setString(2, item_id);
		ResultSet rs = ps.executeQuery();
		return rs.next() && rs.getInt("quantity") + quantity
				<= rs.getInt("max_stack");
	}

	private void add_item(Connection conn, String character_id,
			String item_id, int quantity) throws SQLException {
		PreparedStatement update_ps = conn.prepareStatement(
				"update character_item set quantity=quantity+? "
				+ "where character_id=? and item_id=?");
		update_ps.setInt(1, quantity);
		update_ps.setString(2, character_id);
		update_ps.setString(3, item_id);
		if (update_ps.executeUpdate() == 0) {
			PreparedStatement insert_ps = conn.prepareStatement(
					"insert into character_item(character_id,item_id,quantity) "
					+ "values(?,?,?)");
			insert_ps.setString(1, character_id);
			insert_ps.setString(2, item_id);
			insert_ps.setInt(3, quantity);
			insert_ps.executeUpdate();
		}
	}

	private Item select_item(Connection conn, String item_id)
			throws SQLException {
		PreparedStatement ps = conn.prepareStatement(
				"select * from item where item_id=?");
		ps.setString(1, item_id);
		ResultSet rs = ps.executeQuery();
		return rs.next() ? read_item(rs) : null;
	}

	private Equipment select_equipment(Connection conn, String equipment_id)
			throws SQLException {
		PreparedStatement ps = conn.prepareStatement(
				"select * from equipment where equipment_id=?");
		ps.setString(1, equipment_id);
		ResultSet rs = ps.executeQuery();
		return rs.next() ? read_equipment(rs) : null;
	}

	private Item read_item(ResultSet rs) throws SQLException {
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

	private int success(Connection conn) throws SQLException {
		conn.commit();
		conn.setAutoCommit(true);
		return SUCCESS;
	}

	private int fail(Connection conn, int result) throws SQLException {
		conn.rollback();
		conn.setAutoCommit(true);
		return result;
	}

	private int database_error(Connection conn, SQLException e) {
		try {
			conn.rollback();
			conn.setAutoCommit(true);
		} catch (SQLException ignored) {
		}
		e.printStackTrace();
		return DATABASE_ERROR;
	}
}
