package model.equipment;

public class EquipmentStat {

	private int id;
	private String equipment_id;
	private String stat_type;
	private String modifier_type;
	private double modifier_value;

	public int get_id() {
		return id;
	}

	public void set_id(int id) {
		this.id = id;
	}

	public String get_equipment_id() {
		return equipment_id;
	}

	public void set_equipment_id(String equipment_id) {
		this.equipment_id = equipment_id;
	}

	public String get_stat_type() {
		return stat_type;
	}

	public void set_stat_type(String stat_type) {
		this.stat_type = stat_type;
	}

	public String get_modifier_type() {
		return modifier_type;
	}

	public void set_modifier_type(String modifier_type) {
		this.modifier_type = modifier_type;
	}

	public double get_modifier_value() {
		return modifier_value;
	}

	public void set_modifier_value(double modifier_value) {
		this.modifier_value = modifier_value;
	}
}
