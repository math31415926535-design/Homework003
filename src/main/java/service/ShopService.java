package service;

import model.character.Character;
import model.equipment.CharacterEquipment;
import model.item.CharacterItem;
import model.shop.Shop;
import model.shop.ShopBuyback;
import model.shop.ShopEquipment;
import model.shop.ShopItem;

public interface ShopService {

	Shop load_shop(String shop_id);
	ShopItem[] load_items(String shop_id, String character_id);
	ShopEquipment[] load_equipments(String shop_id, String character_id);
	CharacterItem[] load_sellable_items(String character_id);
	CharacterEquipment[] load_sellable_equipments(String character_id);
	ShopBuyback[] load_buybacks(String character_id);
	Character load_character(String character_id);
	String buy_item(String character_id, int shop_item_id);
	String buy_equipment(String character_id, int shop_equipment_id);
	String sell_item(String character_id, int character_item_id);
	String sell_equipment(String character_id, int character_equipment_id);
	String buy_back(String character_id, int buyback_id);
}
