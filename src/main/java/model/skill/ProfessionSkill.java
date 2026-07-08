package model.skill;

public class ProfessionSkill {

	private int id;
	private String profession_id;
	private String skill_id;
	private int learn_level;

	public ProfessionSkill() {
		super();
	}

	public ProfessionSkill(String profession_id, String skill_id, int learn_level) {
		super();
		this.profession_id = profession_id;
		this.skill_id = skill_id;
		this.learn_level = learn_level;
	}

	public int get_id() {
		return id;
	}

	public void set_id(int id) {
		this.id = id;
	}

	public String get_profession_id() {
		return profession_id;
	}

	public void set_profession_id(String profession_id) {
		this.profession_id = profession_id;
	}

	public String get_skill_id() {
		return skill_id;
	}

	public void set_skill_id(String skill_id) {
		this.skill_id = skill_id;
	}

	public int get_learn_level() {
		return learn_level;
	}

	public void set_learn_level(int learn_level) {
		this.learn_level = learn_level;
	}
}
