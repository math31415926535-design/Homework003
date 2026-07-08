package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import dao.TraitDao;
import model.trait.Trait;
import model.trait.TraitParameter;
import util.DbConnection;

public class TraitDaoImpl implements TraitDao {

	private Connection conn;

	@Override
	public Trait[] select_by_profession_id(String profession_id) {
		return select_traits("profession_trait", "profession_id", profession_id);
	}

	@Override
	public Trait[] select_by_race_id(String race_id) {
		return select_traits("race_trait", "race_id", race_id);
	}

	@Override
	public Trait[] select_by_monster_id(String monster_id) {
		return select_traits("monster_trait", "monster_id", monster_id);
	}

	private Trait[] select_traits(String relation_table, String owner_column, String owner_id) {
		conn = DbConnection.get_db();
		ArrayList<Trait> traits = new ArrayList<Trait>();
		if (conn == null) {
			return new Trait[0];
		}
		String sql = "select t.* from " + relation_table + " r "
				+ "join trait t on r.trait_id=t.trait_id "
				+ "where r." + owner_column + "=? order by r.id";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, owner_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				traits.add(read_trait(rs));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return traits.toArray(new Trait[traits.size()]);
	}

	@Override
	public TraitParameter[] select_parameters(String trait_id) {
		conn = DbConnection.get_db();
		ArrayList<TraitParameter> parameters = new ArrayList<TraitParameter>();
		if (conn == null) {
			return new TraitParameter[0];
		}
		try {
			PreparedStatement ps = conn.prepareStatement(
					"select * from trait_parameter where trait_id=? order by id");
			ps.setString(1, trait_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				TraitParameter parameter = new TraitParameter();
				parameter.set_id(rs.getInt("id"));
				parameter.set_trait_id(rs.getString("trait_id"));
				parameter.set_parameter_name(rs.getString("parameter_name"));
				parameter.set_parameter_type(rs.getString("parameter_type"));
				parameter.set_parameter_value(rs.getString("parameter_value"));
				parameters.add(parameter);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return parameters.toArray(new TraitParameter[parameters.size()]);
	}

	@Override
	public String select_race_name(String race_id) {
		conn = DbConnection.get_db();
		if (conn == null) {
			return race_id;
		}
		try {
			PreparedStatement ps = conn.prepareStatement(
					"select race_name from monster_race where race_id=?");
			ps.setString(1, race_id);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return rs.getString("race_name");
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return race_id;
	}

	private Trait read_trait(ResultSet rs) throws SQLException {
		Trait trait = new Trait();
		trait.set_id(rs.getInt("id"));
		trait.set_trait_id(rs.getString("trait_id"));
		trait.set_trait_name(rs.getString("trait_name"));
		trait.set_trigger_type(rs.getString("trigger_type"));
		trait.set_effect_type(rs.getString("effect_type"));
		trait.set_description(rs.getString("description"));
		return trait;
	}
}
