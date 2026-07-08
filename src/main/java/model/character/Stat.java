package model.character;

public class Stat {

	private int base_value;
	private int base_bonus_value;
	private int additive_value;
	private double multiplier_percent;
	private int actual_value;

	public Stat() {
		super();
	}

	public Stat(int base_value) {
		super();
		this.base_value = base_value;
		calculate_actual_value();
	}

	public int calculate_actual_value() {
		// 武器 ATK 屬於基礎值加成，會先與人物基礎 ATK 合併。
		double value = (base_value + base_bonus_value)
				* (1 + multiplier_percent / 100.0) + additive_value;
		actual_value = (int) value;
		return actual_value;
	}

	public void reset_modifier() {
		base_bonus_value = 0;
		additive_value = 0;
		multiplier_percent = 0;
		calculate_actual_value();
	}

	public int get_base_value() {
		return base_value;
	}

	public void set_base_value(int base_value) {
		this.base_value = base_value;
	}

	public int get_base_bonus_value() {
		return base_bonus_value;
	}

	public void set_base_bonus_value(int base_bonus_value) {
		this.base_bonus_value = base_bonus_value;
	}

	public int get_additive_value() {
		return additive_value;
	}

	public void set_additive_value(int additive_value) {
		this.additive_value = additive_value;
	}

	public double get_multiplier_percent() {
		return multiplier_percent;
	}

	public void set_multiplier_percent(double multiplier_percent) {
		this.multiplier_percent = multiplier_percent;
	}

	public int get_actual_value() {
		return actual_value;
	}

	public void set_actual_value(int actual_value) {
		this.actual_value = actual_value;
	}
}
