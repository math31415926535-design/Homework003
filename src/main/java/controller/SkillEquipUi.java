package controller;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.DefaultListModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import model.character.Character;
import model.skill.ProfessionSkill;
import model.skill.Skill;
import service.impl.BattleServiceImpl;

public class SkillEquipUi extends JFrame {
	private static final long serialVersionUID = 1L;

	private GameHomeParent game_home_ui;
	private Character character;
	private BattleServiceImpl battle_service = new BattleServiceImpl();
	private Skill learned_skills[] = new Skill[0];
	private Skill equipped_skills[] = new Skill[0];
	private DefaultListModel<String> learned_model = new DefaultListModel<String>();
	private DefaultListModel<String> equipped_model = new DefaultListModel<String>();
	private JList<String> learned_list = new JList<String>(learned_model);
	private JList<String> equipped_list = new JList<String>(equipped_model);
	private JLabel slot_label;
	private JTextPane skill_detail;
	private boolean configuration_changed;

	public SkillEquipUi(GameHomeParent game_home_ui, Character character, Skill current_equipped_skills[]) {
		this.game_home_ui = game_home_ui;
		this.character = character;
		equipped_skills = copy_skills(current_equipped_skills);
		load_learned_skills();
		sort_equipped_skills();
		create_ui();
		refresh_lists();
		MedievalTheme.finish(this);
	}

	private void load_learned_skills() {
		Skill database_skills[] = battle_service.load_learned_character_skills(character.get_character_id());
		ProfessionSkill profession_skills[] = battle_service
				.load_profession_skills(character.get_profession_id(), character.get_level());
		Skill combined_skills[] = new Skill[database_skills.length + profession_skills.length];
		int skill_count = 0;

		for (int i = 0; i < database_skills.length; i++) {
			combined_skills[skill_count] = database_skills[i];
			skill_count++;
		}
		for (int i = 0; i < profession_skills.length; i++) {
			Skill skill = battle_service.load_skill(profession_skills[i].get_skill_id());
			if (skill != null && !contains_skill(combined_skills, skill_count, skill.get_skill_id())) {
				combined_skills[skill_count] = skill;
				skill_count++;
			}
		}

		learned_skills = new Skill[skill_count];
		for (int i = 0; i < skill_count; i++) {
			learned_skills[i] = combined_skills[i];
		}
	}

