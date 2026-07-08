package model.skill;

public class SkillEffect {

	private int id;
	private String skill_effect_id;
	private String skill_id;
	private String effect_id;
	private String effect_name;
	private String effect_type;
	private String effect_description;
	private int effect_order;
	private String target_type;
	private int icon_index;
	private SkillEffectParameter parameters[] = new SkillEffectParameter[0];

	public int get_id() { return id; }
	public void set_id(int id) { this.id = id; }
	public String get_skill_effect_id() { return skill_effect_id; }
	public void set_skill_effect_id(String value) { skill_effect_id = value; }
	public String get_skill_id() { return skill_id; }
	public void set_skill_id(String value) { skill_id = value; }
	public String get_effect_id() { return effect_id; }
	public void set_effect_id(String value) { effect_id = value; }
	public String get_effect_name() { return effect_name; }
	public void set_effect_name(String value) { effect_name = value; }
	public String get_effect_type() { return effect_type; }
	public void set_effect_type(String value) { effect_type = value; }
	public String get_effect_description() { return effect_description; }
	public void set_effect_description(String value) { effect_description = value; }
	public int get_effect_order() { return effect_order; }
	public void set_effect_order(int value) { effect_order = value; }
	public String get_target_type() { return target_type; }
	public void set_target_type(String value) { target_type = value; }
	public int get_icon_index() { return icon_index; }
	public void set_icon_index(int value) { icon_index = value; }
	public SkillEffectParameter[] get_parameters() { return parameters; }
	public void set_parameters(SkillEffectParameter values[]) { parameters = values; }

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
