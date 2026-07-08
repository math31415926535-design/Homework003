package service.impl;

import dao.impl.CharacterDaoImpl;
import dao.impl.CharacterItemDaoImpl;
import dao.impl.CharacterSkillDaoImpl;
import dao.impl.ItemDaoImpl;
import dao.impl.ItemEffectDaoImpl;
import dao.impl.MonsterDropDaoImpl;
import model.character.Character;
import model.item.CharacterItem;
import model.item.ItemEffect;
import model.item.ItemEffectParameter;
import model.item.Item;
import model.monster.MonsterDrop;
import service.ItemService;

public class ItemServiceImpl implements ItemService {

	private CharacterDaoImpl character_dao = new CharacterDaoImpl();
	private ItemDaoImpl item_dao = new ItemDaoImpl();
	private ItemEffectDaoImpl item_effect_dao = new ItemEffectDaoImpl();
	private CharacterItemDaoImpl character_item_dao = new CharacterItemDaoImpl();
	private CharacterSkillDaoImpl character_skill_dao = new CharacterSkillDaoImpl();
	private MonsterDropDaoImpl monster_drop_dao = new MonsterDropDaoImpl();
	private TraitServiceImpl trait_service = new TraitServiceImpl();
	private EquipmentServiceImpl equipment_service = new EquipmentServiceImpl();

	@Override
	public Character[] load_characters() {
		Character characters[] = character_dao.select_all();
		for (int i = 0; i < characters.length; i++) {
			trait_service.apply_character_traits(characters[i]);
			equipment_service.apply_equipment(characters[i]);
		}
		return characters;
	}

	@Override
	public CharacterItem[] load_inventory(String character_id, String item_type) {
		return item_dao.select_inventory(character_id, item_type);
	}

	@Override
	public ItemEffect[] load_effects(String item_id) {
		return item_effect_dao.select_by_item_id(item_id);
	}

	@Override
	public ItemEffectParameter[] load_parameters(String item_effect_id) {
		return item_effect_dao.select_parameters(item_effect_id);
	}

	@Override
	public String use_item(Character character, CharacterItem character_item) {
		if (character == null || character_item == null || character_item.get_item() == null) {
			return "無法使用這個道具。";
		}
		if ("SKILL_SCROLL".equals(character_item.get_item().get_item_type())) {
			return use_skill_scroll(character, character_item);
		}
		if (!"CONSUMABLE".equals(character_item.get_item().get_item_type())) {
			return "素材與任務道具不能直接使用。";
		}

		int old_hp = character.get_current_hp();
		int old_mp = character.get_current_mp();
		ItemEffect effects[] = load_effects(character_item.get_item_id());
		for (int i = 0; i < effects.length; i++) {
			apply_effect(character, effects[i]);
		}

		int recovered_hp = character.get_current_hp() - old_hp;
		int recovered_mp = character.get_current_mp() - old_mp;
		if (recovered_hp == 0 && recovered_mp == 0) {
			return "目前的 HP、MP 不需要恢復。";
		}

		if (!character_item_dao.consume_item_and_update_status(character.get_character_id(),
				character_item.get_item_id(), character.get_current_hp(), character.get_current_mp())) {
			character.set_current_hp(old_hp);
			character.set_current_mp(old_mp);
			return "道具使用失敗，請確認資料庫連線。";
		}

		String result = "使用「" + character_item.get_item().get_item_name() + "」";
		if (recovered_hp > 0) {
			result += "，恢復 " + recovered_hp + " HP";
		}
		if (recovered_mp > 0) {
			result += "，恢復 " + recovered_mp + " MP";
		}
		return result + "。";
	}

	private String use_skill_scroll(Character character, CharacterItem character_item) {
		String item_ids[] = {"I301", "I302", "I303", "I304", "I305"};
		String skill_ids[] = {"S040", "S041", "S042", "S043", "S044"};
		String skill_names[] = {"暴風脈動", "古樹庇護", "晶核共鳴", "將軍戰意", "赤龍怒焰"};
		for (int i = 0; i < item_ids.length; i++) {
			if (!item_ids[i].equals(character_item.get_item_id())) continue;
			int result = character_skill_dao.learn_skill_from_scroll(
					character.get_character_id(), character_item.get_item_id(), skill_ids[i]);
			if (result == 0) {
				return "這名角色已經學會「" + skill_names[i] + "」，卷軸沒有被消耗。";
			}
			if (result < 0) {
				return "卷軸使用失敗，技能與道具數量都沒有變更。";
			}
			return "使用「" + character_item.get_item().get_item_name()
					+ "」，學會通用技能「" + skill_names[i] + "」。"
					+ "請到攜帶技能頁面裝備。";
		}
		return "這張卷軸的內容無法辨識。";
	}

