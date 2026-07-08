package service;

import model.battle.BattleMonster;
import model.character.Character;
import model.trait.Trait;

public interface TraitService {

	Trait[] load_profession_traits(String profession_id);

	Trait[] load_race_traits(String race_id);

	Trait[] load_monster_traits(String monster_id);

	String load_race_name(String race_id);

	void apply_character_traits(Character character);

	void apply_monster_traits(BattleMonster battle_monster);

	String format_traits(Trait traits[]);
}
