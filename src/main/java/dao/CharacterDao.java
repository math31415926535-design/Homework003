package dao;

import model.character.Character;

public interface CharacterDao {

	Character select_by_character_id(String character_id);

	Character[] select_all();

	Character[] select_by_member_id(int member_id);

	boolean update_current_status(Character character);

	boolean update_progress(Character character);
}
