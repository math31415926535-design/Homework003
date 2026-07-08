package service;

import model.account.Member;
import model.character.Character;
import model.character.Profession;

public interface MemberService {

	Member login(String username, String password);

	Member register(String username, String password, String name);

	boolean username_is_available(String username);

	Character[] load_characters(int member_id);

	Profession[] load_professions();

	Character create_character(int member_id, String character_name, String profession_id);
}
