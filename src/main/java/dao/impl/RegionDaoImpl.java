package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import dao.RegionDao;
import model.region.Region;
import util.DbConnection;

public class RegionDaoImpl implements RegionDao {

	private Connection conn;

	@Override
	public Region[] select_all() {
		conn = DbConnection.get_db();
		ArrayList<Region> region_list = new ArrayList<Region>();
		if (conn == null) {
			return new Region[0];
		}

		String sql = "select * from region order by id";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				Region region = new Region();
				region.set_id(rs.getInt("id"));
				region.set_region_id(rs.getString("region_id"));
				region.set_region_name(rs.getString("region_name"));
				region.set_theme(rs.getString("theme"));
				region.set_description(rs.getString("description"));
				region.set_min_level(rs.getInt("min_level"));
				region.set_max_level(rs.getInt("max_level"));
				region_list.add(region);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return region_list.toArray(new Region[region_list.size()]);
	}
}
