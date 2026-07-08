package model.equipment;

public class MonsterEquipmentDrop {

	private int id;
	private String monster_id;
	private String equipment_id;
	private double drop_rate;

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

	public String get_equipment_id() {
		return equipment_id;
	}

	public void set_equipment_id(String equipment_id) {
		this.equipment_id = equipment_id;
	}

	public double get_drop_rate() {
		return drop_rate;
	}

	public void set_drop_rate(double drop_rate) {
		this.drop_rate = drop_rate;
	}
}
