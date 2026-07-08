package dao;

import model.region.AdventureStage;
import model.region.CharacterStageProgress;

public interface CharacterStageProgressDao {

	void ensure_table();

	CharacterStageProgress select(String character_id, String stage_id);

	boolean is_stage_cleared(String character_id, String stage_id);

	boolean mark_stage_cleared(String character_id, String stage_id);

	AdventureStage select_previous_stage(String stage_id);

	AdventureStage[] select_all_stages();

	boolean delete_by_character_id(String character_id);
}
