package service.impl;

import dao.impl.CharacterStageProgressDaoImpl;
import model.region.AdventureStage;
import model.region.CharacterStageProgress;
import service.StageProgressService;

public class StageProgressServiceImpl implements StageProgressService {

	private CharacterStageProgressDaoImpl progress_dao =
			new CharacterStageProgressDaoImpl();

	public StageProgressServiceImpl() {
		progress_dao.ensure_table();
	}

	@Override
	public boolean is_stage_cleared(String character_id, String stage_id) {
		if (empty(character_id) || empty(stage_id)) return false;
		return progress_dao.is_stage_cleared(character_id, stage_id);
	}

	@Override
	public boolean is_stage_unlocked(String character_id, String stage_id) {
		if (empty(character_id) || empty(stage_id)) return false;
		AdventureStage previous_stage = progress_dao.select_previous_stage(stage_id);
		if (previous_stage == null) return true;
		return is_stage_cleared(character_id, previous_stage.get_stage_id());
	}

	@Override
	public boolean mark_stage_cleared(String character_id, String stage_id) {
		if (empty(character_id) || empty(stage_id)) return false;
		return progress_dao.mark_stage_cleared(character_id, stage_id);
	}

	@Override
	public int get_clear_count(String character_id, String stage_id) {
		if (empty(character_id) || empty(stage_id)) return 0;
		CharacterStageProgress progress =
				progress_dao.select(character_id, stage_id);
		return progress == null ? 0 : progress.get_clear_count();
	}

	@Override
	public boolean unlock_next_stage(String character_id) {
		if (empty(character_id)) return false;
		AdventureStage stages[] = progress_dao.select_all_stages();
		if (stages.length == 0) return false;
		for (int i = 0; i < stages.length; i++) {
			if (!is_stage_unlocked(character_id, stages[i].get_stage_id())) {
				if (i <= 0) return false;
				return mark_stage_cleared(character_id, stages[i - 1].get_stage_id());
			}
			if (!is_stage_cleared(character_id, stages[i].get_stage_id())) {
				return mark_stage_cleared(character_id, stages[i].get_stage_id());
			}
		}
		return false;
	}

	@Override
	public boolean unlock_all_stages(String character_id) {
		if (empty(character_id)) return false;
		AdventureStage stages[] = progress_dao.select_all_stages();
		boolean changed = false;
		for (int i = 0; i < stages.length; i++) {
			if (mark_stage_cleared(character_id, stages[i].get_stage_id())) {
				changed = true;
			}
		}
		return changed;
	}

	@Override
	public boolean reset_stage_progress(String character_id) {
		if (empty(character_id)) return false;
		return progress_dao.delete_by_character_id(character_id);
	}

	@Override
	public String get_progress_summary(String character_id) {
		if (empty(character_id)) return "尚未選擇角色";
		AdventureStage stages[] = progress_dao.select_all_stages();
		int cleared = 0;
		int unlocked = 0;
		for (int i = 0; i < stages.length; i++) {
			if (is_stage_cleared(character_id, stages[i].get_stage_id())) {
				cleared++;
			}
			if (is_stage_unlocked(character_id, stages[i].get_stage_id())) {
				unlocked++;
			}
		}
		return "已通關 " + cleared + " / " + stages.length
				+ "，已解鎖 " + unlocked + " / " + stages.length;
	}

	private boolean empty(String value) {
		return value == null || value.trim().equals("");
	}
}
