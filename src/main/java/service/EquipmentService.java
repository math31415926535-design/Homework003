package service;

import model.character.Character;
import model.equipment.CharacterEquipment;
import model.equipment.Equipment;
import model.equipment.EquipmentStat;
import model.equipment.MonsterEquipmentDrop;
import model.trait.Trait;

public interface EquipmentService {

	CharacterEquipment[] load_inventory(String character_id);

	CharacterEquipment[] load_equipped(String character_id);

	EquipmentStat[] load_stats(String equipment_id);

	Trait[] load_traits(String equipment_id);

	String[] load_profession_ids(String equipment_id);

	void apply_equipment(Character character);

	String equip(Character character, CharacterEquipment equipment, String slot);

	boolean unequip(Character character, CharacterEquipment equipment);

	String[] roll_and_add_drops(String character_id, String monster_id);

	String[] roll_and_add_drops(Character character, String monster_id);

	MonsterEquipmentDrop[] load_monster_drops(String monster_id);

	Equipment load_equipment(String equipment_id);
}
