package model.shop;

import model.equipment.Equipment;
import model.item.Item;

public class ShopBuyback {

	private int id;
	private String character_id;
	private String product_type;
	private String product_id;
	private int quantity;
	private int sell_price;
	private int buyback_price;
	private Item item;
	private Equipment equipment;

	public int get_id() { return id; }
	public void set_id(int id) { this.id = id; }
	public String get_character_id() { return character_id; }
	public void set_character_id(String character_id) { this.character_id = character_id; }
	public String get_product_type() { return product_type; }
	public void set_product_type(String product_type) { this.product_type = product_type; }
	public String get_product_id() { return product_id; }
	public void set_product_id(String product_id) { this.product_id = product_id; }
	public int get_quantity() { return quantity; }
	public void set_quantity(int quantity) { this.quantity = quantity; }
	public int get_sell_price() { return sell_price; }
	public void set_sell_price(int sell_price) { this.sell_price = sell_price; }
	public int get_buyback_price() { return buyback_price; }
	public void set_buyback_price(int buyback_price) { this.buyback_price = buyback_price; }
	public Item get_item() { return item; }
	public void set_item(Item item) { this.item = item; }
	public Equipment get_equipment() { return equipment; }
	public void set_equipment(Equipment equipment) { this.equipment = equipment; }
}
