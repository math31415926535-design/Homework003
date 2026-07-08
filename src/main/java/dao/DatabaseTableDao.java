package dao;

import model.system.DatabaseTableData;

public interface DatabaseTableDao {

	String[] get_table_names();

	DatabaseTableData select_table_data(String table_name);

	boolean insert_row(String table_name, String column_names[], String values[]);

	boolean update_row(String table_name, String column_names[], String values[], int id);

	boolean delete_row(String table_name, int id);
}
