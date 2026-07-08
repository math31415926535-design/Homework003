package controller;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;

import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import model.account.Member;
import model.character.Character;
import model.character.Profession;
import service.impl.LevelServiceImpl;
import service.impl.MemberServiceImpl;
import service.impl.TraitServiceImpl;

/**
 * 登入後的角色名冊。角色建立與遊戲大廳在這裡正式分流。
 */
public class CharacterSelectUi extends JFrame {
	private static final long serialVersionUID = 1L;

	private Member member;
	private Character characters[];
	private Map<String, String> profession_names = new HashMap<String, String>();
	private JList<Character> character_list;
	private JTextArea detail;
	private JLabel detail_portrait;
	private JLabel detail_name;
	private JLabel detail_profession;
	private JLabel detail_gold;
	private JLabel detail_atk;
	private JLabel detail_ap;
	private JLabel detail_def;
	private JLabel detail_speed;
	private JProgressBar detail_hp;
	private JProgressBar detail_mp;
	private JProgressBar detail_exp;
	private JButton enter_button;
	private MemberServiceImpl member_service = new MemberServiceImpl();
	private LevelServiceImpl level_service = new LevelServiceImpl();
	private TraitServiceImpl trait_service = new TraitServiceImpl();

	public CharacterSelectUi(Member member) {
		this(member, null);
	}

	public CharacterSelectUi(Member member, Character preferred_character) {
		this.member = member;
		characters = member_service.load_characters(member.get_id());
		Profession professions[] = member_service.load_professions();
		for (int i = 0; i < professions.length; i++) {
			profession_names.put(professions[i].get_profession_id(),
					professions[i].get_profession_name());
		}
		create_ui();
		select_preferred(preferred_character);
	}

