package model.skill;

public class Skill {

	private int id;
	private String skill_id;
	private String skill_name;
	private String description;
	private String skill_type;
	private int base_power;
	private double scaling_percent;
	private int mp_cost;

	public Skill() {
		super();
	}

	public Skill(String skill_id, String skill_name, String description) {
		super();
		this.skill_id = skill_id;
		this.skill_name = skill_name;
		this.description = description;
	}

	public Skill(String skill_id, String skill_name, String description, String skill_type, int base_power,
			double scaling_percent, int mp_cost) {
		super();
		this.skill_id = skill_id;
		this.skill_name = skill_name;
		this.description = description;
		this.skill_type = skill_type;
		this.base_power = base_power;
		this.scaling_percent = scaling_percent;
		this.mp_cost = mp_cost;
	}

	public int get_id() {
		return id;
	}

	public void set_id(int id) {
		this.id = id;
	}

	public String get_skill_id() {
		return skill_id;
	}

	public void set_skill_id(String skill_id) {
		this.skill_id = skill_id;
	}

	public String get_skill_name() {
		return skill_name;
	}

	public void set_skill_name(String skill_name) {
		this.skill_name = skill_name;
	}

	public String get_description() {
		return description;
	}

	public void set_description(String description) {
		this.description = description;
	}

	public String get_skill_type() {
		return skill_type;
	}

	public void set_skill_type(String skill_type) {
		this.skill_type = skill_type;
	}

	public int get_base_power() {
		return base_power;
	}

	public void set_base_power(int base_power) {
		this.base_power = base_power;
	}

	public double get_scaling_percent() {
		return scaling_percent;
	}

	public void set_scaling_percent(double scaling_percent) {
		this.scaling_percent = scaling_percent;
	}

	public int get_mp_cost() {
		return mp_cost;
	}

	public void set_mp_cost(int mp_cost) {
		this.mp_cost = mp_cost;
	}
}
