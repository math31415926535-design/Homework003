package dao;

import model.skill.ProfessionSkill;

public interface ProfessionSkillDao {

	ProfessionSkill[] select_by_profession_id_and_max_level(String profession_id, int max_level);
}
