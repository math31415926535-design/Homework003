package dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import dao.MemberDao;
import model.account.Member;
import util.DbConnection;

public class MemberDaoImpl implements MemberDao {

	@Override
	public Member select_by_username_and_password(String username, String password) {
		return select_one("select * from member where username=? and password=?", username, password);
	}

	@Override
	public Member select_by_username(String username) {
		return select_one("select * from member where username=?", username);
	}

	private Member select_one(String sql, String... values) {
		Connection conn = DbConnection.get_db();
		if (conn == null) {
			return null;
		}
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			for (int i = 0; i < values.length; i++) {
				ps.setString(i + 1, values[i]);
			}
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return read_member(rs);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	@Override
	public Member insert(Member member) {
		Connection conn = DbConnection.get_db();
		if (conn == null) {
			return null;
		}
		String sql = "insert into member(username,password,name,member_rank_id) values(?,?,?,'R002')";
		try {
			PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			ps.setString(1, member.get_username());
			ps.setString(2, member.get_password());
			ps.setString(3, member.get_name());
			if (ps.executeUpdate() == 0) {
				return null;
			}
			ResultSet keys = ps.getGeneratedKeys();
			if (keys.next()) {
				member.set_id(keys.getInt(1));
			}
			return member;
		} catch (SQLException e) {
			e.printStackTrace();
			return null;
		}
	}

	private Member read_member(ResultSet rs) throws SQLException {
		Member member = new Member();
		member.set_id(rs.getInt("id"));
		member.set_username(rs.getString("username"));
		member.set_password(rs.getString("password"));
		member.set_name(rs.getString("name"));
		member.set_member_rank_id(rs.getString("member_rank_id"));
		return member;
	}
}
