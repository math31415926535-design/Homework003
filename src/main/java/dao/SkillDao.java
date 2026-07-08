package dao;

import model.skill.Skill;

public interface SkillDao {

	Skill select_by_skill_id(String skill_id);

	Skill[] select_learned_by_character_id(String character_id);

	Skill[] select_equipped_by_character_id(String character_id);
}
