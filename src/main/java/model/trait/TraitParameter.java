package model.trait;

public class TraitParameter {

	private int id;
	private String trait_id;
	private String parameter_name;
	private String parameter_type;
	private String parameter_value;

	public TraitParameter() {
		super();
	}

	public TraitParameter(String trait_id, String parameter_name, String parameter_type, String parameter_value) {
		super();
		this.trait_id = trait_id;
		this.parameter_name = parameter_name;
		this.parameter_type = parameter_type;
		this.parameter_value = parameter_value;
	}

	public int get_id() {
		return id;
	}

	public void set_id(int id) {
		this.id = id;
	}

	public String get_trait_id() {
		return trait_id;
	}

	public void set_trait_id(String trait_id) {
		this.trait_id = trait_id;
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

	// 參數統一存成文字，使用時再依 parameter_type 轉成需要的型別。
	public void set_parameter_value(String parameter_value) {
		this.parameter_value = parameter_value;
	}
}
