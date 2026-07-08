package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import dao.MonsterDao;
import model.monster.Monster;
import util.DbConnection;

public class MonsterDaoImpl implements MonsterDao {

	private Connection conn;

	@Override
	public Monster select_by_monster_id(String monster_id) {
		conn = DbConnection.get_db();
		Monster monster = null;
		if (conn == null) {
			return null;
		}

		String sql = "select * from monster where monster_id=?";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, monster_id);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				monster = read_monster(rs);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return monster;
	}

	@Override
	public Monster[] select_all() {
		conn = DbConnection.get_db();
		ArrayList<Monster> monster_list = new ArrayList<Monster>();
		if (conn == null) {
			return new Monster[0];
		}

		String sql = "select * from monster order by id";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				monster_list.add(read_monster(rs));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return monster_list.toArray(new Monster[monster_list.size()]);
	}

	private Monster read_monster(ResultSet rs) throws SQLException {
		Monster monster = new Monster();
		monster.set_id(rs.getInt("id"));
		monster.set_monster_id(rs.getString("monster_id"));
		monster.set_monster_name(rs.getString("monster_name"));
		monster.set_rank_id(rs.getString("rank_id"));
		monster.set_race_id(rs.getString("race_id"));
		monster.set_base_hp(rs.getInt("base_hp"));
		monster.set_base_mp(rs.getInt("base_mp"));
		monster.set_base_atk(rs.getInt("base_atk"));
		monster.set_base_ap(rs.getInt("base_ap"));
		monster.set_base_def(rs.getInt("base_def"));
		monster.set_base_mdef(rs.getInt("base_mdef"));
		monster.set_base_speed(rs.getInt("base_speed"));
		monster.set_growth_hp(rs.getInt("growth_hp"));
		monster.set_growth_mp(rs.getInt("growth_mp"));
		monster.set_growth_atk(rs.getInt("growth_atk"));
		monster.set_growth_ap(rs.getInt("growth_ap"));
		monster.set_growth_def(rs.getInt("growth_def"));
		monster.set_growth_mdef(rs.getInt("growth_mdef"));
		monster.set_growth_speed(rs.getInt("growth_speed"));
		monster.set_base_experience(rs.getInt("base_experience"));
		monster.set_experience_growth_rate(rs.getDouble("experience_growth_rate"));
		monster.set_base_gold(rs.getInt("base_gold"));
		monster.set_gold_growth(rs.getInt("gold_growth"));
		return monster;
	}
}
