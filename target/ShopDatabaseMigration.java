import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;

public class ShopDatabaseMigration {
	public static void main(String args[]) throws Exception {
		Class.forName("com.mysql.cj.jdbc.Driver");
		if (args.length > 0 && "drops".equals(args[0])) {
			apply_equipment_drops();
			return;
		}
		if (args.length > 0 && "actual".equals(args[0])) {
			apply_actual_database();
			return;
		}
		Connection conn = DriverManager.getConnection(
				"jdbc:mysql://localhost:3306/"
				+ "?useUnicode=true&characterEncoding=UTF-8"
				+ "&serverTimezone=Asia/Taipei", "root", "1234");
		Statement st = conn.createStatement();
		String database = "homework03_shop_verify";
		st.executeUpdate("drop database if exists " + database);
		try {
			String sql = new String(Files.readAllBytes(
					Paths.get("sql command1.sql")), StandardCharsets.UTF_8);
			sql = sql.replaceFirst("homework03", database);
			sql = sql.replaceFirst("use homework03", "use " + database);
			String statements[] = sql.split(";");
			for (int i = 0; i < statements.length; i++) {
				String statement = remove_comments(statements[i]).trim();
				if (!statement.equals("")) st.execute(statement);
			}
			ResultSet rs = st.executeQuery(
					"select count(*) equipment_count,"
					+ "max(required_level) max_level from " + database
					+ ".equipment");
			rs.next();
			System.out.println("import_equipment="
					+ rs.getInt("equipment_count"));
			System.out.println("import_max_level=" + rs.getInt("max_level"));
			rs = st.executeQuery("select count(*) total from "
					+ database + ".shop_equipment");
			rs.next();
			System.out.println("import_shop_equipment=" + rs.getInt("total"));
			System.out.println("full_sql_import=PASS");
		} finally {
			st.executeUpdate("drop database if exists " + database);
			conn.close();
		}
	}

	private static void apply_equipment_drops() throws Exception {
		Connection conn = DriverManager.getConnection(
				"jdbc:mysql://localhost:3306/homework03"
				+ "?useUnicode=true&characterEncoding=UTF-8"
				+ "&serverTimezone=Asia/Taipei", "root", "1234");
		Statement st = conn.createStatement();
		String sql = new String(Files.readAllBytes(
				Paths.get("sql command1.sql")), StandardCharsets.UTF_8);
		String statements[] = sql.split(";");
		conn.setAutoCommit(false);
		try {
			for (int i = 0; i < statements.length; i++) {
				String statement = remove_comments(statements[i]).trim();
				if (statement.startsWith(
						"insert into `monster_equipment_drop`")) {
					st.executeUpdate("delete from monster_equipment_drop");
					st.executeUpdate(statement);
				}
			}
			conn.commit();
		} catch (Exception e) {
			conn.rollback();
			throw e;
		} finally {
			conn.setAutoCommit(true);
		}
		ResultSet rs = st.executeQuery(
				"select min(drop_rate) min_rate,max(drop_rate) max_rate,"
				+ "count(*) total from monster_equipment_drop");
		rs.next();
		System.out.println("drop_rows=" + rs.getInt("total"));
		System.out.println("drop_rate_range=" + rs.getDouble("min_rate")
				+ "-" + rs.getDouble("max_rate"));
		conn.close();
	}

	private static void apply_actual_database() throws Exception {
		Connection conn = DriverManager.getConnection(
				"jdbc:mysql://localhost:3306/homework03"
				+ "?useUnicode=true&characterEncoding=UTF-8"
				+ "&serverTimezone=Asia/Taipei", "root", "1234");
		Statement st = conn.createStatement();
		String sql = new String(Files.readAllBytes(
				Paths.get("sql command1.sql")), StandardCharsets.UTF_8);
		String statements[] = sql.split(";");
		ResultSet column_rs = st.executeQuery(
				"show columns from shop_equipment like 'purchase_limit'");
		if (!column_rs.next()) {
			st.executeUpdate("alter table shop_equipment "
					+ "add column purchase_limit int default 0");
		}
		for (int i = 0; i < statements.length; i++) {
			String statement = remove_comments(statements[i]).trim();
			if (statement.startsWith(
					"create table if not exists `character_shop_purchase`")) {
				st.execute(statement);
			}
		}
		conn.setAutoCommit(false);
		try {
			for (int i = 0; i < statements.length; i++) {
				String statement = remove_comments(statements[i]).trim();
				if (statement.startsWith("insert into `equipment`")) {
					st.executeUpdate(filter_insert(statement, 67));
				} else if (statement.startsWith("insert into `equipment_stat`")) {
					st.executeUpdate(filter_insert(statement, 140));
				} else if (statement.startsWith("insert into `equipment_trait`")) {
					st.executeUpdate(filter_insert(statement, 3));
				} else if (statement.startsWith("insert into `item`")) {
					st.executeUpdate(filter_insert(statement, 21));
				} else if (statement.startsWith("insert into `monster_drop`")) {
					st.executeUpdate(filter_insert(statement, 25));
				} else if (statement.startsWith("insert into `trait`")) {
					st.executeUpdate(filter_insert(statement, 13));
				} else if (statement.startsWith("insert into `trait_parameter`")) {
					st.executeUpdate(filter_insert(statement, 13));
				} else if (statement.startsWith("insert into `shop_equipment`")) {
					st.executeUpdate(filter_insert(statement, 11));
				} else if (statement.startsWith(
						"insert into `shop_material_requirement`")) {
					st.executeUpdate(filter_insert(statement, 17));
				} else if (statement.startsWith(
						"insert into `monster_equipment_drop`")) {
					st.executeUpdate("delete from monster_equipment_drop");
					st.executeUpdate(statement);
				}
			}
			conn.commit();
		} catch (Exception e) {
			conn.rollback();
			throw e;
		} finally {
			conn.setAutoCommit(true);
		}
		ResultSet rs = st.executeQuery(
				"select count(*) total,max(required_level) max_level "
				+ "from equipment");
		rs.next();
		System.out.println("actual_equipment=" + rs.getInt("total"));
		System.out.println("actual_max_level=" + rs.getInt("max_level"));
		conn.close();
	}

	private static String remove_comments(String statement) {
		String lines[] = statement.split("\\r?\\n");
		String out = "";
		for (int i = 0; i < lines.length; i++) {
			if (!lines[i].trim().startsWith("--")) out += lines[i] + "\n";
		}
		return out;
	}

	private static String filter_insert(String statement, int min_id) {
		int values_index = statement.indexOf(" values");
		String head = statement.substring(0, values_index + 7);
		String body = statement.substring(values_index + 7).trim();
		String tuples[] = body.split("\\),\\s*\\(");
		ArrayList<String> selected = new ArrayList<String>();
		for (int i = 0; i < tuples.length; i++) {
			String tuple = tuples[i].trim();
			if (!tuple.startsWith("(")) tuple = "(" + tuple;
			if (!tuple.endsWith(")")) tuple += ")";
			int id = Integer.parseInt(
					tuple.substring(1, tuple.indexOf(',')).trim());
			if (id >= min_id) selected.add(tuple);
		}
		String out = head + "\n";
		for (int i = 0; i < selected.size(); i++) {
			if (i > 0) out += ",\n";
			out += selected.get(i);
		}
		return out;
	}

}