	private void apply_effect(Character character, ItemEffect effect) {
		ItemEffectParameter parameters[] = load_parameters(effect.get_item_effect_id());
		int flat_value = get_int_parameter(parameters, "flat_value");
		double percent_value = get_double_parameter(parameters, "percent_value");

		if ("RECOVER_HP".equals(effect.get_effect_type())) {
			int max_hp = character.get_hp().get_actual_value();
			int recover = flat_value + (int) (max_hp * percent_value / 100.0);
			character.set_current_hp(Math.min(max_hp, character.get_current_hp() + recover));
		} else if ("RECOVER_MP".equals(effect.get_effect_type())) {
			int max_mp = character.get_mp().get_actual_value();
			int recover = flat_value + (int) (max_mp * percent_value / 100.0);
			character.set_current_mp(Math.min(max_mp, character.get_current_mp() + recover));
		}
	}

	private int get_int_parameter(ItemEffectParameter parameters[], String parameter_name) {
		for (int i = 0; i < parameters.length; i++) {
			if (parameter_name.equals(parameters[i].get_parameter_name())) {
				return Integer.parseInt(parameters[i].get_parameter_value());
			}
		}
		return 0;
	}

	private double get_double_parameter(ItemEffectParameter parameters[], String parameter_name) {
		for (int i = 0; i < parameters.length; i++) {
			if (parameter_name.equals(parameters[i].get_parameter_name())) {
				return Double.parseDouble(parameters[i].get_parameter_value());
			}
		}
		return 0;
	}

	@Override
	public boolean apply_test_damage(Character character) {
		if (character == null) {
			return false;
		}
		character.set_current_hp(Math.max(1, character.get_current_hp() - 120));
		character.set_current_mp(Math.max(0, character.get_current_mp() - 50));
		return character_dao.update_current_status(character);
	}

	@Override
	public String[] roll_and_add_drops(String character_id, String monster_id) {
		return roll_and_add_drops(character_id, monster_id, 0);
	}

	@Override
	public String[] roll_and_add_drops(Character character, String monster_id) {
		if (character == null) return new String[0];
		return roll_and_add_drops(character.get_character_id(), monster_id,
				character.get_loot_drop_bonus_percent());
	}

	private String[] roll_and_add_drops(String character_id, String monster_id,
			int bonus_percent) {
		MonsterDrop drops[] = monster_drop_dao.select_by_monster_id(monster_id);
		String messages[] = new String[drops.length];
		int message_count = 0;

		for (int i = 0; i < drops.length; i++) {
			double random_number = Math.random() * 100;
			double drop_rate = drops[i].get_drop_rate()
					* (100.0 + bonus_percent) / 100.0;
			drop_rate = Math.min(100.0, drop_rate);
			if (random_number < drop_rate) {
				int min_quantity = drops[i].get_min_quantity();
				int max_quantity = drops[i].get_max_quantity();
				if (max_quantity < min_quantity) {
					max_quantity = min_quantity;
				}
				int quantity = min_quantity
						+ (int) (Math.random() * (max_quantity - min_quantity + 1));
				int actual_quantity = character_item_dao.add_quantity(
						character_id, drops[i].get_item_id(), quantity);
				if (actual_quantity > 0) {
					Item item = item_dao.select_by_item_id(drops[i].get_item_id());
					String item_name = drops[i].get_item_id();
					if (item != null) {
						item_name = item.get_item_name();
					}
					messages[message_count] = "獲得「" + item_name + "」× "
							+ actual_quantity + "。";
					message_count++;
				}
			}
		}

		String result[] = new String[message_count];
		for (int i = 0; i < message_count; i++) {
			result[i] = messages[i];
		}
		return result;
	}

	@Override
	public MonsterDrop[] load_monster_drops(String monster_id) {
		return monster_drop_dao.select_by_monster_id(monster_id);
	}

	@Override
	public Item load_item(String item_id) {
		return item_dao.select_by_item_id(item_id);
	}
}
