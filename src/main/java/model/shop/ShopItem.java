package model.shop;

import model.item.Item;

public class ShopItem {

	private int id;
	private String shop_id;
	private String item_id;
	private int buy_price;
	private Item item;
	private ShopMaterialRequirement material_requirements[] =
			new ShopMaterialRequirement[0];

	public int get_id() { return id; }
	public void set_id(int id) { this.id = id; }
	public String get_shop_id() { return shop_id; }
	public void set_shop_id(String shop_id) { this.shop_id = shop_id; }
	public String get_item_id() { return item_id; }
	public void set_item_id(String item_id) { this.item_id = item_id; }
	public int get_buy_price() { return buy_price; }
	public void set_buy_price(int buy_price) { this.buy_price = buy_price; }
	public Item get_item() { return item; }
	public void set_item(Item item) { this.item = item; }
	public ShopMaterialRequirement[] get_material_requirements() {
		return material_requirements;
	}
	public void set_material_requirements(
			ShopMaterialRequirement material_requirements[]) {
		this.material_requirements = material_requirements;
	}
}
