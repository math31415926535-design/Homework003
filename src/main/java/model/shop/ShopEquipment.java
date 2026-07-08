package model.shop;

import model.equipment.Equipment;

public class ShopEquipment {

	private int id;
	private String shop_id;
	private String equipment_id;
	private int buy_price;
	private int purchase_limit;
	private int purchased_quantity;
	private Equipment equipment;
	private ShopMaterialRequirement material_requirements[] =
			new ShopMaterialRequirement[0];

	public int get_id() { return id; }
	public void set_id(int id) { this.id = id; }
	public String get_shop_id() { return shop_id; }
	public void set_shop_id(String shop_id) { this.shop_id = shop_id; }
	public String get_equipment_id() { return equipment_id; }
	public void set_equipment_id(String equipment_id) { this.equipment_id = equipment_id; }
	public int get_buy_price() { return buy_price; }
	public void set_buy_price(int buy_price) { this.buy_price = buy_price; }
	public int get_purchase_limit() { return purchase_limit; }
	public void set_purchase_limit(int purchase_limit) {
		this.purchase_limit = purchase_limit;
	}
	public int get_purchased_quantity() { return purchased_quantity; }
	public void set_purchased_quantity(int purchased_quantity) {
		this.purchased_quantity = purchased_quantity;
	}
	public Equipment get_equipment() { return equipment; }
	public void set_equipment(Equipment equipment) { this.equipment = equipment; }
	public ShopMaterialRequirement[] get_material_requirements() {
		return material_requirements;
	}
	public void set_material_requirements(
			ShopMaterialRequirement material_requirements[]) {
		this.material_requirements = material_requirements;
	}
}
