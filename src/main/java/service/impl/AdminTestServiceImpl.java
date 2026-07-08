package service.impl;

import dao.impl.CharacterItemDaoImpl;
import dao.impl.CharacterSkillDaoImpl;
import dao.impl.ItemDaoImpl;
import model.character.Character;
import model.item.Item;
import model.skill.ProfessionSkill;
import service.AdminTestService;

public class AdminTestServiceImpl implements AdminTestService {

	private BattleServiceImpl battle_service = new BattleServiceImpl();
	private CharacterItemDaoImpl character_item_dao =
			new CharacterItemDaoImpl();
	private CharacterSkillDaoImpl character_skill_dao =
			new CharacterSkillDaoImpl();
	private ItemDaoImpl item_dao = new ItemDaoImpl();
	private StageProgressServiceImpl stage_progress_service =
			new StageProgressServiceImpl();

	@Override
	public Character reload_character(String character_id) {
		if (empty(character_id)) return null;
		return battle_service.load_character(character_id);
	}

	@Override
	public Character add_level(String character_id) {
		Character character = reload_character(character_id);
		if (character == null) return null;
		character.set_level(character.get_level() + 1);
		character.calculate_level_stats();
		recover_full(character);
		battle_service.save_character_progress(character);
		learn_available_profession_skills(character);
		return reload_character(character_id);
	}

	@Override
	public Character reduce_level(String character_id) {
		Character character = reload_character(character_id);
		if (character == null) return null;
		if (character.get_level() > 1) {
			character.set_level(character.get_level() - 1);
		}
		character.calculate_level_stats();
		recover_full(character);
		battle_service.save_character_progress(character);
		learn_available_profession_skills(character);
		return reload_character(character_id);
	}

	@Override
	public Character add_gold(String character_id, int value) {
		Character character = reload_character(character_id);
		if (character == null) return null;
		character.set_gold(character.get_gold() + Math.max(0, value));
		battle_service.save_character_progress(character);
		return reload_character(character_id);
	}

	@Override
	public Character reduce_gold(String character_id, int value) {
		Character character = reload_character(character_id);
		if (character == null) return null;
		long new_gold = character.get_gold() - Math.max(0, value);
		character.set_gold(Math.max(0, new_gold));
		battle_service.save_character_progress(character);
		return reload_character(character_id);
	}

	@Override
	public Item[] load_items() {
		return item_dao.select_all();
	}

	@Override
	public int add_item(String character_id, String item_id, int quantity) {
		if (empty(character_id) || empty(item_id) || quantity <= 0) return 0;
		return character_item_dao.add_quantity(character_id, item_id, quantity);
	}

	@Override
	public boolean unlock_next_stage(String character_id) {
		return stage_progress_service.unlock_next_stage(character_id);
	}

	@Override
	public boolean unlock_all_stages(String character_id) {
		return stage_progress_service.unlock_all_stages(character_id);
	}

	@Override
	public boolean reset_stage_progress(String character_id) {
		return stage_progress_service.reset_stage_progress(character_id);
	}

	@Override
	public String get_stage_progress_summary(String character_id) {
		return stage_progress_service.get_progress_summary(character_id);
	}

	private void recover_full(Character character) {
		character.set_current_hp(character.get_hp().get_actual_value());
		character.set_current_mp(character.get_mp().get_actual_value());
	}

	private void learn_available_profession_skills(Character character) {
		ProfessionSkill profession_skills[] = battle_service
				.load_profession_skills(character.get_profession_id(),
						character.get_level());
		for (int i = 0; i < profession_skills.length; i++) {
			character_skill_dao.insert_learned_skill(
					character.get_character_id(),
					profession_skills[i].get_skill_id());
		}
	}

	private boolean empty(String value) {
		return value == null || value.trim().equals("");
	}
}
