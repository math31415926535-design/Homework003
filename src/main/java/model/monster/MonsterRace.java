package model.monster;

public class MonsterRace {

	private int id;
	private String race_id;
	private String race_name;
	private String description;

	public MonsterRace() {
		super();
	}

	public MonsterRace(String race_id, String race_name, String description) {
		super();
		this.race_id = race_id;
		this.race_name = race_name;
		this.description = description;
	}

	public int get_id() {
		return id;
	}

	public void set_id(int id) {
		this.id = id;
	}

	public String get_race_id() {
		return race_id;
	}

	public void set_race_id(String race_id) {
		this.race_id = race_id;
	}

	public String get_race_name() {
		return race_name;
	}

	public void set_race_name(String race_name) {
		this.race_name = race_name;
	}

	public String get_description() {
		return description;
	}

	public void set_description(String description) {
		this.description = description;
	}
}
