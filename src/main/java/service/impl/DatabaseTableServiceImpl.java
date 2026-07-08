package service.impl;

import dao.impl.DatabaseTableDaoImpl;
import model.system.DatabaseTableData;
import service.DatabaseTableService;

public class DatabaseTableServiceImpl implements DatabaseTableService {

	private DatabaseTableDaoImpl database_table_dao = new DatabaseTableDaoImpl();

	@Override
	public String[] get_table_names() {
		return database_table_dao.get_table_names();
	}

	@Override
	public DatabaseTableData get_table_data(String table_name) {
		return database_table_dao.select_table_data(table_name);
	}

	@Override
	public boolean save_row(String table_name, String column_names[], String values[]) {
		if (values[0] == null || values[0].trim().equals("")) {
			return database_table_dao.insert_row(table_name, column_names, values);
		}
		int id = Integer.parseInt(values[0]);
		return database_table_dao.update_row(table_name, column_names, values, id);
	}

	@Override
	public boolean delete_row(String table_name, int id) {
		return database_table_dao.delete_row(table_name, id);
	}
}
