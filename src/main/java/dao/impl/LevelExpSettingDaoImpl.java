package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import dao.LevelExpSettingDao;
import model.system.LevelExpSetting;
import util.DbConnection;

public class LevelExpSettingDaoImpl implements LevelExpSettingDao {

	private Connection conn;

	@Override
	public LevelExpSetting select_setting() {
		conn = DbConnection.get_db();
		LevelExpSetting setting = null;
		if (conn == null) {
			return null;
		}

		String sql = "select * from level_exp_setting order by id limit 1";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				setting = new LevelExpSetting();
				setting.set_id(rs.getInt("id"));
				setting.set_base_exp(rs.getLong("base_exp"));
				setting.set_growth_rate(rs.getDouble("growth_rate"));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return setting;
	}
}