	private void create_ui() {
		setTitle("戰鬥外技能配置");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(40, 15, 1180, 720);
		setResizable(false);
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosed(WindowEvent e) {
				if (game_home_ui != null) {
					if (configuration_changed) {
						game_home_ui.apply_equipped_skills(equipped_skills);
					} else {
						game_home_ui.close_child_window();
					}
				}
			}
		});

		JPanel content_pane = new JPanel();
		content_pane.setBackground(new Color(231, 239, 226));
		content_pane.setBorder(new EmptyBorder(10, 10, 10, 10));
		content_pane.setLayout(null);
		setContentPane(content_pane);

		JLabel title = new JLabel(character.get_character_name() + "的技能配置");
		title.setFont(new Font("Microsoft JhengHei", Font.BOLD, 24));
		title.setHorizontalAlignment(SwingConstants.CENTER);
		title.setBounds(350, 15, 480, 35);
		content_pane.add(title);

		JLabel learned_label = new JLabel("已習得技能");
		learned_label.setFont(new Font("Microsoft JhengHei", Font.BOLD, 18));
		learned_label.setHorizontalAlignment(SwingConstants.CENTER);
		learned_label.setBounds(30, 70, 330, 30);
		content_pane.add(learned_label);

		slot_label = new JLabel();
		slot_label.setFont(new Font("Microsoft JhengHei", Font.BOLD, 18));
		slot_label.setHorizontalAlignment(SwingConstants.CENTER);
		slot_label.setBounds(390, 70, 330, 30);
		content_pane.add(slot_label);

		learned_list.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 16));
		learned_list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		learned_list.setFixedCellHeight(56);
		learned_list.setCellRenderer(new SkillIconRenderer(true));
		learned_list.addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()) {
					int index = learned_list.getSelectedIndex();
					if (index >= 0 && index < learned_skills.length) {
						equipped_list.clearSelection();
						show_skill_detail(learned_skills[index]);
					}
				}
			}
		});
		learned_list.addMouseListener(new MouseAdapter() {
			@Override public void mouseClicked(MouseEvent e) {
				if (e.getButton() == MouseEvent.BUTTON1 && e.getClickCount() == 2) {
					equip_selected_skill();
				}
			}
		});
		JScrollPane learned_scroll = new JScrollPane(learned_list);
		learned_scroll.setBounds(30, 105, 330, 430);
		content_pane.add(learned_scroll);

		equipped_list.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 16));
		equipped_list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		equipped_list.setFixedCellHeight(56);
		equipped_list.setCellRenderer(new SkillIconRenderer(false));
		equipped_list.addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()) {
					int index = equipped_list.getSelectedIndex();
					if (index >= 0 && index < equipped_skills.length) {
						learned_list.clearSelection();
						show_skill_detail(equipped_skills[index]);
					}
				}
			}
		});
		equipped_list.addMouseListener(new MouseAdapter() {
			@Override public void mousePressed(MouseEvent e) {
				if (e.getButton() == MouseEvent.BUTTON3) {
					int index = equipped_list.locationToIndex(e.getPoint());
					if (index >= 0 && equipped_list.getCellBounds(index, index)
							.contains(e.getPoint())) {
						equipped_list.setSelectedIndex(index);
						remove_selected_skill();
					}
				}
			}
		});
		JScrollPane equipped_scroll = new JScrollPane(equipped_list);
		equipped_scroll.setBounds(390, 105, 330, 430);
		content_pane.add(equipped_scroll);

		JPanel detail_panel = new JPanel();
		detail_panel.setLayout(null);
		detail_panel.setBounds(750, 70, 390, 500);
		content_pane.add(detail_panel);

		JLabel detail_label = new JLabel("技能詳細資訊");
		detail_label.setFont(new Font("Microsoft JhengHei", Font.BOLD, 18));
		detail_label.setHorizontalAlignment(SwingConstants.CENTER);
		detail_label.setBounds(25, 15, 340, 30);
		detail_panel.add(detail_label);

		skill_detail = new JTextPane();
		skill_detail.setEditable(false);
		skill_detail.setBorder(new EmptyBorder(10, 14, 10, 14));
		JScrollPane detail_scroll = new JScrollPane(skill_detail);
		detail_scroll.setBounds(20, 58, 350, 420);
		detail_panel.add(detail_scroll);

		JLabel note = new JLabel("雙擊左側技能即可攜帶；在右側技能按右鍵即可卸下。變更會立即保存。");
		note.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 15));
		note.setHorizontalAlignment(SwingConstants.CENTER);
		note.setBounds(80, 575, 650, 25);
		content_pane.add(note);

		JButton close_button = new JButton("完成");
		close_button.setFont(new Font("Microsoft JhengHei", Font.BOLD, 16));
		close_button.setBounds(300, 620, 210, 45);
		close_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				dispose();
			}
		});
		content_pane.add(close_button);
	}

	private void equip_selected_skill() {
		int selected_index = learned_list.getSelectedIndex();
		if (selected_index < 0) {
			return;
		}
		Skill skill = learned_skills[selected_index];
		if (contains_skill(equipped_skills, equipped_skills.length, skill.get_skill_id())) {
			MedievalDialog.show_message(this, "這個技能已經攜帶。");
			return;
		}
		if (equipped_skills.length >= character.get_total_skill_slot_count()) {
			MedievalDialog.show_message(this, "技能欄位已滿。");
			return;
		}

		Skill new_skills[] = new Skill[equipped_skills.length + 1];
		for (int i = 0; i < equipped_skills.length; i++) {
			new_skills[i] = equipped_skills[i];
		}
		new_skills[new_skills.length - 1] = skill;
		equipped_skills = new_skills;
		sort_equipped_skills();
		if (!persist_equipped_skills()) return;
		refresh_lists();
	}

	private void remove_selected_skill() {
		int selected_index = equipped_list.getSelectedIndex();
		if (selected_index < 0) {
			return;
		}
		if (equipped_skills.length <= 1) {
			MedievalDialog.show_message(this, "至少需要攜帶一個技能。");
			return;
		}
		Skill new_skills[] = new Skill[equipped_skills.length - 1];
		int new_index = 0;
		for (int i = 0; i < equipped_skills.length; i++) {
			if (i != selected_index) {
				new_skills[new_index] = equipped_skills[i];
				new_index++;
			}
		}
		equipped_skills = new_skills;
		if (!persist_equipped_skills()) return;
		refresh_lists();
	}

	private void sort_equipped_skills() {
		for (int i = 1; i < equipped_skills.length; i++) {
			Skill current = equipped_skills[i];
			int current_order = find_learned_skill_order(current);
			int position = i;
			while (position > 0
					&& find_learned_skill_order(equipped_skills[position - 1])
							> current_order) {
				equipped_skills[position] = equipped_skills[position - 1];
				position--;
			}
			equipped_skills[position] = current;
		}
	}

	private int find_learned_skill_order(Skill skill) {
		for (int i = 0; i < learned_skills.length; i++) {
			if (learned_skills[i].get_skill_id().equals(skill.get_skill_id())) {
				return i;
			}
		}
		return Integer.MAX_VALUE;
	}

	private boolean persist_equipped_skills() {
		if (!battle_service.save_equipped_character_skills(character.get_character_id(), equipped_skills)) {
			MedievalDialog.show_message(this, "技能配置保存失敗，請確認資料庫連線。");
			return false;
		}
		configuration_changed = true;
		return true;
	}

	private void refresh_lists() {
		learned_model.clear();
		for (int i = 0; i < learned_skills.length; i++) {
			learned_model.addElement(learned_skills[i].get_skill_name()
					+ "　MP " + learned_skills[i].get_mp_cost());
		}

		equipped_model.clear();
		for (int i = 0; i < equipped_skills.length; i++) {
			equipped_model.addElement((i + 1) + ". " + equipped_skills[i].get_skill_name());
		}
		slot_label.setText("已攜帶技能　" + equipped_skills.length + " / "
				+ character.get_total_skill_slot_count());
		if (learned_skills.length > 0 && learned_list.getSelectedIndex() < 0
				&& equipped_list.getSelectedIndex() < 0) {
			learned_list.setSelectedIndex(0);
			show_skill_detail(learned_skills[0]);
		}
	}

	private void show_skill_detail(Skill skill) {
		EffectTextStyle.set_skill_text(skill_detail,
				SkillUiSupport.create_skill_detail(skill,
				character.get_atk().get_actual_value(),
				character.get_ap().get_actual_value(), null));
	}

	private boolean contains_skill(Skill skills[], int skill_count, String skill_id) {
		for (int i = 0; i < skill_count; i++) {
			if (skills[i] != null && skills[i].get_skill_id().equals(skill_id)) {
				return true;
			}
		}
		return false;
	}

	private Skill[] copy_skills(Skill skills[]) {
		Skill copied_skills[] = new Skill[skills.length];
		for (int i = 0; i < skills.length; i++) {
			copied_skills[i] = skills[i];
		}
		return copied_skills;
	}

	private class SkillIconRenderer extends DefaultListCellRenderer {
		private static final long serialVersionUID = 1L;
		private boolean learned;

		SkillIconRenderer(boolean learned) {
			this.learned = learned;
		}

		@Override
		public Component getListCellRendererComponent(JList<?> list, Object value,
				int index, boolean is_selected, boolean cell_has_focus) {
			JLabel label = (JLabel) super.getListCellRendererComponent(
					list, value, index, is_selected, cell_has_focus);
			Skill source[] = learned ? learned_skills : equipped_skills;
			if (index >= 0 && index < source.length) {
				SkillUiSupport.configure_skill_label(label, source[index],
						index, !learned, 48);
			}
			return label;
		}
	}
}
