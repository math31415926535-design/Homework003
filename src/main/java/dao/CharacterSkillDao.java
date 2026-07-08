package dao;

public interface CharacterSkillDao {

	boolean insert_learned_skill(String character_id, String skill_id);

	boolean update_equipped_skills(String character_id, String skill_ids[]);

	int learn_skill_from_scroll(String character_id, String item_id, String skill_id);
}
