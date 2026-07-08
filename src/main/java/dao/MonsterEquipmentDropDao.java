package dao;

import model.equipment.MonsterEquipmentDrop;

public interface MonsterEquipmentDropDao {

	MonsterEquipmentDrop[] select_by_monster_id(String monster_id);
}
