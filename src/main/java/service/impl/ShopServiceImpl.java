package service.impl;

import dao.ShopDao;
import dao.impl.CharacterDaoImpl;
import dao.impl.ShopDaoImpl;
import model.character.Character;
import model.equipment.CharacterEquipment;
import model.item.CharacterItem;
import model.shop.Shop;
import model.shop.ShopBuyback;
import model.shop.ShopEquipment;
import model.shop.ShopItem;
import service.ShopService;

public class ShopServiceImpl implements ShopService {

	private ShopDaoImpl shop_dao = new ShopDaoImpl();
	private CharacterDaoImpl character_dao = new CharacterDaoImpl();
	private TraitServiceImpl trait_service = new TraitServiceImpl();
	private EquipmentServiceImpl equipment_service =
			new EquipmentServiceImpl();

	@Override
	public Shop load_shop(String shop_id) {
		return shop_dao.select_by_shop_id(shop_id);
	}

	@Override
	public ShopItem[] load_items(String shop_id, String character_id) {
		return shop_dao.select_items(shop_id, character_id);
	}

	@Override
	public ShopEquipment[] load_equipments(String shop_id,
			String character_id) {
		return shop_dao.select_equipments(shop_id, character_id);
	}

	@Override
	public CharacterItem[] load_sellable_items(String character_id) {
		return shop_dao.select_sellable_items(character_id);
	}

	@Override
	public CharacterEquipment[] load_sellable_equipments(String character_id) {
		return shop_dao.select_sellable_equipments(character_id);
	}

	@Override
	public ShopBuyback[] load_buybacks(String character_id) {
		return shop_dao.select_buybacks(character_id);
	}

	@Override
	public Character load_character(String character_id) {
		Character character = character_dao.select_by_character_id(character_id);
		if (character != null) {
			trait_service.apply_character_traits(character);
			equipment_service.apply_equipment(character);
		}
		return character;
	}

	@Override
	public String buy_item(String character_id, int shop_item_id) {
		return buy_result(shop_dao.buy_item(character_id, shop_item_id));
	}

	@Override
	public String buy_equipment(String character_id, int shop_equipment_id) {
		return buy_result(shop_dao.buy_equipment(
				character_id, shop_equipment_id));
	}

	@Override
	public String sell_item(String character_id, int character_item_id) {
		return sell_result(shop_dao.sell_item(character_id, character_item_id));
	}

	@Override
	public String sell_equipment(String character_id,
			int character_equipment_id) {
		return sell_result(shop_dao.sell_equipment(
				character_id, character_equipment_id));
	}

	@Override
	public String buy_back(String character_id, int buyback_id) {
		int result = shop_dao.buy_back(character_id, buyback_id);
		if (result == ShopDao.SUCCESS) return "買回成功，物品已放回背包。";
		if (result == ShopDao.NOT_ENOUGH_GOLD) return "金幣不足，無法買回。";
		if (result == ShopDao.INVENTORY_FULL) return "道具持有數量已達上限。";
		if (result == ShopDao.NOT_FOUND) return "找不到這筆買回資料。";
		return "買回失敗，請確認資料庫連線。";
	}

	private String buy_result(int result) {
		if (result == ShopDao.SUCCESS) return "購買成功，商品已放入背包。";
		if (result == ShopDao.NOT_ENOUGH_GOLD) return "金幣不足，無法購買。";
		if (result == ShopDao.NOT_ENOUGH_MATERIAL) return "素材不足，無法購買。";
		if (result == ShopDao.INVENTORY_FULL) return "道具持有數量已達上限。";
		if (result == ShopDao.PURCHASE_LIMIT_REACHED) {
			return "這件商會限定裝備已達購買上限。";
		}
		if (result == ShopDao.NOT_FOUND) return "找不到這項商品。";
		return "購買失敗，請確認資料庫連線。";
	}

	private String sell_result(int result) {
		if (result == ShopDao.SUCCESS) {
			return "出售成功，可在買回清單中取回。";
		}
		if (result == ShopDao.NOT_SELLABLE) return "這項物品不能出售。";
		if (result == ShopDao.NOT_FOUND) return "找不到這項背包物品。";
		return "出售失敗，請確認資料庫連線。";
	}
}
