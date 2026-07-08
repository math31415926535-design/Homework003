package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import dao.AdventureStageDao;
import model.region.AdventureStage;
import util.DbConnection;

public class AdventureStageDaoImpl implements AdventureStageDao {

	@Override
	public AdventureStage[] select_by_region_id(String region_id) {
		ArrayList<AdventureStage> stages = new ArrayList<AdventureStage>();
		Connection conn = DbConnection.get_db();
		if (conn == null) {
			return new AdventureStage[0];
		}
		try {
			PreparedStatement ps = conn.prepareStatement(
					"select * from adventure_stage where region_id=? order by sort_order,id");
			ps.setString(1, region_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				AdventureStage stage = new AdventureStage();
				stage.set_id(rs.getInt("id"));
				stage.set_stage_id(rs.getString("stage_id"));
				stage.set_region_id(rs.getString("region_id"));
				stage.set_stage_name(rs.getString("stage_name"));
				stage.set_rank_id(rs.getString("rank_id"));
				stage.set_description(rs.getString("description"));
				stage.set_recommended_level(rs.getInt("recommended_level"));
				stage.set_sort_order(rs.getInt("sort_order"));
				stages.add(stage);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return stages.toArray(new AdventureStage[stages.size()]);
	}
}
