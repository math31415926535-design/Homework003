package controller;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import model.account.Member;
import util.DbConnection;

/**
 * 管理員用的技能建立器：不用直接寫 SQL，也能新增資料驅動技能。
 */
public class SkillCreateUi extends JFrame {
	private static final long serialVersionUID = 1L;

	private Member member;
	private JTextField skill_name_field;
	private JComboBox<String> skill_type_box;
	private JTextField base_power_field;
	private JTextField scaling_field;
	private JTextField mp_cost_field;
	private JTextArea description_area;
	private JComboBox<Option> effect_box;
	private JComboBox<String> effect_target_box;
	private JTextField effect_param_name_1;
	private JTextField effect_param_value_1;
	private JComboBox<String> effect_param_type_1;
	private JTextField effect_param_name_2;
	private JTextField effect_param_value_2;
	private JComboBox<String> effect_param_type_2;
	private JComboBox<Option> buff_box_1;
	private JComboBox<Option> buff_effect_box_1;
	private JTextField buff_duration_1;
	private JTextField buff_param_name_1;
	private JTextField buff_param_value_1;
	private JComboBox<String> buff_param_type_1;
	private JComboBox<Option> buff_box_2;
	private JComboBox<Option> buff_effect_box_2;
	private JTextField buff_duration_2;
	private JTextField buff_param_name_2;
	private JTextField buff_param_value_2;
	private JComboBox<String> buff_param_type_2;
	private JComboBox<String> owner_type_box;
	private JComboBox<Option> profession_box;
	private JTextField learn_level_field;
	private JLabel next_id_label;

	public SkillCreateUi(Member member) {
		if (member == null || !member.is_admin()) {
			throw new IllegalArgumentException("技能建立器僅限管理員。");
		}
		this.member = member;
		create_ui();
		load_options();
		refresh_next_id();
		MedievalTheme.finish(this);
	}

