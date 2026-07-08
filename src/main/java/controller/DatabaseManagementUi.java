package controller;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

import model.system.DatabaseTableData;
import model.account.Member;
import service.impl.DatabaseTableServiceImpl;

public class DatabaseManagementUi extends JFrame {
	private static final long serialVersionUID = 1L;

	private JPanel content_pane;
	private JComboBox<String> table_selector;
	private JTable data_table;
	private JScrollPane table_scroll_pane;
	private DefaultTableModel table_model;
	private JLabel status_label;
	private JLabel actual_table_name_label;
	private DatabaseTableServiceImpl database_service = new DatabaseTableServiceImpl();
	private Member member;
	private String table_display_names[] = {
			"會員身分等級",
			"會員帳號資料",
			"職業資料",
			"玩家角色資料",
			"技能資料",
			"技能即時效果基本資料",
			"技能與即時效果關聯",
			"技能即時效果參數",
			"Buff 基本資料",
			"Buff 效果",
			"Buff 效果參數",
			"技能與 Buff 關聯",
			"技能 Buff 參數",
			"職業可學技能",
			"角色已學技能",
			"道具基本資料",
			"道具效果",
			"道具效果參數",
			"角色背包",
			"裝備基本資料",
			"裝備屬性加成",
			"裝備可用職業",
			"裝備與特性關聯",
			"角色裝備背包",
			"怪物裝備掉落",
			"特性資料",
			"職業與特性關聯",
			"特性參數",
			"等級經驗設定",
			"怪物階級",
			"怪物種族",
			"種族與特性關聯",
			"怪物專屬特性",
			"怪物資料",
			"怪物技能",
			"怪物掉落",
			"地區資料",
			"地區關卡／副本",
			"地區怪物配置",
			"關卡敵人配置",
			"商店基本資料",
			"商店道具商品",
			"商店裝備商品",
			"商店素材需求",
			"玩家買回清單",
			"角色商店限購紀錄"
	};

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					new MemberLoginUi().setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public DatabaseManagementUi(Member member) {
		if (member == null || !member.is_admin()) {
			throw new IllegalArgumentException("資料庫管理僅限管理員。");
		}
		this.member = member;
		create_ui();
		MedievalTheme.finish(this);
		load_selected_table();
	}

