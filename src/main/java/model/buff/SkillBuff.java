package model.buff;

/**
 * 技能與通用狀態的關聯，以及這次套用的持續回合。
 */
public class SkillBuff {

	private int id;
	private String skill_id;
	private String buff_id;
	private int duration_turn;
	private Buff buff;

	public int get_id() { return id; }
	public void set_id(int id) { this.id = id; }
	public String get_skill_id() { return skill_id; }
	public void set_skill_id(String skill_id) { this.skill_id = skill_id; }
	public String get_buff_id() { return buff_id; }
	public void set_buff_id(String buff_id) { this.buff_id = buff_id; }
	public int get_duration_turn() { return duration_turn; }
	public void set_duration_turn(int duration_turn) {
		this.duration_turn = duration_turn;
	}
	public Buff get_buff() { return buff; }
	public void set_buff(Buff buff) { this.buff = buff; }
}
