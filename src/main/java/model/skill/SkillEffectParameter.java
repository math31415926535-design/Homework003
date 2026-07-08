package model.skill;

public class SkillEffectParameter {

	private int id;
	private String skill_effect_id;
	private String parameter_name;
	private String parameter_type;
	private String parameter_value;

	public int get_id() { return id; }
	public void set_id(int id) { this.id = id; }
	public String get_skill_effect_id() { return skill_effect_id; }
	public void set_skill_effect_id(String value) { skill_effect_id = value; }
	public String get_parameter_name() { return parameter_name; }
	public void set_parameter_name(String value) { parameter_name = value; }
	public String get_parameter_type() { return parameter_type; }
	public void set_parameter_type(String value) { parameter_type = value; }
	public String get_parameter_value() { return parameter_value; }
	public void set_parameter_value(String value) { parameter_value = value; }
}
