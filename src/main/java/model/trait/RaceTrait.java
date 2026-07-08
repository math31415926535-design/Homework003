package model.trait;

public class RaceTrait {

	private int id;
	private String race_id;
	private String trait_id;

	public RaceTrait() {
		super();
	}

	public RaceTrait(String race_id, String trait_id) {
		super();
		this.race_id = race_id;
		this.trait_id = trait_id;
	}

	public int get_id() {
		return id;
	}

	public void set_id(int id) {
		this.id = id;
	}

	public String get_race_id() {
		return race_id;
	}

	public void set_race_id(String race_id) {
		this.race_id = race_id;
	}

	public String get_trait_id() {
		return trait_id;
	}

	public void set_trait_id(String trait_id) {
		this.trait_id = trait_id;
	}
}
