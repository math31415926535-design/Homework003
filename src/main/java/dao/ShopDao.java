package dao;

import model.equipment.CharacterEquipment;
import model.item.CharacterItem;
import model.shop.Shop;
import model.shop.ShopBuyback;
import model.shop.ShopEquipment;
import model.shop.ShopItem;

public interface ShopDao {

	int SUCCESS = 1;
	int DATABASE_ERROR = 0;
	int NOT_FOUND = -1;
	int NOT_ENOUGH_GOLD = -2;
	int NOT_ENOUGH_MATERIAL = -3;
	int INVENTORY_FULL = -4;
	int NOT_SELLABLE = -5;
	int PURCHASE_LIMIT_REACHED = -6;

	Shop select_by_shop_id(String shop_id);
	ShopItem[] select_items(String shop_id, String character_id);
	ShopEquipment[] select_equipments(String shop_id, String character_id);
	CharacterItem[] select_sellable_items(String character_id);
	CharacterEquipment[] select_sellable_equipments(String character_id);
	ShopBuyback[] select_buybacks(String character_id);
	int buy_item(String character_id, int shop_item_id);
	int buy_equipment(String character_id, int shop_equipment_id);
	int sell_item(String character_id, int character_item_id);
	int sell_equipment(String character_id, int character_equipment_id);
	int buy_back(String character_id, int buyback_id);
}
