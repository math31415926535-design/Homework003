package model.skill;

/**
 * 技能在基礎傷害／治療之外附加的戰鬥效果。
 */
public class SkillBattleEffect {

	private int shield;
	private int shield_turns;
	private int speed_percent;
	private int speed_turns;
	private int attack_percent;
	private int attack_turns;
	private int magic_percent;
	private int magic_turns;
	private int defense_percent;
	private int defense_turns;
	private int immediate_action_percent;
	private int action_end_percent;
	private int action_end_turns;
	private int hit_count = 1;
	private int physical_penetration_percent;
	private int critical_rate_bonus;
	private int execute_hp_percent;
	private int execute_damage_percent;
	private int next_attack_damage_percent;
	private int enemy_speed_reduction_percent;
	private int enemy_speed_reduction_turns;

	public int get_shield() { return shield; }
	public SkillBattleEffect shield(int value, int turns) {
		shield = value; shield_turns = turns; return this;
	}
	public int get_shield_turns() { return shield_turns; }
	public int get_speed_percent() { return speed_percent; }
	public SkillBattleEffect speed(int percent, int turns) {
		speed_percent = percent; speed_turns = turns; return this;
	}
	public int get_speed_turns() { return speed_turns; }
	public int get_attack_percent() { return attack_percent; }
	public SkillBattleEffect attack(int percent, int turns) {
		attack_percent = percent; attack_turns = turns; return this;
	}
	public int get_attack_turns() { return attack_turns; }
	public int get_magic_percent() { return magic_percent; }
	public SkillBattleEffect magic(int percent, int turns) {
		magic_percent = percent; magic_turns = turns; return this;
	}
	public int get_magic_turns() { return magic_turns; }
	public int get_defense_percent() { return defense_percent; }
	public SkillBattleEffect defense(int percent, int turns) {
		defense_percent = percent; defense_turns = turns; return this;
	}
	public int get_defense_turns() { return defense_turns; }
	public int get_immediate_action_percent() { return immediate_action_percent; }
	public SkillBattleEffect immediate_action(int percent) {
		immediate_action_percent = percent; return this;
	}
	public int get_action_end_percent() { return action_end_percent; }
	public SkillBattleEffect action_end(int percent, int turns) {
		action_end_percent = percent; action_end_turns = turns; return this;
	}
	public int get_action_end_turns() { return action_end_turns; }
	public int get_hit_count() { return hit_count; }
	public SkillBattleEffect hit_count(int count) {
		hit_count = Math.max(1, count); return this;
	}
	public int get_physical_penetration_percent() {
		return physical_penetration_percent;
	}
	public SkillBattleEffect physical_penetration(int percent) {
		physical_penetration_percent = percent; return this;
	}
	public int get_critical_rate_bonus() { return critical_rate_bonus; }
	public SkillBattleEffect critical_rate(int percent) {
		critical_rate_bonus = percent; return this;
	}
	public int get_execute_hp_percent() { return execute_hp_percent; }
	public int get_execute_damage_percent() { return execute_damage_percent; }
	public SkillBattleEffect execute(int hp_percent, int damage_percent) {
		execute_hp_percent = hp_percent;
		execute_damage_percent = damage_percent;
		return this;
	}
	public int get_next_attack_damage_percent() {
		return next_attack_damage_percent;
	}
	public SkillBattleEffect next_attack_damage(int percent) {
		next_attack_damage_percent = percent; return this;
	}
	public int get_enemy_speed_reduction_percent() {
		return enemy_speed_reduction_percent;
	}
	public int get_enemy_speed_reduction_turns() {
		return enemy_speed_reduction_turns;
	}
	public SkillBattleEffect enemy_speed_reduction(int percent, int turns) {
		enemy_speed_reduction_percent = percent;
		enemy_speed_reduction_turns = turns;
		return this;
	}

	public boolean has_effect() {
		return shield > 0 || speed_percent != 0 || attack_percent != 0 || magic_percent != 0
				|| defense_percent != 0 || immediate_action_percent > 0
				|| action_end_percent > 0 || hit_count > 1
				|| physical_penetration_percent > 0 || critical_rate_bonus > 0
				|| execute_hp_percent > 0 || next_attack_damage_percent > 0
				|| enemy_speed_reduction_percent > 0;
	}
}
