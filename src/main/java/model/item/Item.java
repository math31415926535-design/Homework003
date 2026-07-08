package model.item;

public class Item {

	private int id;
	private String item_id;
	private String item_name;
	private String item_type;
	private String description;
	private int max_stack;
	private int sell_price;

	public int get_id() {
		return id;
	}

	public void set_id(int id) {
		this.id = id;
	}

	public String get_item_id() {
		return item_id;
	}

	public void set_item_id(String item_id) {
		this.item_id = item_id;
	}

	public String get_item_name() {
		return item_name;
	}

	public void set_item_name(String item_name) {
		this.item_name = item_name;
	}

	public String get_item_type() {
		return item_type;
	}

	public void set_item_type(String item_type) {
		this.item_type = item_type;
	}

	public String get_description() {
		return description;
	}

	public void set_description(String description) {
		this.description = description;
	}

	public int get_max_stack() {
		return max_stack;
	}

	public void set_max_stack(int max_stack) {
		this.max_stack = max_stack;
	}

	public int get_sell_price() {
		return sell_price;
	}

	public void set_sell_price(int sell_price) {
		this.sell_price = sell_price;
	}
}
