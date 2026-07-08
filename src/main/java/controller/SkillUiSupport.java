package controller;

import java.awt.Font;

import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;

import model.skill.Skill;
import model.skill.SkillEffect;
import model.buff.BuffEffect;
import model.buff.SkillBuff;
import service.impl.BuffServiceImpl;
import service.impl.SkillEffectServiceImpl;

/**
 * 各遊戲頁面共用的技能顯示規則。
 */
public final class SkillUiSupport {
	private static BuffServiceImpl buff_service = new BuffServiceImpl();
	private static SkillEffectServiceImpl skill_effect_service =
			new SkillEffectServiceImpl();
	private SkillUiSupport() {
	}

	public static void configure_skill_label(JLabel label, Skill skill,
			int index, boolean numbered, int icon_size) {
		if (skill == null) {
			label.setText("尚未攜帶任何技能");
			label.setIcon(null);
			return;
		}
		String prefix = numbered ? (index + 1) + ". " : "";
		label.setText(prefix + skill.get_skill_name() + "　MP " + skill.get_mp_cost());
		label.setIcon(GameIconRegistry.skill(skill.get_skill_id(), icon_size));
		label.setIconTextGap(10);
		label.setBorder(new EmptyBorder(5, 8, 5, 8));
		label.setFont(MedievalTheme.font(Font.PLAIN, 16));
	}

	public static String create_skill_detail(Skill skill, int attack, int magic,
			Integer estimated_damage) {
		if (skill == null) {
			return "請選擇技能查看說明。";
		}
		StringBuilder out = new StringBuilder();
		out.append("【").append(skill.get_skill_name()).append("】　")
				.append(get_skill_type_name(skill.get_skill_type()))
				.append("　｜　MP 消耗 ").append(skill.get_mp_cost()).append("\n")
				.append("定位：").append(get_skill_role(skill)).append("\n");

		if ("S013".equals(skill.get_skill_id())) {
			out.append("技能效果：造成特殊物理傷害\n")
					.append("公式：100 + 已損失HP×60% + ATK×30% - 敵方DEF\n")
					.append("代價：消耗目前HP 20%，最低保留 1 HP\n");
		} else if ("PHYSICAL".equals(skill.get_skill_type())) {
			int value = skill.get_base_power()
					+ (int) (attack * skill.get_scaling_percent() / 100.0);
			out.append("技能效果：造成")
					.append(skill.get_base_power()).append("+")
					.append(format_percent(skill.get_scaling_percent()))
					.append("%ATK的物理傷害\n")
					.append("技能威力：").append(value).append("\n");
			append_estimated_damage(out, estimated_damage);
		} else if ("MAGICAL".equals(skill.get_skill_type())) {
			int value = skill.get_base_power()
					+ (int) (magic * skill.get_scaling_percent() / 100.0);
			out.append("技能效果：造成")
					.append(skill.get_base_power()).append("+")
					.append(format_percent(skill.get_scaling_percent()))
					.append("%AP的魔法傷害\n")
					.append("技能威力：").append(value).append("\n");
			append_estimated_damage(out, estimated_damage);
		} else if ("HEAL".equals(skill.get_skill_type())) {
			int value = skill.get_base_power()
					+ (int) (magic * skill.get_scaling_percent() / 100.0);
			out.append("技能效果：恢復")
					.append(skill.get_base_power()).append("+")
					.append(format_percent(skill.get_scaling_percent()))
					.append("%AP的HP\n")
					.append("恢復量：").append(value).append("\n");
		}

		out.append("說明：").append(skill.get_description());
		append_effect(out, skill);
		append_special_skill_effect(out, skill);
		return out.toString();
	}

	private static void append_estimated_damage(StringBuilder out, Integer estimated_damage) {
		if (estimated_damage != null) {
			out.append("預估傷害：")
					.append(estimated_damage.intValue()).append("\n");
		}
	}

	private static void append_effect(StringBuilder out, Skill skill) {
		SkillEffect skill_effects[] = skill_effect_service.load_by_skill_id(
				skill.get_skill_id());
		SkillBuff skill_buffs[] = buff_service.load_by_skill_id(
				skill.get_skill_id());
		if (skill_effects.length == 0 && skill_buffs.length == 0) {
			return;
		}
		out.append("\n附加效果：");
		for (int i = 0; i < skill_effects.length; i++) {
			append_skill_effect(out, skill_effects[i]);
		}
		for (int i = 0; i < skill_buffs.length; i++) {
			append_buff_effect(out, skill_buffs[i]);
		}
	}

	private static void append_special_skill_effect(StringBuilder out,
			Skill skill) {
		if ("S003".equals(skill.get_skill_id())) {
			append_special_header(out);
			out.append("\n・獲得當前已損失生命值 10% 的護盾，持續 2 回合");
		} else if ("S012".equals(skill.get_skill_id())) {
			append_special_header(out);
			out.append("\n・消耗目前 HP 10%，最低保留 1 HP");
		} else if ("S013".equals(skill.get_skill_id())) {
			append_special_header(out);
			out.append("\n・消耗目前 HP 20%，最低保留 1 HP")
					.append("\n・傷害會隨已損失生命值提高");
		}
	}

	private static void append_special_header(StringBuilder out) {
		if (out.indexOf("附加效果：") < 0) {
			out.append("\n附加效果：");
		}
	}

