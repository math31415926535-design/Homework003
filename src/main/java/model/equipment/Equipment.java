package model.equipment;

public class Equipment {

	private int id;
	private String equipment_id;
	private String equipment_name;
	private String equipment_type;
	private String usage_type;
	private int required_level;
	private String description;
	private int sell_price;

	public int get_id() {
		return id;
	}

	public void set_id(int id) {
		this.id = id;
	}

	public String get_equipment_id() {
		return equipment_id;
	}

	public void set_equipment_id(String equipment_id) {
		this.equipment_id = equipment_id;
	}

	public String get_equipment_name() {
		return equipment_name;
	}

	public void set_equipment_name(String equipment_name) {
		this.equipment_name = equipment_name;
	}

	public String get_equipment_type() {
		return equipment_type;
	}

	public void set_equipment_type(String equipment_type) {
		this.equipment_type = equipment_type;
	}

	public String get_usage_type() {
		return usage_type;
	}

	public void set_usage_type(String usage_type) {
		this.usage_type = usage_type;
	}

	public int get_required_level() {
		return required_level;
	}

	public void set_required_level(int required_level) {
		this.required_level = required_level;
	}

	public String get_description() {
		return description;
	}

	public void set_description(String description) {
		this.description = description;
	}

	public int get_sell_price() {
		return sell_price;
	}

	public void set_sell_price(int sell_price) {
		this.sell_price = sell_price;
	}
}
