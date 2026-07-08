package model.buff;

/**
 * 戰鬥中的 Buff 實例。資料庫 Buff 是定義，本類別保存當場剩餘狀態。
 */
public class BattleBuff {

	private Buff buff;
	private int remaining_turns;
	private int stack_count;
	private String source_id;
	private boolean just_applied;
	private int shield_value;

	public BattleBuff(Buff buff, int remaining_turns, String source_id) {
		this.buff = buff;
		this.remaining_turns = remaining_turns;
		this.stack_count = 1;
		this.source_id = source_id;
		this.just_applied = true;
	}

	public void pass_one_turn() {
		if (remaining_turns > 0) remaining_turns--;
	}

	public Buff get_buff() { return buff; }
	public void set_buff(Buff value) { buff = value; }
	public int get_remaining_turns() { return remaining_turns; }
	public void set_remaining_turns(int value) { remaining_turns = value; }
	public int get_stack_count() { return stack_count; }
	public void set_stack_count(int value) { stack_count = value; }
	public String get_source_id() { return source_id; }
	public void set_source_id(String value) { source_id = value; }
	public boolean is_just_applied() { return just_applied; }
	public void set_just_applied(boolean value) { just_applied = value; }
	public int get_shield_value() { return shield_value; }
	public void set_shield_value(int value) { shield_value = Math.max(0, value); }
	public boolean is_expired() { return remaining_turns == 0; }
}
