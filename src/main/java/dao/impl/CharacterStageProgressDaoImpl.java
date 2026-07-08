package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import dao.CharacterStageProgressDao;
import model.region.AdventureStage;
import model.region.CharacterStageProgress;
import util.DbConnection;

public class CharacterStageProgressDaoImpl implements CharacterStageProgressDao {

	@Override
	public void ensure_table() {
		Connection conn = DbConnection.get_db();
		if (conn == null) return;
		try {
			conn.createStatement().executeUpdate(
					"create table if not exists character_stage_progress("
					+ "id int not null auto_increment,"
					+ "character_id varchar(45) not null,"
					+ "stage_id varchar(45) not null,"
					+ "clear_count int default 0,"
					+ "first_clear_time datetime null,"
					+ "last_clear_time datetime null,"
					+ "primary key(id),"
					+ "unique key uk_character_stage(character_id,stage_id)) "
					+ "engine=InnoDB default charset=utf8mb4 "
					+ "collate=utf8mb4_unicode_ci");
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	@Override
	public CharacterStageProgress select(String character_id, String stage_id) {
		ensure_table();
		Connection conn = DbConnection.get_db();
		if (conn == null) return null;
		try {
			PreparedStatement ps = conn.prepareStatement(
					"select * from character_stage_progress "
					+ "where character_id=? and stage_id=?");
			ps.setString(1, character_id);
			ps.setString(2, stage_id);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) return read_progress(rs);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	@Override
	public boolean is_stage_cleared(String character_id, String stage_id) {
		CharacterStageProgress progress = select(character_id, stage_id);
		return progress != null && progress.get_clear_count() > 0;
	}

	@Override
	public boolean mark_stage_cleared(String character_id, String stage_id) {
		ensure_table();
		Connection conn = DbConnection.get_db();
		if (conn == null) return false;
		try {
			PreparedStatement ps = conn.prepareStatement(
					"insert into character_stage_progress("
					+ "character_id,stage_id,clear_count,first_clear_time,last_clear_time) "
					+ "values(?,?,1,now(),now()) "
					+ "on duplicate key update "
					+ "clear_count=clear_count+1,last_clear_time=now()");
			ps.setString(1, character_id);
			ps.setString(2, stage_id);
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}

	@Override
	public AdventureStage select_previous_stage(String stage_id) {
		Connection conn = DbConnection.get_db();
		if (conn == null) return null;
		try {
			PreparedStatement current_ps = conn.prepareStatement(
					"select id from adventure_stage where stage_id=?");
			current_ps.setString(1, stage_id);
			ResultSet current_rs = current_ps.executeQuery();
			if (!current_rs.next()) return null;
			int current_id = current_rs.getInt("id");
			PreparedStatement ps = conn.prepareStatement(
					"select * from adventure_stage where id<? order by id desc limit 1");
			ps.setInt(1, current_id);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) return read_stage(rs);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	@Override
	public AdventureStage[] select_all_stages() {
		ArrayList<AdventureStage> stages = new ArrayList<AdventureStage>();
		Connection conn = DbConnection.get_db();
		if (conn == null) return new AdventureStage[0];
		try {
			PreparedStatement ps = conn.prepareStatement(
					"select * from adventure_stage order by id");
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				stages.add(read_stage(rs));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return stages.toArray(new AdventureStage[stages.size()]);
	}

	@Override
	public boolean delete_by_character_id(String character_id) {
		ensure_table();
		Connection conn = DbConnection.get_db();
		if (conn == null) return false;
		try {
			PreparedStatement ps = conn.prepareStatement(
					"delete from character_stage_progress where character_id=?");
			ps.setString(1, character_id);
			ps.executeUpdate();
			return true;
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false;
	}

	private CharacterStageProgress read_progress(ResultSet rs)
			throws SQLException {
		CharacterStageProgress progress = new CharacterStageProgress();
		progress.set_id(rs.getInt("id"));
		progress.set_character_id(rs.getString("character_id"));
		progress.set_stage_id(rs.getString("stage_id"));
		progress.set_clear_count(rs.getInt("clear_count"));
		progress.set_first_clear_time(rs.getTimestamp("first_clear_time"));
		progress.set_last_clear_time(rs.getTimestamp("last_clear_time"));
		return progress;
	}

	private AdventureStage read_stage(ResultSet rs) throws SQLException {
		AdventureStage stage = new AdventureStage();
		stage.set_id(rs.getInt("id"));
		stage.set_stage_id(rs.getString("stage_id"));
		stage.set_region_id(rs.getString("region_id"));
		stage.set_stage_name(rs.getString("stage_name"));
		stage.set_rank_id(rs.getString("rank_id"));
		stage.set_description(rs.getString("description"));
		stage.set_recommended_level(rs.getInt("recommended_level"));
		stage.set_sort_order(rs.getInt("sort_order"));
		return stage;
	}
}
