package dao;

import model.buff.SkillBuff;

public interface BuffDao {

	SkillBuff[] select_by_skill_id(String skill_id);
}
