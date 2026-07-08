package dao;

import model.monster.MonsterDrop;

public interface MonsterDropDao {

	MonsterDrop[] select_by_monster_id(String monster_id);
}
