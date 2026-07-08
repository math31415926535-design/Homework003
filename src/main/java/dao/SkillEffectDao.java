package dao;

import model.skill.SkillEffect;

public interface SkillEffectDao {

	SkillEffect[] select_by_skill_id(String skill_id);
}