	private void create_ui() {
		setTitle("Homework03 資料庫管理");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(60, 30, 1180, 760);
		setResizable(false);

		content_pane = new JPanel();
		content_pane.setBackground(new Color(231, 237, 227));
		content_pane.setBorder(new EmptyBorder(10, 10, 10, 10));
		setContentPane(content_pane);
		content_pane.setLayout(null);

		JLabel title = new JLabel("資料庫資料查看與修改");
		title.setFont(new Font("Microsoft JhengHei", Font.BOLD, 26));
		title.setHorizontalAlignment(SwingConstants.CENTER);
		title.setBounds(365, 10, 430, 40);
		content_pane.add(title);

		JLabel table_label = new JLabel("資料種類");
		table_label.setFont(new Font("Microsoft JhengHei", Font.BOLD, 15));
		table_label.setBounds(25, 65, 70, 30);
		content_pane.add(table_label);

		table_selector = new JComboBox<String>(table_display_names);
		table_selector.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 15));
		table_selector.setBounds(95, 65, 240, 30);
		table_selector.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				load_selected_table();
			}
		});
		content_pane.add(table_selector);

		JButton refresh_button = create_button("重新讀取", 355);
		refresh_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				load_selected_table();
			}
		});

		JButton add_button = create_button("新增空白列", 485);
		add_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				add_empty_row();
			}
		});

		JButton save_button = create_button("儲存選取列", 615);
		save_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				save_selected_row();
			}
		});

		JButton delete_button = create_button("刪除選取列", 745);
		delete_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				delete_selected_row();
			}
		});

		JButton skill_create_button = create_button("技能建立器", 875);
		skill_create_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				new SkillCreateUi(member).setVisible(true);
				dispose();
			}
		});

		JButton home_button = create_button("返回主頁", 1010);
		home_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				new AdminHomeUi(member).setVisible(true);
				dispose();
			}
		});

		data_table = new JTable();
		data_table.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 14));
		data_table.setRowHeight(27);
		data_table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
		data_table.getTableHeader().setReorderingAllowed(false);

		actual_table_name_label = new JLabel();
		actual_table_name_label.setFont(new Font("Microsoft JhengHei", Font.BOLD, 15));
		actual_table_name_label.setHorizontalAlignment(SwingConstants.CENTER);
		actual_table_name_label.setBounds(25, 105, 1115, 25);
		content_pane.add(actual_table_name_label);

		table_scroll_pane = new JScrollPane(data_table);
		table_scroll_pane.setBounds(25, 135, 1115, 515);
		content_pane.add(table_scroll_pane);

		status_label = new JLabel(" ");
		status_label.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 14));
		status_label.setHorizontalAlignment(SwingConstants.CENTER);
		status_label.setBounds(220, 665, 720, 30);
		content_pane.add(status_label);
	}

	private JButton create_button(String text, int x) {
		JButton button = new JButton(text);
		button.setFont(new Font("Microsoft JhengHei", Font.BOLD, 14));
		button.setBounds(x, 65, 120, 30);
		content_pane.add(button);
		return button;
	}

	private void load_selected_table() {
		if (table_selector == null || table_selector.getSelectedItem() == null) {
			return;
		}

		String table_name = get_selected_table_name();
		DatabaseTableData table_data = database_service.get_table_data(table_name);
		String column_names[] = table_data.get_column_names();
		String rows[][] = table_data.get_rows();

		table_model = new DefaultTableModel(rows, column_names) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return column != 0;
			}
		};
		data_table.setModel(table_model);
		apply_column_widths();
		actual_table_name_label.setText("資料表名稱：" + table_name);
		status_label.setText("已載入 " + table_name + "，共 " + rows.length + " 筆資料。");
	}

	private void apply_column_widths() {
		int column_count = data_table.getColumnCount();
		if (column_count == 0) {
			return;
		}
		int available_width = table_scroll_pane == null
				? 1090 : table_scroll_pane.getViewport().getExtentSize().width;
		if (available_width < 200) {
			available_width = 1090;
		}

		int widths[] = new int[column_count];
		int weights[] = new int[column_count];
		int total_width = 0;
		for (int i = 0; i < column_count; i++) {
			String column_name = table_model.getColumnName(i);
			widths[i] = calculate_column_width(i, column_name);
			weights[i] = get_expand_weight(column_name);
			total_width += widths[i];
		}

		if (total_width < available_width) {
			int extra_width = available_width - total_width;
			int total_weight = 0;
			for (int i = 0; i < weights.length; i++) {
				total_weight += weights[i];
			}
			if (total_weight == 0) {
				total_weight = column_count;
				for (int i = 0; i < weights.length; i++) weights[i] = 1;
			}
			int distributed = 0;
			for (int i = 0; i < widths.length; i++) {
				int extra = extra_width * weights[i] / total_weight;
				widths[i] += extra;
				distributed += extra;
			}
			widths[widths.length - 1] += extra_width - distributed;
		}

		for (int i = 0; i < column_count; i++) {
			TableColumn column = data_table.getColumnModel().getColumn(i);
			column.setPreferredWidth(widths[i]);
			column.setWidth(widths[i]);
		}
	}

	private int calculate_column_width(int column_index, String column_name) {
		String name = column_name.toLowerCase();
		int minimum = get_minimum_width(name);
		int maximum = get_maximum_width(name);
		FontMetrics body_metrics = data_table.getFontMetrics(data_table.getFont());
		FontMetrics header_metrics = data_table.getTableHeader().getFontMetrics(
				data_table.getTableHeader().getFont());
		int width = header_metrics.stringWidth(column_name) + 24;
		for (int row = 0; row < table_model.getRowCount(); row++) {
			Object value = table_model.getValueAt(row, column_index);
			if (value != null) {
				width = Math.max(width,
						body_metrics.stringWidth(value.toString()) + 18);
			}
		}
		return Math.max(minimum, Math.min(width, maximum));
	}

	private int get_minimum_width(String name) {
		if ("id".equals(name)) return 45;
		if (name.endsWith("_id")) return 75;
		if (is_description_column(name)) return 260;
		if (is_name_column(name)) return 125;
		if (name.contains("type") || name.contains("trigger")) return 110;
		if (is_number_column(name)) return 75;
		return 95;
	}

	private int get_maximum_width(String name) {
		if ("id".equals(name)) return 55;
		if (name.endsWith("_id")) return 170;
		if (is_description_column(name)) return 450;
		if (is_name_column(name)) return 210;
		if (name.contains("type") || name.contains("trigger")) return 180;
		if (is_number_column(name)) return 180;
		return 220;
	}

	private int get_expand_weight(String column_name) {
		String name = column_name.toLowerCase();
		if (is_description_column(name)) return 6;
		if (is_name_column(name)) return 3;
		if (name.contains("type") || name.contains("trigger")) return 2;
		if ("id".equals(name) || name.endsWith("_id") || is_number_column(name)) return 0;
		return 1;
	}

	private boolean is_description_column(String name) {
		return name.contains("description") || name.contains("message")
				|| name.contains("content") || name.contains("note");
	}

	private boolean is_name_column(String name) {
		return "name".equals(name) || name.endsWith("_name")
				|| name.contains("title");
	}

	private boolean is_number_column(String name) {
		return name.contains("level") || name.contains("quantity")
				|| name.contains("stack") || name.contains("price")
				|| name.contains("rate") || name.contains("percent")
				|| name.contains("power") || name.contains("cost")
				|| name.contains("slot") || name.contains("priority")
				|| name.startsWith("base_") || name.startsWith("current_")
				|| "equipped".equals(name);
	}

	private void add_empty_row() {
		if (table_model == null || table_model.getColumnCount() == 0) {
			return;
		}
		Object empty_row[] = new Object[table_model.getColumnCount()];
		table_model.addRow(empty_row);
		int new_row = table_model.getRowCount() - 1;
		data_table.setRowSelectionInterval(new_row, new_row);
		status_label.setText("請填寫新資料，再按「儲存選取列」。id 會由資料庫自動產生。");
	}

	private void save_selected_row() {
		int selected_row = data_table.getSelectedRow();
		if (selected_row < 0) {
			MedievalDialog.show_message(this, "請先選擇要儲存的資料列。");
			return;
		}

		String column_names[] = new String[table_model.getColumnCount()];
		String values[] = new String[table_model.getColumnCount()];
		for (int i = 0; i < table_model.getColumnCount(); i++) {
			column_names[i] = table_model.getColumnName(i);
			Object value = table_model.getValueAt(selected_row, i);
			if (value != null) {
				values[i] = value.toString();
			}
		}

		String table_name = get_selected_table_name();
		boolean success;
		try {
			success = database_service.save_row(table_name, column_names, values);
		} catch (NumberFormatException e) {
			success = false;
		}

		if (success) {
			load_selected_table();
			status_label.setText("資料儲存成功。");
		} else {
			MedievalDialog.show_message(this, "資料儲存失敗，請檢查欄位內容。");
		}
	}

	private void delete_selected_row() {
		int selected_row = data_table.getSelectedRow();
		if (selected_row < 0) {
			MedievalDialog.show_message(this, "請先選擇要刪除的資料列。");
			return;
		}

		Object id_value = table_model.getValueAt(selected_row, 0);
		if (id_value == null || id_value.toString().trim().equals("")) {
			table_model.removeRow(selected_row);
			status_label.setText("尚未儲存的空白列已移除。");
			return;
		}

		int answer = MedievalDialog.show_confirm_dialog(this, "確定要刪除這筆資料嗎？",
				"刪除確認", JOptionPane.YES_NO_OPTION);
		if (answer != JOptionPane.YES_OPTION) {
			return;
		}

		int id = Integer.parseInt(id_value.toString());
		String table_name = get_selected_table_name();
		if (database_service.delete_row(table_name, id)) {
			load_selected_table();
			status_label.setText("資料刪除成功。");
		} else {
			MedievalDialog.show_message(this, "資料刪除失敗。");
		}
	}

	private String get_selected_table_name() {
		int selected_index = table_selector.getSelectedIndex();
		String table_names[] = database_service.get_table_names();
		if (selected_index < 0 || selected_index >= table_names.length) {
			return "";
		}
		return table_names[selected_index];
	}
}
