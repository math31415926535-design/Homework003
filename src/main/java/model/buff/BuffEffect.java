package model.buff;

public class BuffEffect {

	private int id;
	private String buff_effect_id;
	private String buff_id;
	private String buff_effect_name;
	private String trigger_type;
	private String effect_type;
	private String effect_description;
	private BuffEffectParameter parameters[] = new BuffEffectParameter[0];

	public int get_id() { return id; }
	public void set_id(int id) { this.id = id; }
	public String get_buff_effect_id() { return buff_effect_id; }
	public void set_buff_effect_id(String value) { buff_effect_id = value; }
	public String get_buff_id() { return buff_id; }
	public void set_buff_id(String buff_id) { this.buff_id = buff_id; }
	public String get_buff_effect_name() { return buff_effect_name; }
	public void set_buff_effect_name(String value) { buff_effect_name = value; }
	public String get_trigger_type() { return trigger_type; }
	public void set_trigger_type(String trigger_type) { this.trigger_type = trigger_type; }
	public String get_effect_type() { return effect_type; }
	public void set_effect_type(String effect_type) { this.effect_type = effect_type; }
	public String get_effect_description() { return effect_description; }
	public void set_effect_description(String value) { effect_description = value; }
	public BuffEffectParameter[] get_parameters() { return parameters; }
	public void set_parameters(BuffEffectParameter parameters[]) {
		this.parameters = parameters;
	}

	public String get_parameter(String parameter_name) {
		for (int i = 0; i < parameters.length; i++) {
			if (parameter_name.equals(parameters[i].get_parameter_name())) {
				return parameters[i].get_parameter_value();
			}
		}
		return null;
	}

	public int get_int_parameter(String parameter_name) {
		String value = get_parameter(parameter_name);
		if (value == null || value.trim().equals("")) return 0;
		return (int) Double.parseDouble(value);
	}
}
