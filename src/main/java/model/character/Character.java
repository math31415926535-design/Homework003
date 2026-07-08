package model.character;

public class Character {

	private int id;
	private String character_id;
	private int member_id;
	private String character_name;
	private String profession_id;
	private int level;
	private long experience;
	private long gold;
	private int base_skill_slot_count = 4;
	private int trait_skill_slot_count;
	// Stat 內的 Buff 加成只在戰鬥中使用，資料庫只保存基礎值。
	private Stat hp = new Stat();
	private Stat mp = new Stat();
	private Stat atk = new Stat();
	private Stat ap = new Stat();
	private Stat def = new Stat();
	private Stat mdef = new Stat();
	private Stat speed = new Stat(100);
	private int current_hp;
	private int current_mp;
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
	// 物穿、爆率與吸血沒有基礎值，只由裝備等效果提供。
	private int flat_physical_penetration;
	private double percent_physical_penetration;
	private double critical_rate;
	private double physical_lifesteal;
	private double damage_reflection;
	private int turn_end_mp_recovery;
	private int battle_end_recover_percent;
	private int battle_start_action_percent;
	private int loot_drop_bonus_percent;
	private int gold_reward_bonus_percent;
	private int experience_reward_bonus_percent;

	public Character() {
		super();
	}

	public Character(String character_id, int member_id, String character_name, String profession_id) {
		super();
		this.character_id = character_id;
		this.member_id = member_id;
		this.character_name = character_name;
		this.profession_id = profession_id;
		this.level = 1;
		this.experience = 0;
	}

	public void calculate_level_stats() {
		hp.set_base_value(base_hp + growth_hp * (level - 1));
		mp.set_base_value(base_mp + growth_mp * (level - 1));
		atk.set_base_value(base_atk + growth_atk * (level - 1));
		ap.set_base_value(base_ap + growth_ap * (level - 1));
		def.set_base_value(base_def + growth_def * (level - 1));
		mdef.set_base_value(base_mdef + growth_mdef * (level - 1));
		speed.set_base_value(base_speed + growth_speed * (level - 1));
		calculate_all_stats();
	}

	public void increase_stats_one_level() {
		hp.set_base_value(hp.get_base_value() + growth_hp);
		mp.set_base_value(mp.get_base_value() + growth_mp);
		atk.set_base_value(atk.get_base_value() + growth_atk);
		ap.set_base_value(ap.get_base_value() + growth_ap);
		def.set_base_value(def.get_base_value() + growth_def);
		mdef.set_base_value(mdef.get_base_value() + growth_mdef);
		speed.set_base_value(speed.get_base_value() + growth_speed);
		calculate_all_stats();
	}

	private void calculate_all_stats() {
		hp.calculate_actual_value();
		mp.calculate_actual_value();
		atk.calculate_actual_value();
		ap.calculate_actual_value();
		def.calculate_actual_value();
		mdef.calculate_actual_value();
		speed.calculate_actual_value();
	}

