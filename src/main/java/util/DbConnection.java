package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbConnection {

	private static Connection shared_connection;
	private static final String URL = "jdbc:mysql://localhost:3306/homework03"
			+ "?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Taipei";
	private static final String USER = "root";
	private static final String PASSWORD = "1234";

	public static void main(String[] args) {
		System.out.println(DbConnection.get_db());
	}

	public static synchronized Connection get_db() {
		try {
			if (shared_connection != null
					&& !shared_connection.isClosed()
					&& shared_connection.isValid(2)) {
				return shared_connection;
			}
			Class.forName("com.mysql.cj.jdbc.Driver");
			shared_connection = DriverManager.getConnection(URL, USER, PASSWORD);
		} catch (ClassNotFoundException e) {
			shared_connection = null;
			System.err.println("No Driver");
			e.printStackTrace();
		} catch (SQLException e) {
			shared_connection = null;
			System.err.println("No Connection");
			e.printStackTrace();
		}
		return shared_connection;
	}
}
