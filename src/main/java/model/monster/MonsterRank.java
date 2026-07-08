package model.monster;

public class MonsterRank {

	private int id;
	private String rank_id;
	private String rank_name;
	private String description;

	public MonsterRank() {
		super();
	}

	public MonsterRank(String rank_id, String rank_name, String description) {
		super();
		this.rank_id = rank_id;
		this.rank_name = rank_name;
		this.description = description;
	}

	public int get_id() {
		return id;
	}

	public void set_id(int id) {
		this.id = id;
	}

	public String get_rank_id() {
		return rank_id;
	}

	public void set_rank_id(String rank_id) {
		this.rank_id = rank_id;
	}

	public String get_rank_name() {
		return rank_name;
	}

	public void set_rank_name(String rank_name) {
		this.rank_name = rank_name;
	}

	public String get_description() {
		return description;
	}

	public void set_description(String description) {
		this.description = description;
	}
}
