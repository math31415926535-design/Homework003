package model.region;

import java.sql.Timestamp;

public class CharacterStageProgress {

	private int id;
	private String character_id;
	private String stage_id;
	private int clear_count;
	private Timestamp first_clear_time;
	private Timestamp last_clear_time;

	public int get_id() {
		return id;
	}

	public void set_id(int id) {
		this.id = id;
	}

	public String get_character_id() {
		return character_id;
	}

	public void set_character_id(String character_id) {
		this.character_id = character_id;
	}

	public String get_stage_id() {
		return stage_id;
	}

	public void set_stage_id(String stage_id) {
		this.stage_id = stage_id;
	}

	public int get_clear_count() {
		return clear_count;
	}

	public void set_clear_count(int clear_count) {
		this.clear_count = clear_count;
	}

	public Timestamp get_first_clear_time() {
		return first_clear_time;
	}

	public void set_first_clear_time(Timestamp first_clear_time) {
		this.first_clear_time = first_clear_time;
	}

	public Timestamp get_last_clear_time() {
		return last_clear_time;
	}

	public void set_last_clear_time(Timestamp last_clear_time) {
		this.last_clear_time = last_clear_time;
	}
}
