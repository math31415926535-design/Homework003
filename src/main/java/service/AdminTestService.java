package service;

import model.character.Character;
import model.item.Item;

public interface AdminTestService {

	Character reload_character(String character_id);

	Character add_level(String character_id);

	Character reduce_level(String character_id);

	Character add_gold(String character_id, int value);

	Character reduce_gold(String character_id, int value);

	Item[] load_items();

	int add_item(String character_id, String item_id, int quantity);

	boolean unlock_next_stage(String character_id);

	boolean unlock_all_stages(String character_id);

	boolean reset_stage_progress(String character_id);

	String get_stage_progress_summary(String character_id);
}
