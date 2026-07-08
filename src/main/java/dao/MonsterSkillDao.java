package dao;

import model.monster.MonsterSkill;

public interface MonsterSkillDao {

	MonsterSkill[] select_by_monster_id(String monster_id);
}
