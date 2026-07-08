package model.item;

public class ItemEffectParameter {

	private int id;
	private String item_effect_id;
	private String parameter_name;
	private String parameter_type;
	private String parameter_value;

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

	public String get_parameter_name() {
		return parameter_name;
	}

	public void set_parameter_name(String parameter_name) {
		this.parameter_name = parameter_name;
	}

	public String get_parameter_type() {
		return parameter_type;
	}

	public void set_parameter_type(String parameter_type) {
		this.parameter_type = parameter_type;
	}

	public String get_parameter_value() {
		return parameter_value;
	}

	public void set_parameter_value(String parameter_value) {
		this.parameter_value = parameter_value;
	}
}
