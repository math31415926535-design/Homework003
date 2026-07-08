package controller;

import java.awt.Font;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import model.account.Member;
import model.character.Character;
import model.character.Profession;
import model.skill.Skill;
import service.impl.MemberServiceImpl;
import service.impl.TraitServiceImpl;
import util.DbConnection;

public class CharacterCreateUi extends JFrame {
	private static final long serialVersionUID = 1L;

	private Member member;
	private Profession professions[];
	private Profession selected_profession;
	private JTextField name_field;
	private JTextArea attribute_detail;
	private DefaultListModel<SkillEntry> skill_model =
			new DefaultListModel<SkillEntry>();
	private JList<SkillEntry> skill_list = new JList<SkillEntry>(skill_model);
	private JTextPane skill_detail;
	private JButton profession_buttons[];
	private MemberServiceImpl member_service = new MemberServiceImpl();
	private TraitServiceImpl trait_service = new TraitServiceImpl();

	public CharacterCreateUi(Member member) {
		this.member = member;
		professions = member_service.load_professions();
		create_ui();
		if (professions.length > 0) {
			select_profession(0);
		}
	}

	private void create_ui() {
		setTitle("創建角色");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(35, 20, 1240, 840);
		setResizable(false);
		MedievalTheme.MedievalBackgroundPanel root =
				new MedievalTheme.MedievalBackgroundPanel(190);
		setContentPane(root);

		JLabel title = new JLabel("締結你的冒險者契約");
		title.setFont(MedievalTheme.font(Font.BOLD, 32));
		title.setHorizontalAlignment(SwingConstants.CENTER);
		title.setBounds(370, 20, 500, 50);
		root.add(title);

		JLabel welcome = new JLabel(member.get_name() + "，請為角色命名並選擇職業");
		welcome.setHorizontalAlignment(SwingConstants.CENTER);
		welcome.setBounds(370, 70, 500, 28);
		root.add(welcome);

		JPanel panel = new JPanel();
		panel.setLayout(null);
		panel.setBounds(40, 115, 1150, 610);
		root.add(panel);

		JLabel name_label = new JLabel("角色名稱");
		name_label.setFont(MedievalTheme.font(Font.BOLD, 16));
		name_label.setBounds(35, 25, 90, 38);
		panel.add(name_label);
		name_field = new JTextField();
		name_field.setBounds(125, 25, 250, 38);
		panel.add(name_field);

		JLabel profession_label = new JLabel("選擇職業");
		profession_label.setFont(MedievalTheme.font(Font.BOLD, 20));
		profession_label.setBounds(35, 85, 150, 35);
		panel.add(profession_label);

		profession_buttons = new JButton[professions.length];
		for (int i = 0; i < professions.length; i++) {
			final int index = i;
			JButton button = new JButton(professions[i].get_profession_name());
			button.setIcon(GameIconRegistry.profession(
					professions[i].get_profession_id(), 42));
			button.setIconTextGap(8);
			button.setBounds(35 + (i % 2) * 135, 135 + (i / 2) * 66, 125, 52);
			button.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					select_profession(index);
				}
			});
			profession_buttons[i] = button;
			panel.add(button);
		}

		JLabel attribute_label = new JLabel("職業屬性與特性");
		attribute_label.setFont(MedievalTheme.font(Font.BOLD, 18));
		attribute_label.setHorizontalAlignment(SwingConstants.CENTER);
		attribute_label.setBounds(305, 85, 335, 30);
		panel.add(attribute_label);

		attribute_detail = new JTextArea();
		attribute_detail.setEditable(false);
		attribute_detail.setLineWrap(true);
		attribute_detail.setWrapStyleWord(true);
		JScrollPane detail_scroll = new JScrollPane(attribute_detail);
		detail_scroll.setBounds(305, 120, 335, 360);
		panel.add(detail_scroll);

		JLabel skill_label = new JLabel("可學習職業技能");
		skill_label.setFont(MedievalTheme.font(Font.BOLD, 18));
		skill_label.setHorizontalAlignment(SwingConstants.CENTER);
		skill_label.setBounds(670, 85, 435, 30);
		panel.add(skill_label);

		skill_list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		skill_list.setFixedCellHeight(54);
		skill_list.setCellRenderer(new SkillEntryRenderer());
		skill_list.addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()) show_selected_skill();
			}
		});
		JScrollPane skill_scroll = new JScrollPane(skill_list);
		skill_scroll.setBounds(670, 120, 435, 235);
		panel.add(skill_scroll);

		skill_detail = new JTextPane();
		skill_detail.setEditable(false);
		JScrollPane skill_detail_scroll = new JScrollPane(skill_detail);
		skill_detail_scroll.setBounds(670, 370, 435, 180);
		panel.add(skill_detail_scroll);

		JLabel note = new JLabel("每個角色都會獲得急救、職業入門技能與基礎藥水。");
		note.setHorizontalAlignment(SwingConstants.CENTER);
		note.setBounds(135, 505, 560, 30);
		panel.add(note);

		JButton create_button = new JButton("完成角色創建");
		create_button.setBounds(185, 545, 300, 46);
		create_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				create_character();
			}
		});
		panel.add(create_button);

		JButton back_button = new JButton("返回角色名冊");
		back_button.setBounds(505, 545, 170, 46);
		back_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				new CharacterSelectUi(member).setVisible(true);
				dispose();
			}
		});
		panel.add(back_button);
		MedievalTheme.finish(this);
	}

	private void select_profession(int index) {
		selected_profession = professions[index];
		for (int i = 0; i < profession_buttons.length; i++) {
			profession_buttons[i].setBorder(new LineBorder(
					i == index ? MedievalTheme.GOLD_LIGHT : MedievalTheme.GOLD,
					i == index ? 4 : 2));
		}
		int base[] = base_values(selected_profession.get_profession_id());
		attribute_detail.setText(selected_profession.get_profession_name() + "\n\n"
				+ selected_profession.get_description() + "\n\n"
				+ "基礎值\n"
				+ "HP " + base[0] + "　MP " + base[1] + "\n"
				+ "ATK " + base[2] + "　AP " + base[3] + "\n"
				+ "DEF " + base[4] + "　MDEF " + base[5]
				+ "　SPEED " + base[6] + "\n\n"
				+ "每級成長\n"
				+ "HP +" + selected_profession.get_growth_hp()
				+ "　MP +" + selected_profession.get_growth_mp() + "\n"
				+ "ATK +" + selected_profession.get_growth_atk()
				+ "　AP +" + selected_profession.get_growth_ap() + "\n"
				+ "DEF +" + selected_profession.get_growth_def()
				+ "　MDEF +" + selected_profession.get_growth_mdef() + "\n"
				+ "SPEED +" + selected_profession.get_growth_speed() + "\n\n"
				+ "職業特性：\n"
				+ profession_trait_text(
						selected_profession.get_profession_id()) + "\n\n"
				+ "額外屬性：\n"
				+ extra_attribute_text(selected_profession.get_profession_id()));
		attribute_detail.setCaretPosition(0);
		load_profession_skill_list(selected_profession.get_profession_id());
	}

	private int[] base_values(String profession_id) {
		if ("E002".equals(profession_id)) return new int[] {300, 300, 15, 60, 20, 35, 100};
		if ("E003".equals(profession_id)) return new int[] {350, 120, 45, 20, 25, 20, 120};
		if ("E004".equals(profession_id)) return new int[] {470, 150, 28, 45, 45, 50, 92};
		if ("E005".equals(profession_id)) return new int[] {365, 130, 48, 22, 28, 25, 118};
		if ("E006".equals(profession_id)) return new int[] {330, 280, 18, 55, 26, 35, 98};
		return new int[] {500, 80, 50, 10, 40, 28, 100};
	}

	private String extra_attribute_text(String profession_id) {
		String physical_penetration = "0% + 0";
		String critical_rate = "0%";
		String physical_lifesteal = "0%";
		String damage_reflection = "0%";
		if ("E001".equals(profession_id)) {
			physical_lifesteal = "0%～18%";
		} else if ("E003".equals(profession_id)) {
			critical_rate = "25%";
		} else if ("E005".equals(profession_id)) {
			physical_penetration = "10% + 0";
			critical_rate = "10%";
		}
		return "物理穿透：" + physical_penetration + "\n"
				+ "爆擊機率：" + critical_rate + "\n"
				+ "物理吸血：" + physical_lifesteal + "\n"
				+ "反傷：" + damage_reflection;
	}

	private String profession_trait_text(String profession_id) {
		model.trait.Trait traits[] = trait_service.load_profession_traits(
				profession_id);
		String out = "";
		for (int i = 0; i < traits.length; i++) {
			String effect_type = traits[i].get_effect_type();
			if ("ADD_CRITICAL_RATE".equals(effect_type)
					|| "ADD_PHYSICAL_PENETRATION_PERCENT".equals(effect_type)) {
				continue;
			}
			if (!out.equals("")) out += "\n";
			out += "【" + traits[i].get_trait_name() + "】"
					+ traits[i].get_description();
		}
		return out.equals("") ? "無" : out;
	}

	private void load_profession_skill_list(String profession_id) {
		skill_model.removeAllElements();
		Connection conn = DbConnection.get_db();
		if (conn == null) {
			skill_detail.setText("無法讀取技能資料");
			return;
		}
		try {
			PreparedStatement ps = conn.prepareStatement(
					"select ps.learn_level,s.* "
					+ "from profession_skill ps join skill s "
					+ "on ps.skill_id=s.skill_id "
					+ "where ps.profession_id=? "
					+ "order by ps.learn_level,ps.id");
			ps.setString(1, profession_id);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				Skill skill = new Skill();
				skill.set_id(rs.getInt("id"));
				skill.set_skill_id(rs.getString("skill_id"));
				skill.set_skill_name(rs.getString("skill_name"));
				skill.set_description(rs.getString("description"));
				skill.set_skill_type(rs.getString("skill_type"));
				skill.set_base_power(rs.getInt("base_power"));
				skill.set_scaling_percent(rs.getDouble("scaling_percent"));
				skill.set_mp_cost(rs.getInt("mp_cost"));
				skill_model.addElement(new SkillEntry(
						rs.getInt("learn_level"), skill));
			}
		} catch (SQLException e) {
			e.printStackTrace();
			skill_detail.setText("無法讀取技能資料");
			return;
		}
		if (skill_model.getSize() > 0) {
			skill_list.setSelectedIndex(0);
		} else {
			skill_detail.setText("這個職業目前沒有可學習技能。");
		}
	}

	private void show_selected_skill() {
		SkillEntry entry = skill_list.getSelectedValue();
		if (entry == null) {
			skill_detail.setText("請選擇技能查看詳細資料。");
			return;
		}
		int base[] = base_values(selected_profession.get_profession_id());
		skill_detail.setText("學習等級：Lv" + entry.learn_level + "\n"
				+ SkillUiSupport.create_skill_detail(
						entry.skill, base[2], base[3], null));
		skill_detail.setCaretPosition(0);
	}

	private void create_character() {
		if (name_field.getText().trim().equals("")) {
			MedievalDialog.show_message(this, "請輸入角色名稱。");
			return;
		}
		if (selected_profession == null) {
			MedievalDialog.show_message(this, "請選擇職業。");
			return;
		}
		Character character = member_service.create_character(member.get_id(),
				name_field.getText(), selected_profession.get_profession_id());
		if (character == null) {
			MedievalDialog.show_message(this, "角色建立失敗，請確認資料庫連線。");
			return;
		}
		new CharacterSelectUi(member, character).setVisible(true);
		dispose();
	}

	private static class SkillEntry {
		int learn_level;
		Skill skill;
		SkillEntry(int learn_level, Skill skill) {
			this.learn_level = learn_level;
			this.skill = skill;
		}
		@Override public String toString() {
			return "Lv" + learn_level + "　"
					+ skill.get_skill_name() + "　MP "
					+ skill.get_mp_cost();
		}
	}

	private static class SkillEntryRenderer extends DefaultListCellRenderer {
		private static final long serialVersionUID = 1L;
		@Override
		public Component getListCellRendererComponent(JList<?> list,
				Object value, int index, boolean selected,
				boolean focus) {
			JLabel label = (JLabel) super.getListCellRendererComponent(
					list, value, index, selected, focus);
			if (value instanceof SkillEntry) {
				SkillEntry entry = (SkillEntry) value;
				label.setText(entry.toString());
				label.setIcon(GameIconRegistry.skill(
						entry.skill.get_skill_id(), 42));
				label.setIconTextGap(8);
				label.setFont(MedievalTheme.font(Font.PLAIN, 15));
			}
			return label;
		}
	}
}
