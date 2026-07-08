package model.battle;

import model.character.Stat;
import model.monster.Monster;
import model.buff.BattleBuff;
import model.buff.Buff;
import model.buff.BuffEffect;
import model.buff.SkillBuff;

public class BattleMonster {

	private Monster monster;
	private int level;
	private Stat hp;
	private Stat mp;
	private Stat atk;
	private Stat ap;
	private Stat def;
	private Stat mdef;
	private Stat speed;
	private int current_hp;
	private int current_mp;
	private double position;
	private BattleBuff active_buffs[] = new BattleBuff[0];

	public BattleMonster() {
		super();
	}

	public BattleMonster(Monster monster, int level) {
		super();
		this.monster = monster;
		this.level = level;
		this.position = 0;
		prepare_battle_value();
	}

	public void prepare_battle_value() {
		hp = new Stat(monster.calculate_stat(monster.get_base_hp(), monster.get_growth_hp(), level));
		mp = new Stat(monster.calculate_stat(monster.get_base_mp(), monster.get_growth_mp(), level));
		atk = new Stat(monster.calculate_stat(monster.get_base_atk(), monster.get_growth_atk(), level));
		ap = new Stat(monster.calculate_stat(monster.get_base_ap(), monster.get_growth_ap(), level));
		def = new Stat(monster.calculate_stat(monster.get_base_def(), monster.get_growth_def(), level));
		mdef = new Stat(monster.calculate_stat(monster.get_base_mdef(), monster.get_growth_mdef(), level));
		speed = new Stat(monster.calculate_stat(monster.get_base_speed(), monster.get_growth_speed(), level));
		current_hp = hp.get_actual_value();
		current_mp = mp.get_actual_value();
	}

	public void fill_current_status() {
		current_hp = hp.get_actual_value();
		current_mp = mp.get_actual_value();
	}

	public int get_actual_speed() {
		int actual_speed = calculate_battle_stat(
				speed, calculate_active_stat_percent("SPEED"));
		if (actual_speed < 1) {
			actual_speed = 1;
		}
		return actual_speed;
	}

	public int get_actual_attack() {
		return calculate_battle_stat(
				atk, calculate_active_stat_percent("ATK"));
	}

	public int get_actual_magic() {
		return calculate_battle_stat(
				ap, calculate_active_stat_percent("AP"));
	}

	public int get_actual_defense() {
		return calculate_battle_stat(
				def, calculate_active_stat_percent("DEF"));
	}

	public int get_actual_mdef() {
		return calculate_battle_stat(
				mdef, calculate_active_stat_percent("MDEF"));
	}

	public void apply_buff(SkillBuff skill_buff) {
		apply_buff_for_target(skill_buff, "ENEMY", false);
	}

	public void apply_self_buff(SkillBuff skill_buff) {
		apply_buff_for_target(skill_buff, "SELF", true);
	}

	private void apply_buff_for_target(SkillBuff skill_buff,
			String target, boolean just_applied) {
		Buff buff = skill_buff.get_buff();
		if (!has_target_effect(buff, target)) return;
		BattleBuff battle_buff = add_or_refresh_active_buff(
				buff, skill_buff.get_skill_id(),
				skill_buff.get_duration_turn(), just_applied);
		if (battle_buff != null) apply_on_apply_effects(battle_buff);
	}

	private boolean has_target_effect(Buff buff, String target) {
		BuffEffect effects[] = buff.get_effects();
		for (int i = 0; i < effects.length; i++) {
			String effect_target = effects[i].get_parameter("target");
			if (target.equals(effect_target)) return true;
			if ("SELF".equals(target) && effect_target == null) return true;
		}
		return false;
	}

	private BattleBuff add_or_refresh_active_buff(Buff buff,
			String source_id, int duration, boolean just_applied) {
		for (int i = 0; i < active_buffs.length; i++) {
			if (active_buffs[i].get_buff().get_buff_id()
					.equals(buff.get_buff_id())) {
				if ("IGNORE".equals(buff.get_stack_type())) return null;
				if ("STACK".equals(buff.get_stack_type())) {
					active_buffs[i].set_stack_count(Math.min(
							Math.max(1, buff.get_max_stack()),
							active_buffs[i].get_stack_count() + 1));
				} else {
					active_buffs[i].set_stack_count(1);
				}
				active_buffs[i].set_buff(buff);
				active_buffs[i].set_remaining_turns(
						normalize_duration(duration));
				active_buffs[i].set_source_id(source_id);
				active_buffs[i].set_just_applied(just_applied);
				return active_buffs[i];
			}
		}
		BattleBuff new_buffs[] = new BattleBuff[active_buffs.length + 1];
		for (int i = 0; i < active_buffs.length; i++) {
			new_buffs[i] = active_buffs[i];
		}
		new_buffs[new_buffs.length - 1] =
				new BattleBuff(buff, normalize_duration(duration), source_id);
		new_buffs[new_buffs.length - 1].set_just_applied(just_applied);
		active_buffs = new_buffs;
		return new_buffs[new_buffs.length - 1];
	}

	private int normalize_duration(int duration) {
		return duration < 0 ? -1 : Math.max(1, duration);
	}

	private void apply_on_apply_effects(BattleBuff battle_buff) {
		BuffEffect effects[] = battle_buff.get_buff().get_effects();
		for (int i = 0; i < effects.length; i++) {
			if ("ON_APPLY".equals(effects[i].get_trigger_type())
					&& "ADD_SHIELD".equals(effects[i].get_effect_type())) {
				int value = effects[i].get_int_parameter("flat_value")
						* battle_buff.get_stack_count();
				battle_buff.set_shield_value(Math.max(
						battle_buff.get_shield_value(), value));
			}
		}
	}

