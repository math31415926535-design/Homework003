package service.impl;

import dao.impl.CharacterEquipmentDaoImpl;
import dao.impl.EquipmentDaoImpl;
import dao.impl.MonsterEquipmentDropDaoImpl;
import dao.impl.TraitDaoImpl;
import model.character.Character;
import model.character.Stat;
import model.equipment.CharacterEquipment;
import model.equipment.Equipment;
import model.equipment.EquipmentStat;
import model.equipment.MonsterEquipmentDrop;
import model.trait.Trait;
import model.trait.TraitParameter;
import service.EquipmentService;

public class EquipmentServiceImpl implements EquipmentService {

	private CharacterEquipmentDaoImpl character_equipment_dao =
			new CharacterEquipmentDaoImpl();
	private EquipmentDaoImpl equipment_dao = new EquipmentDaoImpl();
	private MonsterEquipmentDropDaoImpl drop_dao = new MonsterEquipmentDropDaoImpl();
	private TraitDaoImpl trait_dao = new TraitDaoImpl();

	@Override
	public CharacterEquipment[] load_inventory(String character_id) {
		return character_equipment_dao.select_inventory(character_id);
	}

	@Override
	public CharacterEquipment[] load_equipped(String character_id) {
		return character_equipment_dao.select_equipped(character_id);
	}

	@Override
	public EquipmentStat[] load_stats(String equipment_id) {
		return equipment_dao.select_stats(equipment_id);
	}

	@Override
	public Trait[] load_traits(String equipment_id) {
		return equipment_dao.select_traits(equipment_id);
	}

	@Override
	public String[] load_profession_ids(String equipment_id) {
		return equipment_dao.select_profession_ids(equipment_id);
	}

	@Override
	public void apply_equipment(Character character) {
		if (character == null) return;
		character.set_flat_physical_penetration(0);
		character.set_percent_physical_penetration(0);
		character.set_critical_rate(0);
		character.set_physical_lifesteal(0);
		character.set_damage_reflection(0);
		character.set_turn_end_mp_recovery(0);
		character.set_battle_end_recover_percent(0);
		character.set_battle_start_action_percent(0);
		character.set_loot_drop_bonus_percent(0);
		character.set_gold_reward_bonus_percent(0);
		character.set_experience_reward_bonus_percent(0);
		apply_profession_extra_attributes(character);

		CharacterEquipment equipped[] = load_equipped(character.get_character_id());
		for (int i = 0; i < equipped.length; i++) {
			apply_stats(character, equipped[i].get_equipment(),
					load_stats(equipped[i].get_equipment_id()));
			apply_traits(character, load_traits(equipped[i].get_equipment_id()));
		}
		character.recalculate_stats();
		character.set_current_hp(Math.min(
				character.get_current_hp(), character.get_hp().get_actual_value()));
		character.set_current_mp(Math.min(
				character.get_current_mp(), character.get_mp().get_actual_value()));
	}

	private void apply_profession_extra_attributes(Character character) {
		if ("E003".equals(character.get_profession_id())) {
			character.set_critical_rate(character.get_critical_rate() + 25);
		} else if ("E005".equals(character.get_profession_id())) {
			character.set_percent_physical_penetration(
					character.get_percent_physical_penetration() + 10);
			character.set_critical_rate(character.get_critical_rate() + 10);
		}
	}

	private void apply_stats(Character character, Equipment equipment,
			EquipmentStat stats[]) {
		for (int i = 0; i < stats.length; i++) {
			String type = stats[i].get_stat_type();
			String modifier = stats[i].get_modifier_type();
			double value = stats[i].get_modifier_value();
			Stat stat = get_basic_stat(character, type);
			if (stat != null) {
				if ("MULTIPLIER".equals(modifier)) {
					stat.set_multiplier_percent(stat.get_multiplier_percent() + value);
				} else if ("ATK".equals(type)
						&& "WEAPON".equals(equipment.get_equipment_type())) {
					// 武器 ATK 先加入人物基礎 ATK，再參與攻擊倍率計算。
					stat.set_base_bonus_value(
							stat.get_base_bonus_value() + (int) value);
				} else {
					stat.set_additive_value(stat.get_additive_value() + (int) value);
				}
			} else if ("PHYSICAL_PENETRATION".equals(type)) {
				if ("PERCENT".equals(modifier)) {
					character.set_percent_physical_penetration(
							character.get_percent_physical_penetration() + value);
				} else {
					character.set_flat_physical_penetration(
							character.get_flat_physical_penetration() + (int) value);
				}
			} else if ("CRITICAL_RATE".equals(type)) {
				character.set_critical_rate(character.get_critical_rate() + value);
			} else if ("PHYSICAL_LIFESTEAL".equals(type)) {
				character.set_physical_lifesteal(
						character.get_physical_lifesteal() + value);
			}
		}
	}

