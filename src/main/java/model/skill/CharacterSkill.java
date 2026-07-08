package model.skill;

public class CharacterSkill {

	private int id;
	private String character_id;
	private String skill_id;
	private boolean equipped;
	private int slot_number;

	public CharacterSkill() {
		super();
	}

	public CharacterSkill(String character_id, String skill_id) {
		super();
		this.character_id = character_id;
		this.skill_id = skill_id;
		this.equipped = false;
		this.slot_number = 0;
	}

	public int get_id() {
		return id;
	}

	public void set_id(int id) {
		this.id = id;
	}

	public String get_character_id() {
		return character_id;
	}

	public void set_character_id(String character_id) {
		this.character_id = character_id;
	}

	public String get_skill_id() {
		return skill_id;
	}

	public void set_skill_id(String skill_id) {
		this.skill_id = skill_id;
	}

	public boolean is_equipped() {
		return equipped;
	}

	public void set_equipped(boolean equipped) {
		this.equipped = equipped;
	}

	public int get_slot_number() {
		return slot_number;
	}

	public void set_slot_number(int slot_number) {
		this.slot_number = slot_number;
	}
}
