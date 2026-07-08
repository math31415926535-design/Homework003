package controller;

import model.skill.SkillEffect;

/**
 * 技能即時效果的讀取工具。
 * 目前先集中處理常用參數，避免 BattleTestUi 到處重複尋找 Effect。
 */
public class SkillEffectHelper {

	public static int get_effect_int(SkillEffect effects[], String effect_type,
			String parameter_name) {
		for (int i = 0; i < effects.length; i++) {
			if (effect_type.equals(effects[i].get_effect_type())) {
				return effects[i].get_int_parameter(parameter_name);
			}
		}
		return 0;
	}

	public static int get_hit_count(SkillEffect effects[]) {
		for (int i = 0; i < effects.length; i++) {
			if ("MULTI_HIT".equals(effects[i].get_effect_type())) {
				int hit_count = effects[i].get_int_parameter("hit_count");
				return hit_count < 1 ? 1 : hit_count;
			}
		}
		return 1;
	}

	public static int get_hit_percent(SkillEffect effects[], int hit_index) {
		for (int i = 0; i < effects.length; i++) {
			if ("MULTI_HIT".equals(effects[i].get_effect_type())) {
				String name = "hit_percent_" + (hit_index + 1);
				int value = effects[i].get_int_parameter(name);
				return value <= 0 ? 100 : value;
			}
		}
		return 100;
	}

	public static int get_total_hit_percent(SkillEffect effects[]) {
		int hit_count = get_hit_count(effects);
		int total = 0;
		for (int i = 0; i < hit_count; i++) {
			total += get_hit_percent(effects, i);
		}
		return total <= 0 ? 100 : total;
	}
}
