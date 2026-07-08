package dao;

import model.region.AdventureStage;

public interface AdventureStageDao {

	AdventureStage[] select_by_region_id(String region_id);
}
