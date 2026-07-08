package service;

import model.skill.SkillEffect;

public interface SkillEffectService {

	SkillEffect[] load_by_skill_id(String skill_id);
}
