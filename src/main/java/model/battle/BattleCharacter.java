package model.battle;

import model.character.Character;
import model.character.Stat;
import model.buff.BattleBuff;
import model.buff.Buff;
import model.buff.BuffEffect;
import model.buff.BuffEffectParameter;
import model.buff.SkillBuff;

public class BattleCharacter {

	private Character character;
	private double position;
	private int pending_action_percent;
	private int killing_intent_stack;
	private BattleBuff active_buffs[] = new BattleBuff[0];

	public BattleCharacter() {
		super();
	}

	public BattleCharacter(Character character) {
		super();
		this.character = character;
		this.position = 0;
		prepare_battle_value();
	}

	public void prepare_battle_value() {
		character.get_hp().calculate_actual_value();
		character.get_mp().calculate_actual_value();
		character.get_atk().calculate_actual_value();
		character.get_ap().calculate_actual_value();
		character.get_def().calculate_actual_value();
		character.get_mdef().calculate_actual_value();
		character.get_speed().calculate_actual_value();
		if (character.get_current_hp() > character.get_hp().get_actual_value()) {
			character.set_current_hp(character.get_hp().get_actual_value());
		}
		if (character.get_current_mp() > character.get_mp().get_actual_value()) {
			character.set_current_mp(character.get_mp().get_actual_value());
		}
	}

	/**
	 * 開始新戰鬥時清除上一場留下的暫時效果。
	 * 裝備與角色本身的永久屬性不在這裡清除。
	 */
	public void reset_battle_effects() {
		position = 0;
		pending_action_percent = 0;
		killing_intent_stack = 0;
		active_buffs = new BattleBuff[0];
	}

	public void add_dynamic_shield(String buff_id, String buff_name,
			int shield_value, int duration) {
		if (shield_value <= 0) return;
		Buff buff = new Buff();
		buff.set_buff_id(buff_id);
		buff.set_buff_name(buff_name);
		buff.set_buff_description("獲得 " + shield_value + " 點護盾");
		buff.set_stack_type("REFRESH");
		buff.set_max_stack(1);
		BuffEffect effect = new BuffEffect();
		effect.set_buff_effect_id(buff_id + "_SHIELD");
		effect.set_buff_id(buff_id);
		effect.set_buff_effect_name(buff_name);
		effect.set_trigger_type("ON_APPLY");
		effect.set_effect_type("ADD_SHIELD");
		effect.set_parameters(new BuffEffectParameter[] {
				create_parameter(effect.get_buff_effect_id(),
						"flat_value", "INT", String.valueOf(shield_value))
		});
		buff.set_effects(new BuffEffect[] {effect});
		BattleBuff battle_buff = add_or_refresh_active_buff(
				buff, buff_id, duration, true);
		if (battle_buff != null) apply_on_apply_effects(battle_buff);
	}

	private BuffEffectParameter create_parameter(String effect_id,
			String name, String type, String value) {
		BuffEffectParameter parameter = new BuffEffectParameter();
		parameter.set_buff_effect_id(effect_id);
		parameter.set_parameter_name(name);
		parameter.set_parameter_type(type);
		parameter.set_parameter_value(value);
		return parameter;
	}

	public void apply_buff(SkillBuff skill_buff) {
		apply_buff_for_target(skill_buff, "SELF", true);
	}

	public void apply_enemy_buff(SkillBuff skill_buff) {
		apply_buff_for_target(skill_buff, "ENEMY", false);
	}

