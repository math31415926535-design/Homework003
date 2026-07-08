package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import dao.RegionMonsterDao;
import model.region.RegionMonster;
import util.DbConnection;

public class RegionMonsterDaoImpl implements RegionMonsterDao {

	private Connection conn;

	@Override
	public RegionMonster[] select_by_region_id_and_rank_id(String region_id, String rank_id) {
		conn = DbConnection.get_db();
		ArrayList<RegionMonster> region_monster_list = new ArrayList<RegionMonster>();
		if (conn == null) {
			return new RegionMonster[0];
		}

		String sql = "select rm.* from region_monster rm "
				+ "join monster m on rm.monster_id=m.monster_id "
				+ "where rm.region_id=? and m.rank_id=? order by rm.id";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, region_id);
			ps.setString(2, rank_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				RegionMonster region_monster = new RegionMonster();
				region_monster.set_id(rs.getInt("id"));
				region_monster.set_region_id(rs.getString("region_id"));
				region_monster.set_monster_id(rs.getString("monster_id"));
				region_monster.set_min_level(rs.getInt("min_level"));
				region_monster.set_max_level(rs.getInt("max_level"));
				region_monster.set_spawn_weight(rs.getInt("spawn_weight"));
				region_monster_list.add(region_monster);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return region_monster_list.toArray(new RegionMonster[region_monster_list.size()]);
	}

	@Override
	public RegionMonster[] select_by_stage_id(String stage_id) {
		ArrayList<RegionMonster> monsters = new ArrayList<RegionMonster>();
		conn = DbConnection.get_db();
		if (conn == null) {
			return new RegionMonster[0];
		}
		String sql = "select sm.id,s.region_id,sm.monster_id,sm.min_level,"
				+ "sm.max_level,sm.spawn_weight from stage_monster sm "
				+ "join adventure_stage s on sm.stage_id=s.stage_id "
				+ "where sm.stage_id=? order by sm.id";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, stage_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				RegionMonster monster = new RegionMonster();
				monster.set_id(rs.getInt("id"));
				monster.set_region_id(rs.getString("region_id"));
				monster.set_monster_id(rs.getString("monster_id"));
				monster.set_min_level(rs.getInt("min_level"));
				monster.set_max_level(rs.getInt("max_level"));
				monster.set_spawn_weight(rs.getInt("spawn_weight"));
				monsters.add(monster);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return monsters.toArray(new RegionMonster[monsters.size()]);
	}
}
