package model.monster;

public class Monster {

	private int id;
	private String monster_id;
	private String monster_name;
	private String rank_id;
	private String race_id;
	private int base_hp;
	private int base_mp;
	private int base_atk;
	private int base_ap;
	private int base_def;
	private int base_mdef;
	private int base_speed;
	private int growth_hp;
	private int growth_mp;
	private int growth_atk;
	private int growth_ap;
	private int growth_def;
	private int growth_mdef;
	private int growth_speed;
	private int base_experience;
	private double experience_growth_rate;
	private int base_gold;
	private int gold_growth;

	public Monster() {
		super();
	}

	public Monster(String monster_id, String monster_name, String rank_id, String race_id) {
		super();
		this.monster_id = monster_id;
		this.monster_name = monster_name;
		this.rank_id = rank_id;
		this.race_id = race_id;
	}

	// 基礎值加上每次升級的成長值。
	public int calculate_stat(int base_value, int growth_value, int level) {
		return base_value + growth_value * (level - 1);
	}

	public long calculate_experience(int level) {
		return (long) Math.ceil(base_experience * Math.pow(experience_growth_rate, level - 1));
	}

	public int calculate_gold(int level) {
		return base_gold + gold_growth * (level - 1);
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

	public String get_monster_name() {
		return monster_name;
	}

	public void set_monster_name(String monster_name) {
		this.monster_name = monster_name;
	}

	public String get_rank_id() {
		return rank_id;
	}

	public void set_rank_id(String rank_id) {
		this.rank_id = rank_id;
	}

	public String get_race_id() {
		return race_id;
	}

	public void set_race_id(String race_id) {
		this.race_id = race_id;
	}

	public int get_base_hp() {
		return base_hp;
	}

	public void set_base_hp(int base_hp) {
		this.base_hp = base_hp;
	}

	public int get_base_mp() {
		return base_mp;
	}

	public void set_base_mp(int base_mp) {
		this.base_mp = base_mp;
	}

	public int get_base_atk() {
		return base_atk;
	}

	public void set_base_atk(int base_atk) {
		this.base_atk = base_atk;
	}

	public int get_base_ap() {
		return base_ap;
	}

	public void set_base_ap(int base_ap) {
		this.base_ap = base_ap;
	}

	public int get_base_def() {
		return base_def;
	}

	public void set_base_def(int base_def) {
		this.base_def = base_def;
	}

	public int get_base_mdef() {
		return base_mdef;
	}

	public void set_base_mdef(int base_mdef) {
		this.base_mdef = base_mdef;
	}

	public int get_base_speed() {
		return base_speed;
	}

	public void set_base_speed(int base_speed) {
		this.base_speed = base_speed;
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

	public int get_base_experience() {
		return base_experience;
	}

	public void set_base_experience(int base_experience) {
		this.base_experience = base_experience;
	}

	public double get_experience_growth_rate() {
		return experience_growth_rate;
	}

	public void set_experience_growth_rate(double experience_growth_rate) {
		this.experience_growth_rate = experience_growth_rate;
	}

	public int get_base_gold() {
		return base_gold;
	}

	public void set_base_gold(int base_gold) {
		this.base_gold = base_gold;
	}

	public int get_gold_growth() {
		return gold_growth;
	}

	public void set_gold_growth(int gold_growth) {
		this.gold_growth = gold_growth;
	}
}
