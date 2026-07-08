package service;

public interface StageProgressService {

	boolean is_stage_cleared(String character_id, String stage_id);

	boolean is_stage_unlocked(String character_id, String stage_id);

	boolean mark_stage_cleared(String character_id, String stage_id);

	int get_clear_count(String character_id, String stage_id);

	boolean unlock_next_stage(String character_id);

	boolean unlock_all_stages(String character_id);

	boolean reset_stage_progress(String character_id);

	String get_progress_summary(String character_id);
}
