package service.impl;

import dao.impl.AdventureStageDaoImpl;
import dao.impl.RegionDaoImpl;
import dao.impl.RegionMonsterDaoImpl;
import model.region.AdventureStage;
import model.region.Region;
import model.region.RegionMonster;
import service.RegionService;

public class RegionServiceImpl implements RegionService {

	private RegionDaoImpl region_dao = new RegionDaoImpl();
	private RegionMonsterDaoImpl region_monster_dao = new RegionMonsterDaoImpl();
	private AdventureStageDaoImpl adventure_stage_dao = new AdventureStageDaoImpl();

	@Override
	public Region[] load_regions() {
		return region_dao.select_all();
	}

	@Override
	public AdventureStage[] load_stages(String region_id) {
		return adventure_stage_dao.select_by_region_id(region_id);
	}

	@Override
	public RegionMonster[] load_stage_monsters(String region_id, String rank_id) {
		return region_monster_dao.select_by_region_id_and_rank_id(region_id, rank_id);
	}

	@Override
	public RegionMonster[] load_stage_monsters(String stage_id) {
		return region_monster_dao.select_by_stage_id(stage_id);
	}

	@Override
	public RegionMonster choose_random_monster(String region_id, String rank_id) {
		RegionMonster region_monsters[] = region_monster_dao
				.select_by_region_id_and_rank_id(region_id, rank_id);
		return choose_by_weight(region_monsters);
	}

	@Override
	public RegionMonster choose_random_stage_monster(String stage_id) {
		return choose_by_weight(region_monster_dao.select_by_stage_id(stage_id));
	}

	private RegionMonster choose_by_weight(RegionMonster region_monsters[]) {
		if (region_monsters.length == 0) {
			return null;
		}

		int total_weight = 0;
		for (int i = 0; i < region_monsters.length; i++) {
			total_weight += region_monsters[i].get_spawn_weight();
		}
		if (total_weight <= 0) {
			return region_monsters[0];
		}

		int random_number = (int) (Math.random() * total_weight);
		int current_weight = 0;
		for (int i = 0; i < region_monsters.length; i++) {
			current_weight += region_monsters[i].get_spawn_weight();
			if (random_number < current_weight) {
				return region_monsters[i];
			}
		}
		return region_monsters[0];
	}

	@Override
	public int choose_random_level(RegionMonster region_monster) {
		int min_level = region_monster.get_min_level();
		int max_level = region_monster.get_max_level();
		if (max_level < min_level) {
			max_level = min_level;
		}
		return min_level + (int) (Math.random() * (max_level - min_level + 1));
	}
}
