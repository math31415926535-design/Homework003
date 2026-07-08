package service.impl;

import dao.impl.CharacterDaoImpl;
import dao.impl.CharacterSkillDaoImpl;
import dao.impl.MonsterDaoImpl;
import dao.impl.MonsterSkillDaoImpl;
import dao.impl.ProfessionSkillDaoImpl;
import dao.impl.SkillDaoImpl;
import model.character.Character;
import model.monster.Monster;
import model.monster.MonsterSkill;
import model.skill.ProfessionSkill;
import model.skill.Skill;
import service.BattleService;

public class BattleServiceImpl implements BattleService {

	private CharacterDaoImpl character_dao = new CharacterDaoImpl();
	private CharacterSkillDaoImpl character_skill_dao = new CharacterSkillDaoImpl();
	private MonsterDaoImpl monster_dao = new MonsterDaoImpl();
	private SkillDaoImpl skill_dao = new SkillDaoImpl();
	private MonsterSkillDaoImpl monster_skill_dao = new MonsterSkillDaoImpl();
	private ProfessionSkillDaoImpl profession_skill_dao = new ProfessionSkillDaoImpl();
	private TraitServiceImpl trait_service = new TraitServiceImpl();
	private EquipmentServiceImpl equipment_service = new EquipmentServiceImpl();

	@Override
	public int calculate_damage(Skill skill, int atk, int ap, int def) {
		int attack_value = atk;
		if ("MAGICAL".equals(skill.get_skill_type())) {
			attack_value = ap;
		}

		double value = skill.get_base_power()
				+ attack_value * skill.get_scaling_percent() / 100.0;
		if ("MAGICAL".equals(skill.get_skill_type())) {
			double reduce_percent = Math.min(95, Math.max(0, def));
			value = value * (100.0 - reduce_percent) / 100.0;
		} else {
			value = value - def;
		}
		int damage = (int) value;
		if (damage < 1) {
			damage = 1;
		}
		return damage;
	}

	@Override
	public int calculate_heal(Skill skill, int ap) {
		double value = skill.get_base_power() + ap * skill.get_scaling_percent() / 100.0;
		int heal = (int) value;
		if (heal < 1) {
			heal = 1;
		}
		return heal;
	}

	@Override
	public Skill choose_monster_skill(Skill skills[], MonsterSkill monster_skills[], int current_mp) {
		int total_weight = 0;
		for (int i = 0; i < skills.length; i++) {
			if (skills[i].get_mp_cost() <= current_mp) {
				total_weight += monster_skills[i].get_use_weight();
			}
		}

		if (total_weight <= 0) {
			return skills[0];
		}

		int random_number = (int) (Math.random() * total_weight);
		int current_weight = 0;
		for (int i = 0; i < skills.length; i++) {
			if (skills[i].get_mp_cost() <= current_mp) {
				current_weight += monster_skills[i].get_use_weight();
				if (random_number < current_weight) {
					return skills[i];
				}
			}
		}
		return skills[0];
	}

	@Override
	public Character load_character(String character_id) {
		Character character = character_dao.select_by_character_id(character_id);
		trait_service.apply_character_traits(character);
		equipment_service.apply_equipment(character);
		return character;
	}

	@Override
	public Monster load_monster(String monster_id) {
		return monster_dao.select_by_monster_id(monster_id);
	}

	@Override
	public Character[] load_all_characters() {
		Character characters[] = character_dao.select_all();
		for (int i = 0; i < characters.length; i++) {
			trait_service.apply_character_traits(characters[i]);
			equipment_service.apply_equipment(characters[i]);
		}
		return characters;
	}

	@Override
	public boolean save_character_progress(Character character) {
		return character_dao.update_progress(character);
	}

	@Override
	public Monster[] load_all_monsters() {
		return monster_dao.select_all();
	}

	@Override
	public Skill[] load_character_skills(String character_id) {
		Skill equipped_skills[] = skill_dao.select_equipped_by_character_id(character_id);
		Skill learned_skills[] = skill_dao.select_learned_by_character_id(character_id);
		return order_skills(equipped_skills, learned_skills);
	}

	@Override
	public Skill[] load_learned_character_skills(String character_id) {
		return skill_dao.select_learned_by_character_id(character_id);
	}

	@Override
	public boolean learn_character_skill(String character_id, String skill_id) {
		return character_skill_dao.insert_learned_skill(character_id, skill_id);
	}

	@Override
	public boolean save_equipped_character_skills(String character_id, Skill skills[]) {
		for (int i = 0; i < skills.length; i++) {
			character_skill_dao.insert_learned_skill(
					character_id, skills[i].get_skill_id());
		}
		Skill learned_skills[] = skill_dao.select_learned_by_character_id(character_id);
		Skill ordered_skills[] = order_skills(skills, learned_skills);
		String skill_ids[] = new String[ordered_skills.length];
		for (int i = 0; i < ordered_skills.length; i++) {
			skill_ids[i] = ordered_skills[i].get_skill_id();
		}
		return character_skill_dao.update_equipped_skills(character_id, skill_ids);
	}

	private Skill[] order_skills(Skill skills[], Skill reference_skills[]) {
		Skill ordered_skills[] = new Skill[skills.length];
		for (int i = 0; i < skills.length; i++) {
			ordered_skills[i] = skills[i];
		}
		for (int i = 1; i < ordered_skills.length; i++) {
			Skill current = ordered_skills[i];
			int current_order = find_skill_order(current, reference_skills);
			int position = i;
			while (position > 0
					&& find_skill_order(ordered_skills[position - 1], reference_skills)
							> current_order) {
				ordered_skills[position] = ordered_skills[position - 1];
				position--;
			}
			ordered_skills[position] = current;
		}
		return ordered_skills;
	}

	private int find_skill_order(Skill skill, Skill reference_skills[]) {
		for (int i = 0; i < reference_skills.length; i++) {
			if (reference_skills[i].get_skill_id().equals(skill.get_skill_id())) {
				return i;
			}
		}
		return Integer.MAX_VALUE;
	}

	@Override
	public MonsterSkill[] load_monster_skill_settings(String monster_id) {
		return monster_skill_dao.select_by_monster_id(monster_id);
	}

	@Override
	public Skill[] load_monster_skills(MonsterSkill monster_skills[]) {
		Skill skills[] = new Skill[monster_skills.length];
		for (int i = 0; i < monster_skills.length; i++) {
			skills[i] = skill_dao.select_by_skill_id(monster_skills[i].get_skill_id());
		}
		return skills;
	}

	@Override
	public Skill load_skill(String skill_id) {
		return skill_dao.select_by_skill_id(skill_id);
	}

	@Override
	public ProfessionSkill[] load_profession_skills(String profession_id, int max_level) {
		return profession_skill_dao.select_by_profession_id_and_max_level(profession_id, max_level);
	}
}
