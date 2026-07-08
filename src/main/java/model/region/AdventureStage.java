package model.region;

public class AdventureStage {

	private int id;
	private String stage_id;
	private String region_id;
	private String stage_name;
	private String rank_id;
	private String description;
	private int recommended_level;
	private int sort_order;

	public int get_id() { return id; }
	public void set_id(int id) { this.id = id; }
	public String get_stage_id() { return stage_id; }
	public void set_stage_id(String stage_id) { this.stage_id = stage_id; }
	public String get_region_id() { return region_id; }
	public void set_region_id(String region_id) { this.region_id = region_id; }
	public String get_stage_name() { return stage_name; }
	public void set_stage_name(String stage_name) { this.stage_name = stage_name; }
	public String get_rank_id() { return rank_id; }
	public void set_rank_id(String rank_id) { this.rank_id = rank_id; }
	public String get_description() { return description; }
	public void set_description(String description) { this.description = description; }
	public int get_recommended_level() { return recommended_level; }
	public void set_recommended_level(int recommended_level) { this.recommended_level = recommended_level; }
	public int get_sort_order() { return sort_order; }
	public void set_sort_order(int sort_order) { this.sort_order = sort_order; }
}
