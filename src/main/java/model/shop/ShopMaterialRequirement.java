package model.shop;

public class ShopMaterialRequirement {

	private int id;
	private String shop_id;
	private String product_type;
	private String product_id;
	private String material_item_id;
	private String material_name;
	private int required_quantity;
	private int owned_quantity;

	public int get_id() { return id; }
	public void set_id(int id) { this.id = id; }
	public String get_shop_id() { return shop_id; }
	public void set_shop_id(String shop_id) { this.shop_id = shop_id; }
	public String get_product_type() { return product_type; }
	public void set_product_type(String product_type) { this.product_type = product_type; }
	public String get_product_id() { return product_id; }
	public void set_product_id(String product_id) { this.product_id = product_id; }
	public String get_material_item_id() { return material_item_id; }
	public void set_material_item_id(String material_item_id) {
		this.material_item_id = material_item_id;
	}
	public String get_material_name() { return material_name; }
	public void set_material_name(String material_name) { this.material_name = material_name; }
	public int get_required_quantity() { return required_quantity; }
	public void set_required_quantity(int required_quantity) {
		this.required_quantity = required_quantity;
	}
	public int get_owned_quantity() { return owned_quantity; }
	public void set_owned_quantity(int owned_quantity) { this.owned_quantity = owned_quantity; }
}
