package dao;

import model.equipment.Equipment;
import model.equipment.EquipmentStat;
import model.trait.Trait;

public interface EquipmentDao {

	Equipment select_by_equipment_id(String equipment_id);

	EquipmentStat[] select_stats(String equipment_id);

	Trait[] select_traits(String equipment_id);

	boolean profession_can_equip(String equipment_id, String profession_id);

	String[] select_profession_ids(String equipment_id);
}