	public int finish_own_action() {
		int action_percent = 0;
		for (int i = 0; i < active_buffs.length; i++) {
			if (active_buffs[i].is_just_applied()) {
				active_buffs[i].set_just_applied(false);
				continue;
			}
			BuffEffect effects[] = active_buffs[i].get_buff().get_effects();
			for (int j = 0; j < effects.length; j++) {
				if ("TURN_END".equals(effects[j].get_trigger_type())
						&& "ACTION_END_GAIN".equals(
								effects[j].get_effect_type())) {
					action_percent += effects[j].get_int_parameter(
							"action_percent")
							* active_buffs[i].get_stack_count();
				}
			}
			active_buffs[i].pass_one_turn();
		}
		remove_expired_buffs();
		return action_percent;
	}

	private void remove_expired_buffs() {
		int remaining_count = 0;
		for (int i = 0; i < active_buffs.length; i++) {
			if (!active_buffs[i].is_expired()) remaining_count++;
		}
		BattleBuff remaining[] = new BattleBuff[remaining_count];
		int index = 0;
		for (int i = 0; i < active_buffs.length; i++) {
			if (!active_buffs[i].is_expired()) {
				remaining[index] = active_buffs[i];
				index++;
			}
		}
		active_buffs = remaining;
	}

	private int calculate_active_stat_percent(String stat_name) {
		if ("DEF".equals(stat_name)) {
			return calculate_defense_percent();
		}
		int total_percent = 0;
		for (int i = 0; i < active_buffs.length; i++) {
			BuffEffect effects[] = active_buffs[i].get_buff().get_effects();
			for (int j = 0; j < effects.length; j++) {
				if ("STAT_MULTIPLY".equals(effects[j].get_effect_type())
						&& stat_name.equals(
								effects[j].get_parameter("stat_name"))) {
					total_percent += effects[j].get_int_parameter("percent")
							* active_buffs[i].get_stack_count();
				}
			}
		}
		return total_percent;
	}

	private int calculate_defense_percent() {
		int highest_positive_percent = 0;
		int total_negative_percent = 0;
		for (int i = 0; i < active_buffs.length; i++) {
			BuffEffect effects[] = active_buffs[i].get_buff().get_effects();
			for (int j = 0; j < effects.length; j++) {
				if ("STAT_MULTIPLY".equals(effects[j].get_effect_type())
						&& "DEF".equals(effects[j].get_parameter("stat_name"))) {
					int percent = effects[j].get_int_parameter("percent")
							* active_buffs[i].get_stack_count();
					if (percent >= 0) {
						highest_positive_percent = Math.max(
								highest_positive_percent, percent);
					} else {
						total_negative_percent += percent;
					}
				}
			}
		}
		return highest_positive_percent + total_negative_percent;
	}

	private int calculate_battle_stat(Stat stat, int percent) {
		int value = (int) (stat.get_actual_value()
				* (1 + percent / 100.0));
		return Math.max(0, value);
	}

	public int absorb_damage(int damage) {
		int remaining_damage = damage;
		for (int i = 0; i < active_buffs.length; i++) {
			int old_shield = active_buffs[i].get_shield_value();
			int absorbed = Math.min(
					old_shield, remaining_damage);
			active_buffs[i].set_shield_value(
					old_shield - absorbed);
			if (old_shield > 0
					&& active_buffs[i].get_shield_value() == 0
					&& has_effect(active_buffs[i], "ADD_SHIELD")) {
				active_buffs[i].set_remaining_turns(0);
			}
			remaining_damage -= absorbed;
			if (remaining_damage == 0) break;
		}
		remove_expired_buffs();
		return remaining_damage;
	}

	private boolean has_effect(BattleBuff battle_buff, String effect_type) {
		BuffEffect effects[] = battle_buff.get_buff().get_effects();
		for (int i = 0; i < effects.length; i++) {
			if (effect_type.equals(effects[i].get_effect_type())) return true;
		}
		return false;
	}

	public int get_shield() {
		int shield = 0;
		for (int i = 0; i < active_buffs.length; i++) {
			shield += active_buffs[i].get_shield_value();
		}
		return shield;
	}

	public int get_next_attack_damage_percent() {
		int percent = 0;
		for (int i = 0; i < active_buffs.length; i++) {
			BuffEffect effects[] = active_buffs[i].get_buff().get_effects();
			for (int j = 0; j < effects.length; j++) {
				if ("NEXT_ATTACK_DAMAGE".equals(effects[j].get_effect_type())) {
					percent += effects[j].get_int_parameter("percent")
							* active_buffs[i].get_stack_count();
				}
			}
		}
		return percent;
	}

	public int consume_next_attack_damage_percent() {
		int value = get_next_attack_damage_percent();
		for (int i = 0; i < active_buffs.length; i++) {
			BuffEffect effects[] = active_buffs[i].get_buff().get_effects();
			for (int j = 0; j < effects.length; j++) {
				if ("NEXT_ATTACK_DAMAGE".equals(effects[j].get_effect_type())) {
					active_buffs[i].set_remaining_turns(0);
				}
			}
		}
		remove_expired_buffs();
		return value;
	}

	public BattleBuff[] get_active_buffs() {
		return active_buffs;
	}

	public boolean is_alive() {
		return current_hp > 0;
	}

	public long get_experience_reward() {
		return monster.calculate_experience(level);
	}

	public int get_gold_reward() {
		return monster.calculate_gold(level);
	}

	public Monster get_monster() {
		return monster;
	}

	public void set_monster(Monster monster) {
		this.monster = monster;
	}

	public int get_level() {
		return level;
	}

	public void set_level(int level) {
		this.level = level;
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

	public double get_position() {
		return position;
	}

	public void set_position(double position) {
		this.position = position;
	}
}
