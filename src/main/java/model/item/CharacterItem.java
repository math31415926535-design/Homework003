package model.item;

public class CharacterItem {

	private int id;
	private String character_id;
	private String item_id;
	private int quantity;
	private Item item;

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

	public String get_item_id() {
		return item_id;
	}

	public void set_item_id(String item_id) {
		this.item_id = item_id;
	}

	public int get_quantity() {
		return quantity;
	}

	public void set_quantity(int quantity) {
		this.quantity = quantity;
	}

	public Item get_item() {
		return item;
	}

	public void set_item(Item item) {
		this.item = item;
	}
}
