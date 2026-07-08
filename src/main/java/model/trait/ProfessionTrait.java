package model.trait;

public class ProfessionTrait {

	private int id;
	private String profession_id;
	private String trait_id;

	public ProfessionTrait() {
		super();
	}

	public ProfessionTrait(String profession_id, String trait_id) {
		super();
		this.profession_id = profession_id;
		this.trait_id = trait_id;
	}

	public int get_id() {
		return id;
	}

	public void set_id(int id) {
		this.id = id;
	}

	public String get_profession_id() {
		return profession_id;
	}

	public void set_profession_id(String profession_id) {
		this.profession_id = profession_id;
	}

	public String get_trait_id() {
		return trait_id;
	}

	public void set_trait_id(String trait_id) {
		this.trait_id = trait_id;
	}
}
