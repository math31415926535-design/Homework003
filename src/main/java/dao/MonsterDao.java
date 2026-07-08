package dao;

import model.monster.Monster;

public interface MonsterDao {

	Monster select_by_monster_id(String monster_id);

	Monster[] select_all();
}
