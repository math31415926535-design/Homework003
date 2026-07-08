package service;

import model.character.Character;
import model.item.CharacterItem;
import model.item.ItemEffect;
import model.item.ItemEffectParameter;
import model.item.Item;
import model.monster.MonsterDrop;

public interface ItemService {

	Character[] load_characters();

	CharacterItem[] load_inventory(String character_id, String item_type);

	ItemEffect[] load_effects(String item_id);

	ItemEffectParameter[] load_parameters(String item_effect_id);

	String use_item(Character character, CharacterItem character_item);

	boolean apply_test_damage(Character character);

	String[] roll_and_add_drops(String character_id, String monster_id);

	String[] roll_and_add_drops(Character character, String monster_id);

	MonsterDrop[] load_monster_drops(String monster_id);

	Item load_item(String item_id);
}
