package dao;

import model.trait.Trait;
import model.trait.TraitParameter;

public interface TraitDao {

	Trait[] select_by_profession_id(String profession_id);

	Trait[] select_by_race_id(String race_id);

	Trait[] select_by_monster_id(String monster_id);

	TraitParameter[] select_parameters(String trait_id);

	String select_race_name(String race_id);
}
