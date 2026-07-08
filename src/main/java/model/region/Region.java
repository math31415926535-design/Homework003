package model.region;

public class Region {

	private int id;
	private String region_id;
	private String region_name;
	private String theme;
	private String description;
	private int min_level;
	private int max_level;

	public Region() {
		super();
	}

	public Region(String region_id, String region_name, String theme, String description) {
		super();
		this.region_id = region_id;
		this.region_name = region_name;
		this.theme = theme;
		this.description = description;
	}

	public int get_id() {
		return id;
	}

	public void set_id(int id) {
		this.id = id;
	}

	public String get_region_id() {
		return region_id;
	}

	public void set_region_id(String region_id) {
		this.region_id = region_id;
	}

	public String get_region_name() {
		return region_name;
	}

	public void set_region_name(String region_name) {
		this.region_name = region_name;
	}

	public String get_theme() {
		return theme;
	}

	public void set_theme(String theme) {
		this.theme = theme;
	}

	public String get_description() {
		return description;
	}

	public void set_description(String description) {
		this.description = description;
	}

	public int get_min_level() {
		return min_level;
	}

	public void set_min_level(int min_level) {
		this.min_level = min_level;
	}

	public int get_max_level() {
		return max_level;
	}

	public void set_max_level(int max_level) {
		this.max_level = max_level;
	}
}
