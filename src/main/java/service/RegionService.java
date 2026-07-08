package service;

import model.region.AdventureStage;
import model.region.Region;
import model.region.RegionMonster;

public interface RegionService {

	Region[] load_regions();

	AdventureStage[] load_stages(String region_id);

	RegionMonster[] load_stage_monsters(String region_id, String rank_id);

	RegionMonster[] load_stage_monsters(String stage_id);

	RegionMonster choose_random_monster(String region_id, String rank_id);

	RegionMonster choose_random_stage_monster(String stage_id);

	int choose_random_level(RegionMonster region_monster);
}