	private void create_ui() {
		setTitle("技能建立器");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(55, 25, 1180, 760);
		setResizable(false);
		MedievalTheme.MedievalBackgroundPanel root = new MedievalTheme.MedievalBackgroundPanel(185);
		setContentPane(root);

		JLabel title = new JLabel("技能建立器");
		title.setFont(MedievalTheme.font(Font.BOLD, 30));
		title.setHorizontalAlignment(SwingConstants.CENTER);
		title.setBounds(390, 25, 400, 45);
		root.add(title);

		JPanel basic_panel = create_panel("技能基本資料", 35, 85, 350, 575);
		root.add(basic_panel);
		next_id_label = add_label(basic_panel, "新技能代號：", 20, 35, 120, 28);
		skill_name_field = add_field(basic_panel, "技能名稱", 20, 75, 300);
		skill_type_box = add_combo(basic_panel, "技能類型", new String[]{"PHYSICAL", "MAGICAL", "HEAL", "SUPPORT"}, 20, 125, 300);
		base_power_field = add_field(basic_panel, "基礎威力", 20, 175, 140);
		scaling_field = add_field(basic_panel, "屬性倍率%", 180, 175, 140);
		mp_cost_field = add_field(basic_panel, "MP消耗", 20, 225, 140);
		owner_type_box = add_combo(basic_panel, "技能歸屬", new String[]{"通用技能", "職業技能"}, 180, 225, 140);
		profession_box = new JComboBox<Option>();
		profession_box.setBounds(20, 285, 190, 32);
		basic_panel.add(profession_box);
		learn_level_field = add_field(basic_panel, "學習等級", 225, 275, 95);
		JLabel desc_label = add_label(basic_panel, "技能描述", 20, 335, 300, 25);
		description_area = new JTextArea();
		description_area.setLineWrap(true);
		description_area.setWrapStyleWord(true);
		JScrollPane desc_scroll = new JScrollPane(description_area);
		desc_scroll.setBounds(20, 365, 300, 130);
		basic_panel.add(desc_scroll);
		JLabel hint = new JLabel("新增後圖示會優先使用所選 Effect，否則使用 Buff 圖示。");
		hint.setBounds(20, 510, 310, 25);
		basic_panel.add(hint);

		JPanel effect_panel = create_panel("即時效果 Effect", 415, 85, 340, 575);
		root.add(effect_panel);
		effect_box = new JComboBox<Option>();
		effect_box.setBounds(20, 40, 290, 32);
		effect_panel.add(effect_box);
		effect_target_box = add_combo(effect_panel, "效果目標", new String[]{"ENEMY", "SELF"}, 20, 95, 290);
		add_label(effect_panel, "參數 1", 20, 150, 120, 24);
		effect_param_name_1 = add_field(effect_panel, "名稱", 20, 180, 130);
		effect_param_type_1 = add_combo(effect_panel, "型別", new String[]{"DOUBLE", "INT", "STRING"}, 170, 180, 140);
		effect_param_value_1 = add_field(effect_panel, "數值", 20, 230, 290);
		add_label(effect_panel, "參數 2", 20, 285, 120, 24);
		effect_param_name_2 = add_field(effect_panel, "名稱", 20, 315, 130);
		effect_param_type_2 = add_combo(effect_panel, "型別", new String[]{"DOUBLE", "INT", "STRING"}, 170, 315, 140);
		effect_param_value_2 = add_field(effect_panel, "數值", 20, 365, 290);
		JTextArea effect_hint = new JTextArea("選擇 Effect 後會自動帶入：\n"
				+ "・參數名稱\n"
				+ "・參數型別\n\n"
				+ "使用者只需要填寫數值。\n"
				+ "【尚未接入】代表目前戰鬥流程還不會完整執行。");
		effect_hint.setEditable(false);
		effect_hint.setBounds(20, 430, 290, 110);
		effect_panel.add(effect_hint);

		JPanel buff_panel = create_panel("附加狀態 Buff", 785, 85, 350, 575);
		root.add(buff_panel);
		create_buff_block(buff_panel, 1, 35);
		create_buff_block(buff_panel, 2, 295);

		JButton save_button = new JButton("建立技能");
		save_button.setBounds(390, 675, 180, 42);
		save_button.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) { save_skill(); }
		});
		root.add(save_button);

		JButton database_button = new JButton("回資料庫管理");
		database_button.setBounds(595, 675, 180, 42);
		database_button.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				new DatabaseManagementUi(member).setVisible(true);
				dispose();
			}
		});
		root.add(database_button);

		register_auto_fill_events();
		set_fixed_parameter_fields();
	}

	private JPanel create_panel(String title, int x, int y, int w, int h) {
		JPanel panel = new JPanel();
		panel.setLayout(null);
		panel.setBounds(x, y, w, h);
		panel.setBorder(BorderFactory.createTitledBorder(title));
		return panel;
	}

	private JLabel add_label(JPanel panel, String text, int x, int y, int w, int h) {
		JLabel label = new JLabel(text);
		label.setBounds(x, y, w, h);
		panel.add(label);
		return label;
	}

	private JTextField add_field(JPanel panel, String title, int x, int y, int w) {
		JLabel label = new JLabel(title);
		label.setBounds(x, y - 24, w, 22);
		panel.add(label);
		JTextField field = new JTextField();
		field.setBounds(x, y, w, 32);
		panel.add(field);
		return field;
	}

	private JComboBox<String> add_combo(JPanel panel, String title, String values[], int x, int y, int w) {
		JLabel label = new JLabel(title);
		label.setBounds(x, y - 24, w, 22);
		panel.add(label);
		JComboBox<String> box = new JComboBox<String>(values);
		box.setBounds(x, y, w, 32);
		panel.add(box);
		return box;
	}

	private void create_buff_block(JPanel panel, int number, int y) {
		add_label(panel, "Buff " + number, 20, y - 25, 120, 24);
		JComboBox<Option> buff_box = new JComboBox<Option>();
		buff_box.setBounds(20, y, 300, 32);
		panel.add(buff_box);
		JComboBox<Option> buff_effect_box = new JComboBox<Option>();
		buff_effect_box.setBounds(20, y + 50, 300, 32);
		panel.add(buff_effect_box);
		JTextField duration = add_field(panel, "持續回合", 20, y + 120, 90);
		JTextField param_name = add_field(panel, "參數名稱", 125, y + 120, 90);
		JComboBox<String> param_type = add_combo(panel, "型別", new String[]{"DOUBLE", "INT", "STRING"}, 230, y + 120, 90);
		JTextField param_value = add_field(panel, "參數值", 20, y + 170, 300);
		if (number == 1) {
			buff_box_1 = buff_box; buff_effect_box_1 = buff_effect_box; buff_duration_1 = duration;
			buff_param_name_1 = param_name; buff_param_type_1 = param_type; buff_param_value_1 = param_value;
		} else {
			buff_box_2 = buff_box; buff_effect_box_2 = buff_effect_box; buff_duration_2 = duration;
			buff_param_name_2 = param_name; buff_param_type_2 = param_type; buff_param_value_2 = param_value;
		}
	}

	private void load_options() {
		Connection conn = DbConnection.get_db();
		if (conn == null) return;
		load_effect_combo(conn);
		load_combo(buff_box_1, conn, "select buff_id,buff_name from buff order by id", true);
		load_combo(buff_box_2, conn, "select buff_id,buff_name from buff order by id", true);
		load_buff_effect_combo(buff_effect_box_1, "");
		load_buff_effect_combo(buff_effect_box_2, "");
		load_combo(profession_box, conn, "select profession_id,profession_name from profession order by id", true);
		update_effect_parameter_fields();
		update_buff_parameter_fields(buff_box_1, buff_effect_box_1,
				buff_duration_1, buff_param_name_1, buff_param_type_1, buff_param_value_1);
		update_buff_parameter_fields(buff_box_2, buff_effect_box_2,
				buff_duration_2, buff_param_name_2, buff_param_type_2, buff_param_value_2);
	}

	private void load_combo(JComboBox<Option> box, Connection conn, String sql, boolean has_empty) {
		box.removeAllItems();
		if (has_empty) box.addItem(new Option("", "不使用 / 不指定"));
		try {
			Statement st = conn.createStatement();
			ResultSet rs = st.executeQuery(sql);
			while (rs.next()) {
				box.addItem(new Option(rs.getString(1), rs.getString(2)));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	private void load_effect_combo(Connection conn) {
		effect_box.removeAllItems();
		effect_box.addItem(new Option("", "不使用 Effect"));
		try {
			Statement st = conn.createStatement();
			ResultSet rs = st.executeQuery(
					"select effect_id,effect_name,effect_type from effect order by id");
			while (rs.next()) {
				String effect_id = rs.getString(1);
				String effect_name = rs.getString(2);
				String effect_type = rs.getString(3);
				effect_box.addItem(new Option(effect_id,
						effect_name + "　" + effect_support_text(effect_type),
						effect_type));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	private void load_buff_effect_combo(JComboBox<Option> box, String buff_id) {
		box.removeAllItems();
		box.addItem(new Option("", "不使用 / 不指定"));
		if (buff_id == null || buff_id.equals("")) return;
		Connection conn = DbConnection.get_db();
		if (conn == null) return;
		try {
			PreparedStatement ps = conn.prepareStatement(
					"select buff_effect_id,buff_effect_name,effect_type "
					+ "from buff_effect where buff_id=? order by id");
			ps.setString(1, buff_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				box.addItem(new Option(rs.getString(1), rs.getString(2),
						rs.getString(3)));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	private void register_auto_fill_events() {
		effect_box.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				update_effect_parameter_fields();
			}
		});
		buff_box_1.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				Option buff = selected(buff_box_1);
				load_buff_effect_combo(buff_effect_box_1, buff == null ? "" : buff.id);
				update_buff_parameter_fields(buff_box_1, buff_effect_box_1,
						buff_duration_1, buff_param_name_1, buff_param_type_1, buff_param_value_1);
			}
		});
		buff_effect_box_1.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				update_buff_parameter_fields(buff_box_1, buff_effect_box_1,
						buff_duration_1, buff_param_name_1, buff_param_type_1, buff_param_value_1);
			}
		});
		buff_box_2.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				Option buff = selected(buff_box_2);
				load_buff_effect_combo(buff_effect_box_2, buff == null ? "" : buff.id);
				update_buff_parameter_fields(buff_box_2, buff_effect_box_2,
						buff_duration_2, buff_param_name_2, buff_param_type_2, buff_param_value_2);
			}
		});
		buff_effect_box_2.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				update_buff_parameter_fields(buff_box_2, buff_effect_box_2,
						buff_duration_2, buff_param_name_2, buff_param_type_2, buff_param_value_2);
			}
		});
	}

	private void set_fixed_parameter_fields() {
		effect_param_name_1.setEditable(false);
		effect_param_name_2.setEditable(false);
		buff_param_name_1.setEditable(false);
		buff_param_name_2.setEditable(false);
		effect_param_type_1.setEnabled(false);
		effect_param_type_2.setEnabled(false);
		buff_param_type_1.setEnabled(false);
		buff_param_type_2.setEnabled(false);
	}

	private void update_effect_parameter_fields() {
		Option effect = selected(effect_box);
		ParamSpec specs[] = effect_specs(effect == null ? "" : effect.extra);
		apply_param_spec(effect_param_name_1, effect_param_type_1,
				effect_param_value_1, specs.length > 0 ? specs[0] : null);
		apply_param_spec(effect_param_name_2, effect_param_type_2,
				effect_param_value_2, specs.length > 1 ? specs[1] : null);
	}

	private void update_buff_parameter_fields(JComboBox<Option> buff_box,
			JComboBox<Option> buff_effect_box, JTextField duration_field,
			JTextField name_field, JComboBox<String> type_box,
			JTextField value_field) {
		Option buff = selected(buff_box);
		Option buff_effect = selected(buff_effect_box);
		boolean has_buff = buff != null && !buff.id.equals("");
		duration_field.setEnabled(has_buff);
		if (!has_buff) duration_field.setText("");
		ParamSpec spec = buff_spec(buff == null ? "" : buff.id,
				buff_effect == null ? "" : buff_effect.extra);
		apply_param_spec(name_field, type_box, value_field, spec);
	}

	private void apply_param_spec(JTextField name_field, JComboBox<String> type_box,
			JTextField value_field, ParamSpec spec) {
		if (spec == null) {
			name_field.setText("");
			value_field.setText("");
			value_field.setEnabled(false);
			type_box.setSelectedItem("DOUBLE");
			return;
		}
		if (!spec.name.equals(name_field.getText())) {
			value_field.setText("");
		}
		name_field.setText(spec.name);
		type_box.setSelectedItem(spec.type);
		value_field.setEnabled(true);
	}

	private ParamSpec[] effect_specs(String effect_type) {
		if ("GAIN_ACTION".equals(effect_type)) {
			return new ParamSpec[] { new ParamSpec("action_percent", "DOUBLE") };
		}
		if ("MULTI_HIT".equals(effect_type)) {
			return new ParamSpec[] {
					new ParamSpec("hit_count", "INT"),
					new ParamSpec("hit_percent_1", "DOUBLE") };
		}
		if ("PHYSICAL_PENETRATION".equals(effect_type)
				|| "CRITICAL_RATE_BONUS".equals(effect_type)
				|| "RECOVER_HP_BY_DAMAGE".equals(effect_type)
				|| "BREAK_SHIELD".equals(effect_type)
				|| "REDUCE_ACTION".equals(effect_type)) {
			return new ParamSpec[] { new ParamSpec("percent", "DOUBLE") };
		}
		if ("EXECUTE".equals(effect_type)) {
			return new ParamSpec[] {
					new ParamSpec("hp_percent_limit", "DOUBLE"),
					new ParamSpec("hp_value_limit", "INT") };
		}
		if ("COST_HP".equals(effect_type)) {
			return new ParamSpec[] {
					new ParamSpec("cost_current_hp_percent", "DOUBLE") };
		}
		if ("RECOVER_HP".equals(effect_type) || "RECOVER_MP".equals(effect_type)
				|| "ADD_SHIELD".equals(effect_type)
				|| "COST_MP".equals(effect_type)) {
			return new ParamSpec[] { new ParamSpec("flat_value", "INT") };
		}
		if ("CLEANSE".equals(effect_type) || "DISPEL".equals(effect_type)) {
			return new ParamSpec[] { new ParamSpec("count", "INT") };
		}
		return new ParamSpec[0];
	}

	private ParamSpec buff_spec(String buff_id, String effect_type) {
		if (buff_id == null || buff_id.equals("")) return null;
		if ("ADD_SHIELD".equals(effect_type)) {
			return new ParamSpec("flat_value", "INT");
		}
		if ("ACTION_END_GAIN".equals(effect_type)) {
			return new ParamSpec("action_percent", "DOUBLE");
		}
		if ("STAT_MULTIPLY".equals(effect_type)
				|| "NEXT_ATTACK_DAMAGE".equals(effect_type)
				|| "CRITICAL_RATE_BONUS".equals(effect_type)) {
			return new ParamSpec("percent", "DOUBLE");
		}
		if ("DAMAGE_REFLECTION".equals(effect_type)) {
			return new ParamSpec("reflect_percent", "DOUBLE");
		}
		return null;
	}

	private String effect_support_text(String effect_type) {
		if ("GAIN_ACTION".equals(effect_type)
				|| "MULTI_HIT".equals(effect_type)
				|| "PHYSICAL_PENETRATION".equals(effect_type)
				|| "CRITICAL_RATE_BONUS".equals(effect_type)
				|| "EXECUTE".equals(effect_type)) {
			return "【已支援】";
		}
		if ("DEAL_DAMAGE".equals(effect_type)
				|| "RECOVER_HP".equals(effect_type)
				|| "RECOVER_HP_BY_DAMAGE".equals(effect_type)
				|| "ADD_SHIELD".equals(effect_type)
				|| "APPLY_BUFF".equals(effect_type)
				|| "APPLY_DEBUFF".equals(effect_type)
				|| "COST_MP".equals(effect_type)) {
			return "【部分支援】";
		}
		return "【尚未接入】";
	}

	private void refresh_next_id() {
		next_id_label.setText("新技能代號：" + get_next_skill_id());
	}

	private String get_next_skill_id() {
		Connection conn = DbConnection.get_db();
		int max = 0;
		try {
			Statement st = conn.createStatement();
			ResultSet rs = st.executeQuery("select skill_id from skill");
			while (rs.next()) {
				String id = rs.getString(1);
				if (id != null && id.length() > 1 && id.startsWith("S")) {
					try { max = Math.max(max, Integer.parseInt(id.substring(1))); }
					catch (NumberFormatException e) {}
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return "S" + String.format("%03d", max + 1);
	}

	private void save_skill() {
		String skill_name = skill_name_field.getText().trim();
		if (skill_name.equals("")) {
			MedievalDialog.show_message(this, "請輸入技能名稱。");
			return;
		}
		Connection conn = DbConnection.get_db();
		if (conn == null) {
			MedievalDialog.show_message(this, "資料庫連線失敗。");
			return;
		}
		try {
			conn.setAutoCommit(false);
			String skill_id = get_next_skill_id();
			PreparedStatement ps = conn.prepareStatement("insert into skill"
					+ "(skill_id,skill_name,description,skill_type,base_power,scaling_percent,mp_cost)"
					+ " values(?,?,?,?,?,?,?)");
			ps.setString(1, skill_id);
			ps.setString(2, skill_name);
			ps.setString(3, description_area.getText().trim());
			ps.setString(4, skill_type_box.getSelectedItem().toString());
			ps.setInt(5, to_int(base_power_field.getText(), 0));
			ps.setDouble(6, to_double(scaling_field.getText(), 0));
			ps.setInt(7, to_int(mp_cost_field.getText(), 0));
			ps.executeUpdate();

			Option effect = selected(effect_box);
			if (effect != null && !effect.id.equals("")) {
				String skill_effect_id = get_next_code(conn, "skill_effect", "skill_effect_id", "SE");
				PreparedStatement se = conn.prepareStatement("insert into skill_effect"
						+ "(skill_effect_id,skill_id,effect_id,effect_order,target_type) values(?,?,?,?,?)");
				se.setString(1, skill_effect_id); se.setString(2, skill_id); se.setString(3, effect.id);
				se.setInt(4, 1); se.setString(5, effect_target_box.getSelectedItem().toString());
				se.executeUpdate();
				save_effect_param(conn, skill_effect_id, effect_param_name_1.getText(),
						effect_param_type_1.getSelectedItem().toString(), effect_param_value_1.getText());
				save_effect_param(conn, skill_effect_id, effect_param_name_2.getText(),
						effect_param_type_2.getSelectedItem().toString(), effect_param_value_2.getText());
			}

			save_buff_block(conn, skill_id, buff_box_1, buff_effect_box_1, buff_duration_1,
					buff_param_name_1, buff_param_type_1, buff_param_value_1);
			save_buff_block(conn, skill_id, buff_box_2, buff_effect_box_2, buff_duration_2,
					buff_param_name_2, buff_param_type_2, buff_param_value_2);

			if (owner_type_box.getSelectedItem().toString().equals("職業技能")) {
				Option profession = selected(profession_box);
				if (profession != null && !profession.id.equals("")) {
					PreparedStatement prof = conn.prepareStatement(
							"insert into profession_skill(profession_id,skill_id,learn_level) values(?,?,?)");
					prof.setString(1, profession.id); prof.setString(2, skill_id);
					prof.setInt(3, to_int(learn_level_field.getText(), 1));
					prof.executeUpdate();
				}
			}
			conn.commit();
			MedievalDialog.show_message(this, "技能建立完成：" + skill_id + "　" + skill_name);
			clear_form();
			refresh_next_id();
		} catch (Exception e) {
			try { conn.rollback(); } catch (SQLException ex) {}
			e.printStackTrace();
			MedievalDialog.show_message(this, "建立失敗，請檢查輸入內容。\n" + e.getMessage());
		} finally {
			try { conn.setAutoCommit(true); } catch (SQLException e) {}
		}
	}

	private void save_buff_block(Connection conn, String skill_id, JComboBox<Option> buff_box,
			JComboBox<Option> effect_box, JTextField duration_field, JTextField name_field,
			JComboBox<String> type_box, JTextField value_field) throws SQLException {
		Option buff = selected(buff_box);
		if (buff == null || buff.id.equals("")) return;
		PreparedStatement sb = conn.prepareStatement(
				"insert into skill_buff(skill_id,buff_id,duration_turn) values(?,?,?)");
		sb.setString(1, skill_id); sb.setString(2, buff.id);
		sb.setInt(3, to_int(duration_field.getText(), 1));
		sb.executeUpdate();
		Option buff_effect = selected(effect_box);
		if (buff_effect == null || buff_effect.id.equals("")) return;
		String param_name = name_field.getText().trim();
		String param_value = value_field.getText().trim();
		if (param_name.equals("") || param_value.equals("")) return;
		PreparedStatement ps = conn.prepareStatement("insert into skill_buff_parameter"
				+ "(skill_id,buff_id,parameter_name,parameter_type,parameter_value,buff_effect_id)"
				+ " values(?,?,?,?,?,?)");
		ps.setString(1, skill_id); ps.setString(2, buff.id); ps.setString(3, param_name);
		ps.setString(4, type_box.getSelectedItem().toString()); ps.setString(5, param_value);
		ps.setString(6, buff_effect.id); ps.executeUpdate();
	}

	private void save_effect_param(Connection conn, String skill_effect_id, String name,
			String type, String value) throws SQLException {
		if (name == null || value == null) return;
		name = name.trim(); value = value.trim();
		if (name.equals("") || value.equals("")) return;
		PreparedStatement ps = conn.prepareStatement("insert into skill_effect_parameter"
				+ "(skill_effect_id,parameter_name,parameter_type,parameter_value) values(?,?,?,?)");
		ps.setString(1, skill_effect_id); ps.setString(2, name); ps.setString(3, type); ps.setString(4, value);
		ps.executeUpdate();
	}

	private String get_next_code(Connection conn, String table_name, String column_name,
			String prefix) throws SQLException {
		int max = 0;
		Statement st = conn.createStatement();
		ResultSet rs = st.executeQuery("select " + column_name + " from " + table_name);
		while (rs.next()) {
			String id = rs.getString(1);
			if (id != null && id.startsWith(prefix)) {
				try { max = Math.max(max, Integer.parseInt(id.substring(prefix.length()))); }
				catch (NumberFormatException e) {}
			}
		}
		return prefix + String.format("%03d", max + 1);
	}

	private Option selected(JComboBox<Option> box) {
		Object value = box.getSelectedItem();
		return value instanceof Option ? (Option) value : null;
	}

	private int to_int(String text, int default_value) {
		try { return Integer.parseInt(text.trim()); } catch (Exception e) { return default_value; }
	}

	private double to_double(String text, double default_value) {
		try { return Double.parseDouble(text.trim()); } catch (Exception e) { return default_value; }
	}

	private void clear_form() {
		skill_name_field.setText(""); base_power_field.setText(""); scaling_field.setText("");
		mp_cost_field.setText(""); description_area.setText("");
		effect_param_name_1.setText(""); effect_param_value_1.setText("");
		effect_param_name_2.setText(""); effect_param_value_2.setText("");
		buff_duration_1.setText(""); buff_param_name_1.setText(""); buff_param_value_1.setText("");
		buff_duration_2.setText(""); buff_param_name_2.setText(""); buff_param_value_2.setText("");
		effect_box.setSelectedIndex(0);
		buff_box_1.setSelectedIndex(0);
		buff_box_2.setSelectedIndex(0);
	}

	private static class Option {
		String id;
		String name;
		String extra;
		Option(String id, String name) { this.id = id == null ? "" : id; this.name = name == null ? "" : name; }
		Option(String id, String name, String extra) {
			this(id, name);
			this.extra = extra == null ? "" : extra;
		}
		@Override public String toString() {
			if (id.equals("")) return name;
			return name + "（" + id + "）";
		}
	}

	private static class ParamSpec {
		String name;
		String type;
		ParamSpec(String name, String type) {
			this.name = name;
			this.type = type;
		}
	}
}
