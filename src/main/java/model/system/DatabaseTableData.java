package model.system;

public class DatabaseTableData {

	private String column_names[];
	private String rows[][];

	public DatabaseTableData() {
		super();
	}

	public DatabaseTableData(String column_names[], String rows[][]) {
		super();
		this.column_names = column_names;
		this.rows = rows;
	}

	public String[] get_column_names() {
		return column_names;
	}

	public void set_column_names(String column_names[]) {
		this.column_names = column_names;
	}

	public String[][] get_rows() {
		return rows;
	}

	public void set_rows(String rows[][]) {
		this.rows = rows;
	}
}
