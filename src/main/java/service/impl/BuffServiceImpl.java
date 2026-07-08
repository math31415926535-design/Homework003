package service.impl;

import dao.impl.BuffDaoImpl;
import model.buff.SkillBuff;
import service.BuffService;

public class BuffServiceImpl implements BuffService {

	private BuffDaoImpl buff_dao = new BuffDaoImpl();

	@Override
	public SkillBuff[] load_by_skill_id(String skill_id) {
		return buff_dao.select_by_skill_id(skill_id);
	}
}
