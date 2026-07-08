package controller;

import model.character.Character;
import model.skill.Skill;

public interface GameHomeParent {

	void apply_character_parameter(Character character);

	void apply_equipped_skills(Skill equipped_skills[]);

	void close_child_window();

	void apply_bag_character(Character character);

	boolean is_admin();
}
