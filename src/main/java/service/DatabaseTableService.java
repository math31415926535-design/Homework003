package service;

import model.system.DatabaseTableData;

public interface DatabaseTableService {

	String[] get_table_names();

	DatabaseTableData get_table_data(String table_name);

	boolean save_row(String table_name, String column_names[], String values[]);

	boolean delete_row(String table_name, int id);
}
