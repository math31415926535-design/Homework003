package model.skill;

/**
 * 集中管理複合技能效果，讓資料庫中的技能數值與戰鬥規則分離。
 */
public final class SkillEffectRegistry {

	private SkillEffectRegistry() {
	}

	public static SkillBattleEffect get(String skill_id) {
		SkillBattleEffect effect = new SkillBattleEffect();
		if ("S004".equals(skill_id)) return effect.immediate_action(10);
		// 刺客：利用爆擊與殘血斬殺製造高風險爆發。
		if ("S006".equals(skill_id)) return effect.hit_count(2).immediate_action(10);
		if ("S007".equals(skill_id)) return effect.critical_rate(40).immediate_action(20);
		if ("S016".equals(skill_id)) return effect.critical_rate(100);
		if ("S017".equals(skill_id)) return effect.execute(30, 100);
		// 遊俠：以破甲箭、連射與獵鷹標記安排下一次攻擊。
		if ("S022".equals(skill_id)) return effect.physical_penetration(30);
		if ("S023".equals(skill_id)) return effect.hit_count(3).immediate_action(15);
		if ("S024".equals(skill_id)) return effect.next_attack_damage(25);

		// 首領技能卷軸取得的全職業通用技能。
		if ("S040".equals(skill_id)) return effect.immediate_action(50);
		return effect;
	}
}