	private Stat get_basic_stat(Character character, String type) {
		if ("HP".equals(type)) return character.get_hp();
		if ("MP".equals(type)) return character.get_mp();
		if ("ATK".equals(type)) return character.get_atk();
		if ("AP".equals(type)) return character.get_ap();
		if ("DEF".equals(type)) return character.get_def();
		if ("MDEF".equals(type)) return character.get_mdef();
		if ("SPEED".equals(type)) return character.get_speed();
		return null;
	}

	private void apply_traits(Character character, Trait traits[]) {
		for (int i = 0; i < traits.length; i++) {
			if ("DAMAGE_REFLECTION".equals(traits[i].get_effect_type())) {
				character.set_damage_reflection(character.get_damage_reflection()
						+ get_parameter(traits[i].get_trait_id(), "reflect_percent"));
			} else if ("TURN_END_MP_RECOVERY".equals(traits[i].get_effect_type())) {
				character.set_turn_end_mp_recovery(character.get_turn_end_mp_recovery()
						+ (int) get_parameter(traits[i].get_trait_id(), "recovery_value"));
			} else if ("BATTLE_END_RECOVER".equals(
					traits[i].get_effect_type())) {
				character.set_battle_end_recover_percent(
						character.get_battle_end_recover_percent()
						+ (int) get_parameter(
								traits[i].get_trait_id(), "recover_percent"));
			} else if ("BATTLE_START_ACTION".equals(
					traits[i].get_effect_type())) {
				character.set_battle_start_action_percent(
						character.get_battle_start_action_percent()
						+ (int) get_parameter(
								traits[i].get_trait_id(), "action_percent"));
			} else if ("LOOT_DROP_BONUS".equals(
					traits[i].get_effect_type())) {
				character.set_loot_drop_bonus_percent(
						character.get_loot_drop_bonus_percent()
						+ (int) get_parameter(
								traits[i].get_trait_id(), "bonus_percent"));
			} else if ("GOLD_REWARD_BONUS".equals(
					traits[i].get_effect_type())) {
				character.set_gold_reward_bonus_percent(
						character.get_gold_reward_bonus_percent()
						+ (int) get_parameter(
								traits[i].get_trait_id(), "bonus_percent"));
			} else if ("EXPERIENCE_REWARD_BONUS".equals(
					traits[i].get_effect_type())) {
				character.set_experience_reward_bonus_percent(
						character.get_experience_reward_bonus_percent()
						+ (int) get_parameter(
								traits[i].get_trait_id(), "bonus_percent"));
			}
		}
	}

	private double get_parameter(String trait_id, String parameter_name) {
		TraitParameter parameters[] = trait_dao.select_parameters(trait_id);
		for (int i = 0; i < parameters.length; i++) {
			if (parameter_name.equals(parameters[i].get_parameter_name())) {
				return Double.parseDouble(parameters[i].get_parameter_value());
			}
		}
		return 0;
	}

	@Override
	public String equip(Character character, CharacterEquipment character_equipment,
			String slot) {
		if (character == null || character_equipment == null
				|| character_equipment.get_equipment() == null) {
			return "無法讀取這件裝備。";
		}
		Equipment equipment = character_equipment.get_equipment();
		if (character.get_level() < equipment.get_required_level()) {
			return "角色等級不足，需要 Lv" + equipment.get_required_level() + "。";
		}
		if (!equipment_dao.profession_can_equip(
				equipment.get_equipment_id(), character.get_profession_id())) {
			return "目前職業不能使用這件裝備。";
		}
		if (!slot_matches(equipment.get_equipment_type(), slot)) {
			return "這件裝備不能穿戴在選擇的部位。";
		}
		if (!character_equipment_dao.equip(character_equipment.get_id(),
				character.get_character_id(), slot)) {
			return "裝備穿戴失敗，請確認資料庫連線。";
		}
		return "已將「" + equipment.get_equipment_name() + "」穿戴至"
				+ slot_name(slot) + "。";
	}

