package model.monster;

public class MonsterDrop {

	private int id;
	private String monster_id;
	private String item_id;
	private double drop_rate;
	private int min_quantity;
	private int max_quantity;

	public MonsterDrop() {
		super();
	}

	public MonsterDrop(String monster_id, String item_id, double drop_rate, int min_quantity, int max_quantity) {
		super();
		this.monster_id = monster_id;
		this.item_id = item_id;
		this.drop_rate = drop_rate;
		this.min_quantity = min_quantity;
		this.max_quantity = max_quantity;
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

	public String get_item_id() {
		return item_id;
	}

	public void set_item_id(String item_id) {
		this.item_id = item_id;
	}

	public double get_drop_rate() {
		return drop_rate;
	}

	public void set_drop_rate(double drop_rate) {
		this.drop_rate = drop_rate;
	}

	public int get_min_quantity() {
		return min_quantity;
	}

	public void set_min_quantity(int min_quantity) {
		this.min_quantity = min_quantity;
	}

	public int get_max_quantity() {
		return max_quantity;
	}

	public void set_max_quantity(int max_quantity) {
		this.max_quantity = max_quantity;
	}
}
