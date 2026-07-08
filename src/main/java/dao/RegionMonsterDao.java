package dao;

import model.region.RegionMonster;

public interface RegionMonsterDao {

	RegionMonster[] select_by_region_id_and_rank_id(String region_id, String rank_id);

	RegionMonster[] select_by_stage_id(String stage_id);
}
