package model.trait;

public class MonsterTrait {

	private int id;
	private String monster_id;
	private String trait_id;

	public MonsterTrait() {
		super();
	}

	public MonsterTrait(String monster_id, String trait_id) {
		super();
		this.monster_id = monster_id;
		this.trait_id = trait_id;
	}

	public int get_id() {
		return id;
	}

	public void set_id(int id) {
		this.id = id;
	}

	public String get_monster_id() {
		return monster_id;
	}

	public void set_monster_id(String monster_id) {
		this.monster_id = monster_id;
	}

	public String get_trait_id() {
		return trait_id;
	}

	public void set_trait_id(String trait_id) {
		this.trait_id = trait_id;
	}
}