	@Override
	public boolean unequip(Character character, CharacterEquipment equipment) {
		return character != null && equipment != null
				&& character_equipment_dao.unequip(
						equipment.get_id(), character.get_character_id());
	}

	private boolean slot_matches(String equipment_type, String slot) {
		if ("ACCESSORY".equals(equipment_type)) {
			return "ACCESSORY_1".equals(slot) || "ACCESSORY_2".equals(slot);
		}
		return equipment_type != null && equipment_type.equals(slot);
	}

	private String slot_name(String slot) {
		if ("WEAPON".equals(slot)) return "武器";
		if ("OFF_HAND".equals(slot)) return "副手";
		if ("ARMOR".equals(slot)) return "護甲";
		if ("SHOES".equals(slot)) return "鞋子";
		if ("ACCESSORY_1".equals(slot)) return "飾品一";
		if ("ACCESSORY_2".equals(slot)) return "飾品二";
		return slot;
	}

	@Override
	public String[] roll_and_add_drops(String character_id, String monster_id) {
		return roll_and_add_drops(character_id, monster_id, 0);
	}

	@Override
	public String[] roll_and_add_drops(Character character, String monster_id) {
		if (character == null) return new String[0];
		return roll_and_add_drops(character.get_character_id(), monster_id,
				character.get_loot_drop_bonus_percent());
	}

	private String[] roll_and_add_drops(String character_id,
			String monster_id, int bonus_percent) {
		MonsterEquipmentDrop drops[] = drop_dao.select_by_monster_id(monster_id);
		double total_rate = 0;
		for (int i = 0; i < drops.length; i++) {
			total_rate += effective_rate(
					drops[i].get_drop_rate(), bonus_percent);
		}
		if (total_rate <= 0) return new String[0];
		int drop_count = (int) (total_rate / 100.0);
		double remainder = total_rate - drop_count * 100.0;
		if (Math.random() * 100 < remainder) drop_count++;
		String messages[] = new String[drop_count];
		int actual_count = 0;
		for (int i = 0; i < drop_count; i++) {
			MonsterEquipmentDrop selected = select_drop(
					drops, total_rate, bonus_percent);
			if (selected == null) continue;
			if (!character_equipment_dao.insert_equipment(character_id,
					selected.get_equipment_id())) continue;
			Equipment equipment = equipment_dao.select_by_equipment_id(
					selected.get_equipment_id());
			messages[actual_count] = "獲得裝備「" + (equipment == null
					? selected.get_equipment_id()
					: equipment.get_equipment_name()) + "」。";
			actual_count++;
		}
		String result[] = new String[actual_count];
		for (int i = 0; i < actual_count; i++) result[i] = messages[i];
		return result;
	}

	private MonsterEquipmentDrop select_drop(MonsterEquipmentDrop drops[],
			double total_rate, int bonus_percent) {
		double roll = Math.random() * total_rate;
		double accumulated_rate = 0;
		for (int i = 0; i < drops.length; i++) {
			accumulated_rate += effective_rate(
					drops[i].get_drop_rate(), bonus_percent);
			if (roll < accumulated_rate) return drops[i];
		}
		return drops.length == 0 ? null : drops[drops.length - 1];
	}

	private double effective_rate(double base_rate, int bonus_percent) {
		return base_rate * (100.0 + bonus_percent) / 100.0;
	}

	@Override
	public MonsterEquipmentDrop[] load_monster_drops(String monster_id) {
		return drop_dao.select_by_monster_id(monster_id);
	}

	@Override
	public Equipment load_equipment(String equipment_id) {
		return equipment_dao.select_by_equipment_id(equipment_id);
	}
}