	private void apply_buff_for_target(SkillBuff skill_buff,
			String target, boolean just_applied) {
		Buff buff = skill_buff.get_buff();
		if (!has_target_effect(buff, target)) return;
		BattleBuff battle_buff = add_or_refresh_active_buff(
				buff, skill_buff.get_skill_id(),
				skill_buff.get_duration_turn(), just_applied);
		if (battle_buff == null) return;
		apply_on_apply_effects(battle_buff);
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
			if (!active_buffs[i].get_buff().get_buff_id()
					.equals(buff.get_buff_id())) continue;
			String stack_type = buff.get_stack_type();
			if ("IGNORE".equals(stack_type)) return null;
			if ("STACK".equals(stack_type)) {
				int max_stack = Math.max(1, buff.get_max_stack());
				active_buffs[i].set_stack_count(Math.min(max_stack,
						active_buffs[i].get_stack_count() + 1));
			} else {
				active_buffs[i].set_stack_count(1);
			}
			active_buffs[i].set_buff(buff);
			active_buffs[i].set_remaining_turns(normalize_duration(duration));
			active_buffs[i].set_source_id(source_id);
			active_buffs[i].set_just_applied(just_applied);
			return active_buffs[i];
		}
		BattleBuff battle_buff = new BattleBuff(
				buff, normalize_duration(duration), source_id);
		battle_buff.set_just_applied(just_applied);
		BattleBuff new_buffs[] = new BattleBuff[active_buffs.length + 1];
		for (int i = 0; i < active_buffs.length; i++) {
			new_buffs[i] = active_buffs[i];
		}
		new_buffs[new_buffs.length - 1] = battle_buff;
		active_buffs = new_buffs;
		return battle_buff;
	}

	private int normalize_duration(int duration) {
		return duration < 0 ? -1 : Math.max(1, duration);
	}

	private void apply_on_apply_effects(BattleBuff battle_buff) {
		BuffEffect effects[] = battle_buff.get_buff().get_effects();
		for (int i = 0; i < effects.length; i++) {
			if (!"ON_APPLY".equals(effects[i].get_trigger_type())) {
				continue;
			}
			if ("ADD_SHIELD".equals(effects[i].get_effect_type())) {
				int value = effects[i].get_int_parameter("flat_value")
						* battle_buff.get_stack_count();
				battle_buff.set_shield_value(Math.max(
						battle_buff.get_shield_value(), value));
			}
		}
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
						&& stat_name.equals(effects[j].get_parameter("stat_name"))) {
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

	public int get_actual_speed() {
		int actual_speed = calculate_battle_stat(character.get_speed(),
				calculate_active_stat_percent("SPEED"));
		if (actual_speed < 1) {
			actual_speed = 1;
		}
		return actual_speed;
	}

	public int get_actual_attack() {
		return calculate_battle_stat(character.get_atk(),
				calculate_active_stat_percent("ATK"));
	}

	public int get_actual_magic() {
		return calculate_battle_stat(character.get_ap(),
				calculate_active_stat_percent("AP"));
	}

	public int get_actual_defense() {
		return calculate_battle_stat(character.get_def(),
				calculate_active_stat_percent("DEF"));
	}

	public int get_actual_mdef() {
		return calculate_battle_stat(character.get_mdef(),
				calculate_active_stat_percent("MDEF"));
	}

	public int get_enemy_defense_after_physical_penetration(int enemy_defense) {
		return get_enemy_defense_after_physical_penetration(enemy_defense, 0);
	}

	public int get_enemy_defense_after_physical_penetration(int enemy_defense,
			int skill_penetration_percent) {
		double percent = Math.min(100, Math.max(0,
				character.get_percent_physical_penetration()
				+ skill_penetration_percent));
		// 物理防禦先受到百分比穿透，再扣除固定物理穿透。
		int result = (int) (enemy_defense * (1 - percent / 100.0))
				- character.get_flat_physical_penetration();
		return Math.max(0, result);
	}

	public boolean roll_critical_hit() {
		return roll_critical_hit(0);
	}

	public boolean roll_critical_hit(int skill_critical_rate) {
		double rate = Math.min(100, Math.max(0,
				character.get_critical_rate() + skill_critical_rate
				+ calculate_critical_rate_bonus()));
		return Math.random() * 100 < rate;
	}

	private int calculate_critical_rate_bonus() {
		int percent = 0;
		for (int i = 0; i < active_buffs.length; i++) {
			BuffEffect effects[] = active_buffs[i].get_buff().get_effects();
			for (int j = 0; j < effects.length; j++) {
				if ("CRITICAL_RATE_BONUS".equals(effects[j].get_effect_type())) {
					percent += effects[j].get_int_parameter("percent")
							* active_buffs[i].get_stack_count();
				}
			}
		}
		return percent;
	}

	public int calculate_physical_lifesteal(int actual_damage) {
		double lifesteal = Math.max(0, character.get_physical_lifesteal());
		if ("E001".equals(character.get_profession_id())) {
			int max_hp = character.get_hp().get_actual_value();
			if (max_hp > 0) {
				double lost_rate = (max_hp - character.get_current_hp())
						/ (double) max_hp;
				if (lost_rate > 0.9) lost_rate = 0.9;
				if (lost_rate > 0) lifesteal += 20.0 * lost_rate;
			}
		}
		if (actual_damage <= 0 || lifesteal <= 0) {
			return 0;
		}
		return (int) Math.ceil(actual_damage * lifesteal / 100.0);
	}

	public int get_killing_intent_stack() {
		BattleBuff buff = find_active_buff("B015");
		return buff == null ? 0 : buff.get_stack_count();
	}

	public void add_killing_intent_stack(int value) {
		if (!"E003".equals(character.get_profession_id())) return;
		if (value <= 0) return;
		Buff buff = new Buff();
		buff.set_buff_id("B015");
		buff.set_buff_name("殺意");
		buff.set_buff_description("爆擊時獲得1層殺意，最高3層；每層使本次傷害追加10%真實傷害。");
		buff.set_stack_type("STACK");
		buff.set_max_stack(3);
		BuffEffect effect = new BuffEffect();
		effect.set_buff_effect_id("BE015");
		effect.set_buff_id("B015");
		effect.set_buff_effect_name("殺意");
		effect.set_trigger_type("PASSIVE");
		effect.set_effect_type("KILLING_INTENT");
		effect.set_parameters(new BuffEffectParameter[0]);
		buff.set_effects(new BuffEffect[] {effect});
		for (int i = 0; i < value; i++) {
			add_or_refresh_active_buff(buff, "KILLING_INTENT", -1, false);
		}
	}

	public int calculate_killing_intent_true_damage(int actual_damage) {
		if (!"E003".equals(character.get_profession_id())) return 0;
		int stack_count = get_killing_intent_stack();
		if (actual_damage <= 0 || stack_count <= 0) return 0;
		return (int) Math.ceil(actual_damage * stack_count * 0.1);
	}

	private BattleBuff find_active_buff(String buff_id) {
		for (int i = 0; i < active_buffs.length; i++) {
			if (buff_id.equals(active_buffs[i].get_buff().get_buff_id())) {
				return active_buffs[i];
			}
		}
		return null;
	}

	public int calculate_reflected_damage(int actual_damage) {
		return (int) (actual_damage * Math.max(0,
				character.get_damage_reflection()) / 100.0);
	}

	public int calculate_buff_reflected_damage(int incoming_damage) {
		if (incoming_damage <= 0) return 0;
		int percent = 0;
		for (int i = 0; i < active_buffs.length; i++) {
			if (active_buffs[i].get_shield_value() <= 0) continue;
			BuffEffect effects[] = active_buffs[i].get_buff().get_effects();
			for (int j = 0; j < effects.length; j++) {
				if ("DAMAGE_REFLECTION".equals(effects[j].get_effect_type())) {
					percent += effects[j].get_int_parameter("reflect_percent")
							* active_buffs[i].get_stack_count();
				}
			}
		}
		if (percent <= 0) return 0;
		return (int) Math.ceil(incoming_damage * percent / 100.0);
	}

	public int recover_mp_at_turn_end() {
		int max_mp = character.get_mp().get_actual_value();
		int old_mp = character.get_current_mp();
		character.set_current_mp(Math.min(max_mp,
				old_mp + Math.max(0, character.get_turn_end_mp_recovery())));
		return character.get_current_mp() - old_mp;
	}

	private int calculate_battle_stat(Stat stat, int battle_multiplier_percent) {
		double total_multiplier_percent = stat.get_multiplier_percent()
				+ battle_multiplier_percent;
		return (int) ((stat.get_base_value() + stat.get_base_bonus_value())
				* (1 + total_multiplier_percent / 100.0)
				+ stat.get_additive_value());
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

	public void add_pending_action(int percent) {
		pending_action_percent += percent;
	}

	public int consume_pending_action() {
		int value = pending_action_percent;
		pending_action_percent = 0;
		return value;
	}

	public int consume_next_attack_damage_percent() {
		int value = get_next_attack_damage_percent();
		for (int i = 0; i < active_buffs.length; i++) {
			if (has_effect(active_buffs[i], "NEXT_ATTACK_DAMAGE")) {
				active_buffs[i].set_remaining_turns(0);
			}
		}
		remove_expired_buffs();
		return value;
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

	public int finish_own_action() {
		int action_percent = consume_pending_action();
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

	private boolean has_effect(BattleBuff battle_buff, String effect_type) {
		BuffEffect effects[] = battle_buff.get_buff().get_effects();
		for (int i = 0; i < effects.length; i++) {
			if (effect_type.equals(effects[i].get_effect_type())) return true;
		}
		return false;
	}

	private void remove_expired_buffs() {
		int count = 0;
		for (int i = 0; i < active_buffs.length; i++) {
			if (!active_buffs[i].is_expired()) count++;
		}
		BattleBuff remaining[] = new BattleBuff[count];
		int index = 0;
		for (int i = 0; i < active_buffs.length; i++) {
			if (!active_buffs[i].is_expired()) {
				remaining[index] = active_buffs[i];
				index++;
			}
		}
		active_buffs = remaining;
	}

	public int get_shield() {
		int shield = 0;
		for (int i = 0; i < active_buffs.length; i++) {
			shield += active_buffs[i].get_shield_value();
		}
		return shield;
	}

	public BattleBuff[] get_active_buffs() { return active_buffs; }

	public boolean is_alive() {
		return character.get_current_hp() > 0;
	}

	public Character get_character() {
		return character;
	}

	public void set_character(Character character) {
		this.character = character;
	}

	public double get_position() {
		return position;
	}

	public void set_position(double position) {
		this.position = position;
	}
}
