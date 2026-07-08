package model.character;

public class Profession {

	private int id;
	private String profession_id;
	private String profession_name;
	private String description;
	private int growth_hp;
	private int growth_mp;
	private int growth_atk;
	private int growth_ap;
	private int growth_def;
	private int growth_mdef;
	private int growth_speed;

	public Profession() {
		super();
	}

	public Profession(String profession_id, String profession_name, String description) {
		super();
		this.profession_id = profession_id;
		this.profession_name = profession_name;
		this.description = description;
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

	public String get_profession_name() {
		return profession_name;
	}

	public void set_profession_name(String profession_name) {
		this.profession_name = profession_name;
	}

	public String get_description() {
		return description;
	}

	public void set_description(String description) {
		this.description = description;
	}

	public int get_growth_hp() {
		return growth_hp;
	}

	public void set_growth_hp(int growth_hp) {
		this.growth_hp = growth_hp;
	}

	public int get_growth_mp() {
		return growth_mp;
	}

	public void set_growth_mp(int growth_mp) {
		this.growth_mp = growth_mp;
	}

	public int get_growth_atk() {
		return growth_atk;
	}

	public void set_growth_atk(int growth_atk) {
		this.growth_atk = growth_atk;
	}

	public int get_growth_ap() {
		return growth_ap;
	}

	public void set_growth_ap(int growth_ap) {
		this.growth_ap = growth_ap;
	}

	public int get_growth_def() {
		return growth_def;
	}

	public void set_growth_def(int growth_def) {
		this.growth_def = growth_def;
	}

	public int get_growth_mdef() {
		return growth_mdef;
	}

	public void set_growth_mdef(int growth_mdef) {
		this.growth_mdef = growth_mdef;
	}

	public int get_growth_speed() {
		return growth_speed;
	}

	public void set_growth_speed(int growth_speed) {
		this.growth_speed = growth_speed;
	}
}
