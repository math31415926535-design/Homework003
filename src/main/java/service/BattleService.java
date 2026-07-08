package service;

import model.character.Character;
import model.monster.Monster;
import model.monster.MonsterSkill;
import model.skill.ProfessionSkill;
import model.skill.Skill;

public interface BattleService {

	int calculate_damage(Skill skill, int atk, int ap, int def);

	int calculate_heal(Skill skill, int ap);

	Skill choose_monster_skill(Skill skills[], MonsterSkill monster_skills[], int current_mp);

	Character load_character(String character_id);

	Monster load_monster(String monster_id);

	Character[] load_all_characters();

	boolean save_character_progress(Character character);

	Monster[] load_all_monsters();

	Skill[] load_character_skills(String character_id);

	Skill[] load_learned_character_skills(String character_id);

	boolean learn_character_skill(String character_id, String skill_id);

	boolean save_equipped_character_skills(String character_id, Skill skills[]);

	MonsterSkill[] load_monster_skill_settings(String monster_id);

	Skill[] load_monster_skills(MonsterSkill monster_skills[]);

	Skill load_skill(String skill_id);

	ProfessionSkill[] load_profession_skills(String profession_id, int max_level);
}
