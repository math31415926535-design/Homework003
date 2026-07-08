package model.buff;

public class Buff {

	private int id;
	private String buff_id;
	private String buff_name;
	private String buff_description;
	private String stack_type = "REFRESH";
	private int max_stack = 1;
	private BuffEffect effects[] = new BuffEffect[0];

	public int get_id() { return id; }
	public void set_id(int id) { this.id = id; }
	public String get_buff_id() { return buff_id; }
	public void set_buff_id(String buff_id) { this.buff_id = buff_id; }
	public String get_buff_name() { return buff_name; }
	public void set_buff_name(String buff_name) { this.buff_name = buff_name; }
	public String get_buff_description() { return buff_description; }
	public void set_buff_description(String buff_description) {
		this.buff_description = buff_description;
	}
	public String get_stack_type() { return stack_type; }
	public void set_stack_type(String stack_type) { this.stack_type = stack_type; }
	public int get_max_stack() { return max_stack; }
	public void set_max_stack(int max_stack) { this.max_stack = max_stack; }
	public BuffEffect[] get_effects() { return effects; }
	public void set_effects(BuffEffect effects[]) { this.effects = effects; }
}