	private void create_ui() {
		setTitle("維爾薩王國・角色名冊");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(125, 35, 1080, 780);
		setResizable(false);

		MedievalTheme.MedievalBackgroundPanel root =
				new MedievalTheme.MedievalBackgroundPanel(185);
		setContentPane(root);

		JLabel title = new JLabel("選擇出征角色");
		title.setFont(MedievalTheme.font(Font.BOLD, 32));
		title.setHorizontalAlignment(SwingConstants.CENTER);
		title.setBounds(290, 20, 500, 48);
		root.add(title);

		JLabel welcome = new JLabel("歡迎歸來，" + member.get_name()
				+ "。請選擇角色，或在名冊中建立新的冒險者。");
		welcome.setHorizontalAlignment(SwingConstants.CENTER);
		welcome.setBounds(230, 68, 620, 28);
		root.add(welcome);

		JPanel roster_panel = new JPanel(null);
		roster_panel.setBounds(50, 115, 450, 500);
		root.add(roster_panel);
		JLabel roster_title = new JLabel("冒險者名冊");
		roster_title.setFont(MedievalTheme.font(Font.BOLD, 22));
		roster_title.setHorizontalAlignment(SwingConstants.CENTER);
		roster_title.setBounds(90, 18, 270, 35);
		roster_panel.add(roster_title);

		DefaultListModel<Character> model = new DefaultListModel<Character>();
		for (int i = 0; i < characters.length; i++) {
			model.addElement(characters[i]);
		}
		character_list = new JList<Character>(model);
		character_list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		character_list.setFixedCellHeight(86);
		character_list.setCellRenderer(new CharacterRenderer());
		character_list.addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()) {
					update_detail();
				}
			}
		});
		character_list.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (e.getClickCount() == 2 && character_list.getSelectedValue() != null) {
					enter_game();
				}
			}
		});
		JScrollPane list_scroll = new JScrollPane(character_list);
		list_scroll.setBounds(30, 70, 390, 400);
		roster_panel.add(list_scroll);

		JPanel detail_panel = new JPanel(null);
		detail_panel.setBounds(525, 115, 505, 500);
		root.add(detail_panel);
		JLabel detail_title = new JLabel("角色概覽");
		detail_title.setFont(MedievalTheme.font(Font.BOLD, 22));
		detail_title.setHorizontalAlignment(SwingConstants.CENTER);
		detail_title.setBounds(100, 18, 305, 35);
		detail_panel.add(detail_title);

		detail_portrait = new JLabel();
		detail_portrait.setHorizontalAlignment(SwingConstants.CENTER);
		detail_portrait.setBounds(35, 52, 76, 76);
		detail_panel.add(detail_portrait);
		detail_name = detail_label(Font.BOLD, 20, 125, 50, 340, 32);
		detail_panel.add(detail_name);
		detail_profession = detail_label(Font.PLAIN, 15, 125, 82, 340, 25);
		detail_panel.add(detail_profession);
		detail_gold = detail_label(Font.PLAIN, 14, 125, 106, 340, 22);
		detail_panel.add(detail_gold);

		detail = new JTextArea();
		detail.setEditable(false);
		detail.setLineWrap(true);
		detail.setWrapStyleWord(true);
		detail.setBorder(new EmptyBorder(7, 10, 7, 10));
		detail_hp = status_bar(35, 137);
		detail_panel.add(detail_hp);
		detail_mp = status_bar(35, 172);
		detail_panel.add(detail_mp);
		detail_exp = status_bar(35, 207);
		detail_panel.add(detail_exp);

		detail_atk = stat_card("ATK", 35, 248);
		detail_panel.add(detail_atk);
		detail_ap = stat_card("AP", 260, 248);
		detail_panel.add(detail_ap);
		detail_def = stat_card("DEF", 35, 294);
		detail_panel.add(detail_def);
		detail_speed = stat_card("SPEED", 260, 294);
		detail_panel.add(detail_speed);

		JScrollPane detail_scroll = new JScrollPane(detail);
		detail_scroll.setBounds(35, 342, 430, 58);
		detail_panel.add(detail_scroll);

		JButton full_info_button = new JButton("查看完整角色狀態");
		full_info_button.setBounds(35, 418, 205, 48);
		full_info_button.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				Character selected = character_list.getSelectedValue();
				if (selected != null) {
					new CharacterInfoUi(selected).setVisible(true);
				}
			}
		});
		detail_panel.add(full_info_button);

		enter_button = new JButton("使用此角色進入遊戲");
		enter_button.setBounds(260, 418, 205, 48);
		enter_button.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				enter_game();
			}
		});
		detail_panel.add(enter_button);

		JButton create_button = new JButton("＋ 建立新角色");
		create_button.setBounds(190, 640, 260, 50);
		create_button.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				new CharacterCreateUi(member).setVisible(true);
				dispose();
			}
		});
		root.add(create_button);

		JButton back_button = new JButton(member.is_admin() ? "返回管理中樞" : "登出");
		back_button.setBounds(630, 640, 260, 50);
		back_button.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				if (member.is_admin()) {
					new AdminHomeUi(member).setVisible(true);
				} else {
					new HomeUi().setVisible(true);
				}
				dispose();
			}
		});
		root.add(back_button);

		MedievalTheme.finish(this);
		detail_hp.setForeground(MedievalTheme.BLOOD);
		detail_mp.setForeground(MedievalTheme.MANA);
		detail_exp.setForeground(MedievalTheme.GOLD);
	}

	private void select_preferred(Character preferred_character) {
		if (characters.length == 0) {
			character_list.clearSelection();
			update_detail();
			return;
		}
		int selected_index = 0;
		if (preferred_character != null) {
			for (int i = 0; i < characters.length; i++) {
				if (characters[i].get_character_id().equals(
						preferred_character.get_character_id())) {
					selected_index = i;
					break;
				}
			}
		}
		character_list.setSelectedIndex(selected_index);
		character_list.ensureIndexIsVisible(selected_index);
	}

	private void update_detail() {
		Character character = character_list.getSelectedValue();
		enter_button.setEnabled(character != null);
		if (character == null) {
			detail_portrait.setIcon(null);
			detail_name.setText("尚無角色");
			detail_profession.setText("");
			detail_gold.setText("");
			detail_hp.setMaximum(1);
			detail_hp.setValue(0);
			detail_hp.setString("HP　－");
			detail_mp.setMaximum(1);
			detail_mp.setValue(0);
			detail_mp.setString("MP　－");
			detail_exp.setMaximum(1);
			detail_exp.setValue(0);
			detail_exp.setString("EXP　－");
			set_stats("－", "－", "－", "－");
			detail.setText("請按下「建立新角色」，選擇職業並展開新的冒險。");
			return;
		}
		String profession = profession_names.get(character.get_profession_id());
		if (profession == null) profession = "未知職業";
		detail_portrait.setIcon(GameIconRegistry.profession(
				character.get_profession_id(), 72));
		detail_name.setText(character.get_character_name() + "　Lv"
				+ character.get_level());
		detail_profession.setText(profession);
		detail_gold.setText("持有金幣　" + character.get_gold()
				+ "　｜　技能欄位　" + character.get_total_skill_slot_count());
		detail_hp.setMaximum(character.get_hp().get_actual_value());
		detail_hp.setValue(character.get_current_hp());
		detail_hp.setString("HP　" + character.get_current_hp() + " / "
				+ character.get_hp().get_actual_value());
		detail_mp.setMaximum(character.get_mp().get_actual_value());
		detail_mp.setValue(character.get_current_mp());
		detail_mp.setString("MP　" + character.get_current_mp() + " / "
				+ character.get_mp().get_actual_value());
		long next_exp = level_service.get_next_level_exp(character.get_level());
		detail_exp.setMaximum(safe_int(next_exp));
		detail_exp.setValue(safe_int(character.get_experience()));
		detail_exp.setString("EXP　" + character.get_experience()
				+ " / " + next_exp);
		set_stats(String.valueOf(character.get_atk().get_actual_value()),
				String.valueOf(character.get_ap().get_actual_value()),
				String.valueOf(character.get_def().get_actual_value()),
				String.valueOf(character.get_speed().get_actual_value()));
		detail.setText("職業特性　"
				+ trait_service.format_traits(trait_service.load_profession_traits(
						character.get_profession_id())));
		detail.setCaretPosition(0);
	}

	private JProgressBar status_bar(int x, int y) {
		JProgressBar bar = new JProgressBar();
		bar.setStringPainted(true);
		bar.setBounds(x, y, 430, 27);
		bar.setBackground(MedievalTheme.NIGHT);
		bar.setBorder(new LineBorder(MedievalTheme.GOLD, 1));
		return bar;
	}

	private JLabel detail_label(int style, int size,
			int x, int y, int width, int height) {
		JLabel label = new JLabel();
		label.setFont(MedievalTheme.font(style, size));
		label.setBounds(x, y, width, height);
		return label;
	}

	private JLabel stat_card(String name, int x, int y) {
		JLabel label = new JLabel(name + "　－");
		label.setFont(MedievalTheme.font(Font.BOLD, 17));
		label.setHorizontalAlignment(SwingConstants.CENTER);
		label.setOpaque(true);
		label.setBackground(new Color(65, 50, 38));
		label.setBorder(new LineBorder(MedievalTheme.GOLD, 1));
		label.setBounds(x, y, 205, 38);
		return label;
	}

	private void set_stats(String attack, String magic, String defense, String speed) {
		detail_atk.setText("ATK　" + attack);
		detail_ap.setText("AP　" + magic);
		detail_def.setText("DEF　" + defense);
		detail_speed.setText("SPEED　" + speed);
	}

	private int safe_int(long value) {
		if (value < 1) return 1;
		return value > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) value;
	}

	private void enter_game() {
		Character character = character_list.getSelectedValue();
		if (character == null) return;
		new MapAdventureLobbyUi(member, character).setVisible(true);
		dispose();
	}

	private class CharacterRenderer extends DefaultListCellRenderer {
		private static final long serialVersionUID = 1L;
		@Override
		public Component getListCellRendererComponent(JList<?> list, Object value,
				int index, boolean is_selected, boolean cell_has_focus) {
			JLabel label = (JLabel) super.getListCellRendererComponent(
					list, value, index, is_selected, cell_has_focus);
			Character character = (Character) value;
			String profession = profession_names.get(character.get_profession_id());
			if (profession == null) profession = "未知職業";
			label.setText("<html><b>" + character.get_character_name() + "</b>"
					+ "　Lv" + character.get_level() + "<br>"
					+ profession + "　　HP " + character.get_current_hp() + "/"
					+ character.get_hp().get_actual_value() + "　MP "
					+ character.get_current_mp() + "/"
					+ character.get_mp().get_actual_value() + "</html>");
			label.setIcon(GameIconRegistry.profession(character.get_profession_id(), 62));
			label.setIconTextGap(14);
			label.setBorder(new EmptyBorder(8, 12, 8, 12));
			label.setFont(MedievalTheme.font(Font.PLAIN, 15));
			label.setOpaque(true);
			label.setBackground(is_selected ? MedievalTheme.LEATHER_LIGHT
					: new Color(39, 31, 25));
			label.setForeground(is_selected ? MedievalTheme.GOLD_LIGHT
					: MedievalTheme.PARCHMENT_LIGHT);
			if (is_selected) label.setBorder(new LineBorder(MedievalTheme.GOLD, 2));
			return label;
		}
	}
}
