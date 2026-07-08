package model.item;

public class ItemEffect {

	private int id;
	private String item_effect_id;
	private String item_id;
	private String effect_type;
	private int effect_order;

	public int get_id() {
		return id;
	}

	public void set_id(int id) {
		this.id = id;
	}

	public String get_item_effect_id() {
		return item_effect_id;
	}

	public void set_item_effect_id(String item_effect_id) {
		this.item_effect_id = item_effect_id;
	}

	public String get_item_id() {
		return item_id;
	}

	public void set_item_id(String item_id) {
		this.item_id = item_id;
	}

	public String get_effect_type() {
		return effect_type;
	}

	public void set_effect_type(String effect_type) {
		this.effect_type = effect_type;
	}

	public int get_effect_order() {
		return effect_order;
	}

	public void set_effect_order(int effect_order) {
		this.effect_order = effect_order;
	}
}
