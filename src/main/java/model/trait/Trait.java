package model.trait;

public class Trait {

	private int id;
	private String trait_id;
	private String trait_name;
	private String trigger_type;
	private String effect_type;
	private String description;

	public Trait() {
		super();
	}

	public Trait(String trait_id, String trait_name, String trigger_type, String effect_type, String description) {
		super();
		this.trait_id = trait_id;
		this.trait_name = trait_name;
		this.trigger_type = trigger_type;
		this.effect_type = effect_type;
		this.description = description;
	}

	public int get_id() {
		return id;
	}

	public void set_id(int id) {
		this.id = id;
	}

	public String get_trait_id() {
		return trait_id;
	}

	public void set_trait_id(String trait_id) {
		this.trait_id = trait_id;
	}

	public String get_trait_name() {
		return trait_name;
	}

	public void set_trait_name(String trait_name) {
		this.trait_name = trait_name;
	}

	public String get_trigger_type() {
		return trigger_type;
	}

	public void set_trigger_type(String trigger_type) {
		this.trigger_type = trigger_type;
	}

	public String get_effect_type() {
		return effect_type;
	}

	public void set_effect_type(String effect_type) {
		this.effect_type = effect_type;
	}

	public String get_description() {
		return description;
	}

	public void set_description(String description) {
		this.description = description;
	}
}
