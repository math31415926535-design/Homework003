package service;

import model.character.Character;

public interface LevelService {

	long get_next_level_exp(int level);

	int add_experience(Character character, long experience);
}
