package service;

import model.buff.SkillBuff;

public interface BuffService {

	SkillBuff[] load_by_skill_id(String skill_id);
}
