package model.monster;

public class MonsterSkill {

	private int id;
	private String monster_id;
	private String skill_id;
	private int use_weight;
	private int priority;

	public MonsterSkill() {
		super();
	}

	public MonsterSkill(String monster_id, String skill_id, int use_weight, int priority) {
		super();
		this.monster_id = monster_id;
		this.skill_id = skill_id;
		this.use_weight = use_weight;
		this.priority = priority;
	}

	public int get_id() {
		return id;
	}

	public void set_id(int id) {
		this.id = id;
	}

	public String get_monster_id() {
		return monster_id;
	}

	public void set_monster_id(String monster_id) {
		this.monster_id = monster_id;
	}

	public String get_skill_id() {
		return skill_id;
	}

	public void set_skill_id(String skill_id) {
		this.skill_id = skill_id;
	}

	public int get_use_weight() {
		return use_weight;
	}

	public void set_use_weight(int use_weight) {
		this.use_weight = use_weight;
	}

	public int get_priority() {
		return priority;
	}

	public void set_priority(int priority) {
		this.priority = priority;
	}
}