	public void recalculate_stats() {
		calculate_all_stats();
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

	public int get_member_id() {
		return member_id;
	}

	public void set_member_id(int member_id) {
		this.member_id = member_id;
	}

	public String get_character_name() {
		return character_name;
	}

	public void set_character_name(String character_name) {
		this.character_name = character_name;
	}

	public String get_profession_id() {
		return profession_id;
	}

	public void set_profession_id(String profession_id) {
		this.profession_id = profession_id;
	}

	public int get_level() {
		return level;
	}

	public void set_level(int level) {
		this.level = level;
	}

	public long get_experience() {
		return experience;
	}

	public void set_experience(long experience) {
		this.experience = experience;
	}

	public long get_gold() {
		return gold;
	}

	public void set_gold(long gold) {
		this.gold = gold;
	}

	public int get_total_skill_slot_count() {
		return base_skill_slot_count + trait_skill_slot_count;
	}

	public void set_base_skill_slot_count(int base_skill_slot_count) {
		this.base_skill_slot_count = base_skill_slot_count;
	}

	public int get_trait_skill_slot_count() {
		return trait_skill_slot_count;
	}

	public void set_trait_skill_slot_count(int trait_skill_slot_count) {
		this.trait_skill_slot_count = trait_skill_slot_count;
	}

	public Stat get_hp() {
		return hp;
	}

	public void set_hp(Stat hp) {
		this.hp = hp;
	}

	public Stat get_mp() {
		return mp;
	}

	public void set_mp(Stat mp) {
		this.mp = mp;
	}

	public Stat get_atk() {
		return atk;
	}

	public void set_atk(Stat atk) {
		this.atk = atk;
	}

	public Stat get_ap() {
		return ap;
	}

	public void set_ap(Stat ap) {
		this.ap = ap;
	}

	public Stat get_def() {
		return def;
	}

	public void set_def(Stat def) {
		this.def = def;
	}

	public Stat get_mdef() {
		return mdef;
	}

	public void set_mdef(Stat mdef) {
		this.mdef = mdef;
	}

	public Stat get_speed() {
		return speed;
	}

	public void set_speed(Stat speed) {
		this.speed = speed;
	}

	public int get_current_hp() {
		return current_hp;
	}

	public void set_current_hp(int current_hp) {
		this.current_hp = current_hp;
	}

	public int get_current_mp() {
		return current_mp;
	}

	public void set_current_mp(int current_mp) {
		this.current_mp = current_mp;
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

	public int get_flat_physical_penetration() {
		return flat_physical_penetration;
	}

	public void set_flat_physical_penetration(int flat_physical_penetration) {
		this.flat_physical_penetration = flat_physical_penetration;
	}

	public double get_percent_physical_penetration() {
		return percent_physical_penetration;
	}

	public void set_percent_physical_penetration(double percent_physical_penetration) {
		this.percent_physical_penetration = percent_physical_penetration;
	}

	public double get_critical_rate() {
		return critical_rate;
	}

	public void set_critical_rate(double critical_rate) {
		this.critical_rate = critical_rate;
	}

	public double get_physical_lifesteal() {
		return physical_lifesteal;
	}

	public void set_physical_lifesteal(double physical_lifesteal) {
		this.physical_lifesteal = physical_lifesteal;
	}

	public double get_damage_reflection() {
		return damage_reflection;
	}

	public void set_damage_reflection(double damage_reflection) {
		this.damage_reflection = damage_reflection;
	}

	public int get_turn_end_mp_recovery() {
		return turn_end_mp_recovery;
	}

	public void set_turn_end_mp_recovery(int turn_end_mp_recovery) {
		this.turn_end_mp_recovery = turn_end_mp_recovery;
	}

	public int get_battle_end_recover_percent() {
		return battle_end_recover_percent;
	}

	public void set_battle_end_recover_percent(int battle_end_recover_percent) {
		this.battle_end_recover_percent = battle_end_recover_percent;
	}

	public int get_battle_start_action_percent() {
		return battle_start_action_percent;
	}

	public void set_battle_start_action_percent(int battle_start_action_percent) {
		this.battle_start_action_percent = battle_start_action_percent;
	}

	public int get_loot_drop_bonus_percent() {
		return loot_drop_bonus_percent;
	}

	public void set_loot_drop_bonus_percent(int loot_drop_bonus_percent) {
		this.loot_drop_bonus_percent = loot_drop_bonus_percent;
	}

	public int get_gold_reward_bonus_percent() {
		return gold_reward_bonus_percent;
	}

	public void set_gold_reward_bonus_percent(int gold_reward_bonus_percent) {
		this.gold_reward_bonus_percent = gold_reward_bonus_percent;
	}

	public int get_experience_reward_bonus_percent() {
		return experience_reward_bonus_percent;
	}

	public void set_experience_reward_bonus_percent(
			int experience_reward_bonus_percent) {
		this.experience_reward_bonus_percent = experience_reward_bonus_percent;
	}
}
