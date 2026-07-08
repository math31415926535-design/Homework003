package dao;

public interface CharacterItemDao {

	boolean consume_item_and_update_status(String character_id, String item_id,
			int current_hp, int current_mp);

	int add_quantity(String character_id, String item_id, int quantity);
}