	private static void append_skill_effect(StringBuilder out,
			SkillEffect effect) {
		String type = effect.get_effect_type();
		if ("GAIN_ACTION".equals(type)) {
			out.append("\n・行動結束後保留 ")
					.append(effect.get_int_parameter("action_percent"))
					.append("% 行動值");
		} else if ("MULTI_HIT".equals(type)) {
			int hit_count = effect.get_int_parameter("hit_count");
			out.append("\n・連續命中 ").append(hit_count)
					.append(" 次，每段分開結算");
		} else if ("PHYSICAL_PENETRATION".equals(type)) {
			out.append("\n・此技能額外獲得 ")
					.append(effect.get_int_parameter("percent"))
					.append("% 物理穿透");
		} else if ("CRITICAL_RATE_BONUS".equals(type)) {
			int percent = effect.get_int_parameter("percent");
			if (percent >= 100) {
				out.append("\n・此技能必定爆擊");
			} else {
				out.append("\n・此技能爆擊機率 +")
						.append(percent).append("%");
			}
		} else if ("EXECUTE".equals(type)) {
			int hp_percent = effect.get_int_parameter("hp_percent_limit");
			int hp_value = effect.get_int_parameter("hp_value_limit");
			out.append("\n・目標 HP ");
			if (hp_percent > 0 && hp_value > 0) {
				out.append("不高於 ").append(hp_percent)
						.append("% 或 ").append(hp_value)
						.append(" 時，直接斬殺");
			} else if (hp_percent > 0) {
				out.append("不高於 ").append(hp_percent)
						.append("% 時，直接斬殺");
			} else {
				out.append("不高於 ").append(hp_value)
						.append(" 時，直接斬殺");
			}
		}
	}

	private static void append_buff_effect(StringBuilder out,
			SkillBuff skill_buff) {
		BuffEffect effects[] = skill_buff.get_buff().get_effects();
		for (int i = 0; i < effects.length; i++) {
			String type = effects[i].get_effect_type();
			String target = "ENEMY".equals(effects[i].get_parameter("target"))
					? "敵人 " : "";
			out.append("\n・").append(target);
			if ("ADD_SHIELD".equals(type)) {
				out.append("獲得 ")
						.append(effects[i].get_int_parameter("flat_value"))
						.append(" 點護盾");
			} else if ("STAT_MULTIPLY".equals(type)) {
				out.append(effects[i].get_parameter("stat_name")).append(" ")
						.append(signed_percent(
								effects[i].get_int_parameter("percent")));
			} else if ("ACTION_END_GAIN".equals(type)) {
				out.append("行動結束時獲得 ")
						.append(effects[i].get_int_parameter("action_percent"))
						.append("% 行動值");
			} else if ("NEXT_ATTACK_DAMAGE".equals(type)) {
				out.append("下一次攻擊傷害 ")
						.append(signed_percent(
								effects[i].get_int_parameter("percent")));
			} else if ("CRITICAL_RATE_BONUS".equals(type)) {
				out.append("爆擊機率 ")
						.append(signed_percent(
								effects[i].get_int_parameter("percent")));
			} else if ("DAMAGE_REFLECTION".equals(type)) {
				out.append("護盾存在期間反彈 ")
						.append(effects[i].get_int_parameter("reflect_percent"))
						.append("% 傷害");
			} else {
				out.append(skill_buff.get_buff().get_buff_description());
			}
			if (skill_buff.get_duration_turn() < 0) {
				out.append("，持續至成功觸發");
			} else {
				out.append("，持續 ").append(skill_buff.get_duration_turn())
						.append(" 回合");
			}
		}
	}

	private static String signed_percent(int value) {
		return (value > 0 ? "+" : "") + value + "%";
	}

	private static String get_skill_type_name(String type) {
		if ("PHYSICAL".equals(type)) return "物理攻擊";
		if ("MAGICAL".equals(type)) return "魔法攻擊";
		if ("HEAL".equals(type)) return "治療";
		if ("SUPPORT".equals(type)) return "輔助";
		return type;
	}

	private static String get_skill_role(Skill skill) {
		SkillEffect skill_effects[] = skill_effect_service.load_by_skill_id(
				skill.get_skill_id());
		SkillBuff skill_buffs[] = buff_service.load_by_skill_id(
				skill.get_skill_id());
		for (int i = 0; i < skill_buffs.length; i++) {
			BuffEffect effects[] = skill_buffs[i].get_buff().get_effects();
			for (int j = 0; j < effects.length; j++) {
				if ("ADD_SHIELD".equals(effects[j].get_effect_type())
						|| ("STAT_MULTIPLY".equals(effects[j].get_effect_type())
						&& "DEF".equals(effects[j].get_parameter("stat_name")))) {
					return "防禦／生存";
				}
				if ("STAT_MULTIPLY".equals(effects[j].get_effect_type())
						&& "ENEMY".equals(effects[j].get_parameter("target"))) {
					return "範圍壓制／控場";
				}
			}
		}
		if ("HEAL".equals(skill.get_skill_type())) {
			return "恢復／續戰";
		}
		for (int i = 0; i < skill_effects.length; i++) {
			String type = skill_effects[i].get_effect_type();
			if ("EXECUTE".equals(type)
					|| "CRITICAL_RATE_BONUS".equals(type)) {
				return "爆擊／斬殺";
			}
			if ("PHYSICAL_PENETRATION".equals(type)
					|| "MULTI_HIT".equals(type)) {
				return "穿透／連射";
			}
			if ("GAIN_ACTION".equals(type)) {
				return "高速行動／連續進攻";
			}
		}
		if ("SUPPORT".equals(skill.get_skill_type())) {
			return "能力強化";
		}
		return "傷害輸出";
	}

	private static String format_percent(double percent) {
		if (percent == Math.rint(percent)) {
			return String.valueOf((int) percent);
		}
		return String.valueOf(percent);
	}
}
