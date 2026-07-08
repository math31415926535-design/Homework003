package service.impl;

import dao.impl.SkillEffectDaoImpl;
import model.skill.SkillEffect;
import service.SkillEffectService;

public class SkillEffectServiceImpl implements SkillEffectService {

	private SkillEffectDaoImpl skill_effect_dao = new SkillEffectDaoImpl();

	@Override
	public SkillEffect[] load_by_skill_id(String skill_id) {
		return skill_effect_dao.select_by_skill_id(skill_id);
	}
}
