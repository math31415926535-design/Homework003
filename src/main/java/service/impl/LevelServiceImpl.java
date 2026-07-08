package service.impl;

import dao.impl.LevelExpSettingDaoImpl;
import model.character.Character;
import model.system.LevelExpSetting;
import service.LevelService;

public class LevelServiceImpl implements LevelService {

	private LevelExpSettingDaoImpl level_exp_setting_dao = new LevelExpSettingDaoImpl();

	@Override
	public long get_next_level_exp(int level) {
		LevelExpSetting setting = level_exp_setting_dao.select_setting();
		if (setting == null) {
			setting = new LevelExpSetting(100, 1.25);
		}
		return (long) Math.ceil(setting.get_base_exp()
				* Math.pow(setting.get_growth_rate(), level - 1));
	}

	@Override
	public int add_experience(Character character, long experience) {
		character.set_experience(character.get_experience() + experience);
		int level_up_count = 0;

		long next_level_exp = get_next_level_exp(character.get_level());
		while (character.get_experience() >= next_level_exp) {
			character.set_experience(character.get_experience() - next_level_exp);
			character.set_level(character.get_level() + 1);
			character.increase_stats_one_level();
			level_up_count++;
			next_level_exp = get_next_level_exp(character.get_level());
		}

		if (level_up_count > 0) {
			character.set_current_hp(character.get_hp().get_actual_value());
			character.set_current_mp(character.get_mp().get_actual_value());
		}
		return level_up_count;
	}
}
