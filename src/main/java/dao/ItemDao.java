package dao;

import model.item.CharacterItem;
import model.item.Item;

public interface ItemDao {

	CharacterItem[] select_inventory(String character_id, String item_type);

	Item select_by_item_id(String item_id);

	Item[] select_all();
}
