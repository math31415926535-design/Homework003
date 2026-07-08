package model.region;

public class RegionMonster {

	private int id;
	private String region_id;
	private String monster_id;
	private int min_level;
	private int max_level;
	private int spawn_weight;

	public RegionMonster() {
		super();
	}

	public RegionMonster(String region_id, String monster_id, int min_level, int max_level, int spawn_weight) {
		super();
		this.region_id = region_id;
		this.monster_id = monster_id;
		this.min_level = min_level;
		this.max_level = max_level;
		this.spawn_weight = spawn_weight;
	}

	public int get_id() {
		return id;
	}

	public void set_id(int id) {
		this.id = id;
	}

	public String get_region_id() {
		return region_id;
	}

	public void set_region_id(String region_id) {
		this.region_id = region_id;
	}

	public String get_monster_id() {
		return monster_id;
	}

	public void set_monster_id(String monster_id) {
		this.monster_id = monster_id;
	}

	public int get_min_level() {
		return min_level;
	}

	public void set_min_level(int min_level) {
		this.min_level = min_level;
	}

	public int get_max_level() {
		return max_level;
	}

	public void set_max_level(int max_level) {
		this.max_level = max_level;
	}

	public int get_spawn_weight() {
		return spawn_weight;
	}

	public void set_spawn_weight(int spawn_weight) {
		this.spawn_weight = spawn_weight;
	}
}
