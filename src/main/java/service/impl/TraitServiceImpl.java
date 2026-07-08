package service.impl;

import dao.impl.TraitDaoImpl;
import model.battle.BattleMonster;
import model.character.Character;
import model.character.Stat;
import model.trait.Trait;
import model.trait.TraitParameter;
import service.TraitService;

public class TraitServiceImpl implements TraitService {

	private TraitDaoImpl trait_dao = new TraitDaoImpl();

	@Override
	public Trait[] load_profession_traits(String profession_id) {
		return trait_dao.select_by_profession_id(profession_id);
	}

	@Override
	public Trait[] load_race_traits(String race_id) {
		return trait_dao.select_by_race_id(race_id);
	}

	@Override
	public Trait[] load_monster_traits(String monster_id) {
		return trait_dao.select_by_monster_id(monster_id);
	}

	@Override
	public String load_race_name(String race_id) {
		return trait_dao.select_race_name(race_id);
	}

	@Override
	public void apply_character_traits(Character character) {
		if (character == null) {
			return;
		}
		boolean hp_was_full = character.get_current_hp()
				== character.get_hp().get_actual_value();
		boolean mp_was_full = character.get_current_mp()
				== character.get_mp().get_actual_value();
		reset_character_modifiers(character);
		character.set_trait_skill_slot_count(0);
		Trait traits[] = load_profession_traits(character.get_profession_id());
		for (int i = 0; i < traits.length; i++) {
			apply_character_trait(character, traits[i]);
		}
		character.recalculate_stats();
		for (int i = 0; i < traits.length; i++) {
			if ("AP_TO_MP".equals(traits[i].get_effect_type())) {
				double percent = get_parameter(traits[i].get_trait_id(), "conversion_percent");
				character.get_mp().set_additive_value(character.get_mp().get_additive_value()
						+ (int) (character.get_ap().get_actual_value() * percent / 100.0));
			}
		}
		character.recalculate_stats();
		if (hp_was_full) {
			character.set_current_hp(character.get_hp().get_actual_value());
		}
		if (mp_was_full) {
			character.set_current_mp(character.get_mp().get_actual_value());
		}
	}

	@Override
	public void apply_monster_traits(BattleMonster battle_monster) {
		if (battle_monster == null || battle_monster.get_monster() == null) {
			return;
		}
		reset_monster_modifiers(battle_monster);
		Trait race_traits[] = load_race_traits(
				battle_monster.get_monster().get_race_id());
		Trait monster_traits[] = load_monster_traits(
				battle_monster.get_monster().get_monster_id());
		for (int i = 0; i < race_traits.length; i++) {
			apply_monster_trait(battle_monster, race_traits[i]);
		}
		for (int i = 0; i < monster_traits.length; i++) {
			apply_monster_trait(battle_monster, monster_traits[i]);
		}
		recalculate_monster(battle_monster);
		battle_monster.fill_current_status();
	}

	private void apply_character_trait(Character character, Trait trait) {
		String effect = trait.get_effect_type();
		double percent = get_parameter(trait.get_trait_id(), "increase_percent");
		if ("ADD_HP_PERCENT".equals(effect)) {
			add_percent(character.get_hp(), percent);
		} else if ("ADD_ATK_PERCENT".equals(effect)) {
			add_percent(character.get_atk(), percent);
		} else if ("ADD_AP_PERCENT".equals(effect)) {
			add_percent(character.get_ap(), percent);
		} else if ("ADD_DEF_PERCENT".equals(effect)) {
			add_percent(character.get_def(), percent);
		} else if ("ADD_MDEF_PERCENT".equals(effect)) {
			add_percent(character.get_mdef(), percent);
		} else if ("ADD_SPEED_PERCENT".equals(effect)) {
			add_percent(character.get_speed(), percent);
		} else if ("ADD_SKILL_SLOT".equals(effect)) {
			character.set_trait_skill_slot_count(
					(int) get_parameter(trait.get_trait_id(), "slot_count"));
		} else if ("ADD_CRITICAL_RATE".equals(effect)) {
			character.set_critical_rate(character.get_critical_rate()
					+ get_parameter(trait.get_trait_id(), "critical_rate"));
		} else if ("ADD_PHYSICAL_PENETRATION_PERCENT".equals(effect)) {
			character.set_percent_physical_penetration(
					character.get_percent_physical_penetration()
					+ get_parameter(trait.get_trait_id(), "penetration_percent"));
			character.set_critical_rate(character.get_critical_rate()
					+ get_parameter(trait.get_trait_id(), "critical_rate"));
		}
	}

	private void apply_monster_trait(BattleMonster monster, Trait trait) {
		String effect = trait.get_effect_type();
		double percent = get_parameter(trait.get_trait_id(), "increase_percent");
		if ("ADD_HP_PERCENT".equals(effect)) {
			add_percent(monster.get_hp(), percent);
		} else if ("ADD_ATK_PERCENT".equals(effect)) {
			add_percent(monster.get_atk(), percent);
		} else if ("ADD_AP_PERCENT".equals(effect)) {
			add_percent(monster.get_ap(), percent);
		} else if ("ADD_DEF_PERCENT".equals(effect)) {
			add_percent(monster.get_def(), percent);
		} else if ("ADD_MDEF_PERCENT".equals(effect)) {
			add_percent(monster.get_mdef(), percent);
		} else if ("ADD_SPEED_PERCENT".equals(effect)) {
			add_percent(monster.get_speed(), percent);
		}
	}

	private void add_percent(Stat stat, double percent) {
		stat.set_multiplier_percent(stat.get_multiplier_percent() + percent);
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

	private void reset_character_modifiers(Character character) {
		character.get_hp().reset_modifier();
		character.get_mp().reset_modifier();
		character.get_atk().reset_modifier();
		character.get_ap().reset_modifier();
		character.get_def().reset_modifier();
		character.get_mdef().reset_modifier();
		character.get_speed().reset_modifier();
		character.set_flat_physical_penetration(0);
		character.set_percent_physical_penetration(0);
		character.set_critical_rate(0);
	}

	private void reset_monster_modifiers(BattleMonster monster) {
		monster.get_hp().reset_modifier();
		monster.get_mp().reset_modifier();
		monster.get_atk().reset_modifier();
		monster.get_ap().reset_modifier();
		monster.get_def().reset_modifier();
		monster.get_mdef().reset_modifier();
		monster.get_speed().reset_modifier();
	}

	private void recalculate_monster(BattleMonster monster) {
		monster.get_hp().calculate_actual_value();
		monster.get_mp().calculate_actual_value();
		monster.get_atk().calculate_actual_value();
		monster.get_ap().calculate_actual_value();
		monster.get_def().calculate_actual_value();
		monster.get_mdef().calculate_actual_value();
		monster.get_speed().calculate_actual_value();
	}

	@Override
	public String format_traits(Trait traits[]) {
		if (traits == null || traits.length == 0) {
			return "無";
		}
		String out = "";
		for (int i = 0; i < traits.length; i++) {
			if (i > 0) {
				out += "\n";
			}
			out += "【" + traits[i].get_trait_name() + "】"
					+ traits[i].get_description();
		}
		return out;
	}
}
