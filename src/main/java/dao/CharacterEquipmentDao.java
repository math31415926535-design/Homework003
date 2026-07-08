package dao;

import model.equipment.CharacterEquipment;

public interface CharacterEquipmentDao {

	CharacterEquipment[] select_inventory(String character_id);

	CharacterEquipment[] select_equipped(String character_id);

	boolean equip(int character_equipment_id, String character_id, String slot);

	boolean unequip(int character_equipment_id, String character_id);

	boolean insert_equipment(String character_id, String equipment_id);
}
