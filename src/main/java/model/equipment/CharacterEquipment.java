package model.equipment;

public class CharacterEquipment {

	private int id;
	private String character_id;
	private String equipment_id;
	private String equipped_slot;
	private Equipment equipment;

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

	public String get_equipment_id() {
		return equipment_id;
	}

	public void set_equipment_id(String equipment_id) {
		this.equipment_id = equipment_id;
	}

	public String get_equipped_slot() {
		return equipped_slot;
	}

	public void set_equipped_slot(String equipped_slot) {
		this.equipped_slot = equipped_slot;
	}

	public Equipment get_equipment() {
		return equipment;
	}

	public void set_equipment(Equipment equipment) {
		this.equipment = equipment;
	}

	@Override
	public String toString() {
		return equipment == null ? equipment_id : equipment.get_equipment_name();
	}
}
