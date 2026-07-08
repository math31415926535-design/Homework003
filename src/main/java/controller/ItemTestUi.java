package controller;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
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
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import model.character.Character;
import model.item.CharacterItem;
import model.item.Item;
import service.impl.ItemServiceImpl;

public class ItemTestUi extends JFrame {
	private static final long serialVersionUID = 1L;

	private JPanel content_pane;
	private GameHomeParent game_home_ui;
	private JTextField character_field;
	private JButton type_buttons[] = new JButton[4];
	private int selected_type_index;
	private JLabel character_name_label;
	private JProgressBar hp_bar;
	private JProgressBar mp_bar;
	private DefaultListModel<String> item_list_model = new DefaultListModel<String>();
	private JList<String> item_list = new JList<String>(item_list_model);
	private JTextPane item_detail;
	private JScrollPane detail_scroll;
	private JLabel result_label;
	private JButton use_button;
	private Timer status_animation_timer;
	private int animation_start_hp;
	private int animation_start_mp;
	private int animation_target_hp;
	private int animation_target_mp;
	private int animation_current_hp;
	private int animation_current_mp;
	private int animation_hp_step;
	private int animation_mp_step;

	private Character characters[] = new Character[0];
	private Character selected_character;
	private CharacterItem inventory[] = new CharacterItem[0];
	private ItemServiceImpl item_service = new ItemServiceImpl();
	private String item_types[] = {"CONSUMABLE", "SKILL_SCROLL", "MATERIAL", "QUEST"};
	private boolean returning;

	public ItemTestUi(GameHomeParent game_home_ui, Character character) {
		this.game_home_ui = game_home_ui;
		characters = new Character[] {character};
		create_ui();
		load_selected_character();
	}

	private void create_ui() {
		setTitle("角色背包");
		setDefaultCloseOperation(game_home_ui == null ? JFrame.EXIT_ON_CLOSE : JFrame.DISPOSE_ON_CLOSE);
		setBounds(180, 70, 900, 650);
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosed(WindowEvent e) {
				complete_status_animation();
				if (game_home_ui != null && !returning) {
					game_home_ui.apply_bag_character(selected_character);
				}
			}
		});

		content_pane = new JPanel();
		content_pane.setBackground(new Color(230, 238, 224));
		content_pane.setBorder(new EmptyBorder(10, 10, 10, 10));
		content_pane.setLayout(null);
		setContentPane(content_pane);

		JLabel title = new JLabel("角色背包");
		title.setFont(new Font("Microsoft JhengHei", Font.BOLD, 26));
		title.setHorizontalAlignment(SwingConstants.CENTER);
		title.setBounds(265, 15, 350, 40);
		content_pane.add(title);

		JLabel character_label = new JLabel("目前角色");
		character_label.setFont(new Font("Microsoft JhengHei", Font.BOLD, 15));
		character_label.setBounds(30, 70, 80, 30);
		content_pane.add(character_label);

		character_field = new JTextField();
		character_field.setEditable(false);
		character_field.setFont(new Font("Microsoft JhengHei", Font.BOLD, 15));
		character_field.setHorizontalAlignment(SwingConstants.CENTER);
		character_field.setBounds(110, 66, 260, 38);
		if (characters.length > 0) {
			character_field.setText(characters[0].get_character_name());
		}
		content_pane.add(character_field);

		character_name_label = new JLabel();
		character_name_label.setFont(new Font("Microsoft JhengHei", Font.BOLD, 17));
		character_name_label.setHorizontalAlignment(SwingConstants.CENTER);
		character_name_label.setBounds(385, 65, 460, 30);
		content_pane.add(character_name_label);

		hp_bar = create_status_bar();
		hp_bar.setBounds(385, 102, 460, 28);
		content_pane.add(hp_bar);
		mp_bar = create_status_bar();
		mp_bar.setBounds(385, 138, 460, 28);
		content_pane.add(mp_bar);

		String type_names[] = {"消耗品", "技能卷軸", "素材", "任務道具"};
		for (int i = 0; i < type_names.length; i++) {
			final int type_index = i;
			JButton type_button = new JButton(type_names[i]);
			type_button.setFont(new Font("Microsoft JhengHei", Font.BOLD, 14));
			type_button.setBounds(30 + i * 86, 121, 82, 38);
			type_button.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					select_item_type(type_index);
				}
			});
			type_buttons[i] = type_button;
			content_pane.add(type_button);
		}

		JPanel list_panel = new JPanel();
		list_panel.setBackground(new Color(241, 246, 237));
		list_panel.setBorder(new LineBorder(new Color(75, 105, 72)));
		list_panel.setLayout(null);
		list_panel.setBounds(30, 185, 350, 330);
		content_pane.add(list_panel);

		JLabel list_title = new JLabel("背包內容");
		list_title.setFont(new Font("Microsoft JhengHei", Font.BOLD, 18));
		list_title.setHorizontalAlignment(SwingConstants.CENTER);
		list_title.setBounds(70, 10, 210, 30);
		list_panel.add(list_title);

		item_list.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 16));
		item_list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		item_list.setLayoutOrientation(JList.HORIZONTAL_WRAP);
		item_list.setVisibleRowCount(-1);
		item_list.setFixedCellWidth(72);
		item_list.setFixedCellHeight(72);
		item_list.setCellRenderer(new ItemIconRenderer());
		item_list.addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()) {
					show_item_detail();
				}
			}
		});
		JScrollPane list_scroll = new JScrollPane(item_list);
		list_scroll.setBounds(15, 50, 320, 260);
		list_panel.add(list_scroll);

		JPanel detail_panel = new JPanel();
		detail_panel.setBackground(new Color(247, 243, 224));
		detail_panel.setBorder(new LineBorder(new Color(128, 111, 61)));
		detail_panel.setLayout(null);
		detail_panel.setBounds(400, 185, 445, 330);
		content_pane.add(detail_panel);

		JLabel detail_title = new JLabel("道具詳細資訊");
		detail_title.setFont(new Font("Microsoft JhengHei", Font.BOLD, 18));
		detail_title.setHorizontalAlignment(SwingConstants.CENTER);
		detail_title.setBounds(100, 10, 245, 30);
		detail_panel.add(detail_title);

		item_detail = new JTextPane();
		item_detail.setEditable(false);
		item_detail.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 15));
		item_detail.setBackground(new Color(252, 250, 238));
		item_detail.setBorder(new EmptyBorder(12, 14, 12, 14));
		detail_scroll = new JScrollPane(item_detail);
		detail_scroll.setBounds(15, 50, 415, 260);
		detail_panel.add(detail_scroll);

		boolean show_test_tools = game_home_ui != null && game_home_ui.is_admin();
		use_button = create_button("使用選擇的道具", show_test_tools ? 30 : 110);
		use_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				use_selected_item();
			}
		});

		if (show_test_tools) {
			JButton damage_button = create_button("模擬受傷・測試藥水", 230);
			damage_button.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					apply_test_damage();
				}
			});
		}

		JButton refresh_button = create_button("重新讀取", show_test_tools ? 430 : 350);
		refresh_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				load_selected_character();
			}
		});

		String return_text = game_home_ui == null ? "返回主頁" : "返回遊戲主頁";
		JButton home_button = create_button(return_text, show_test_tools ? 650 : 590);
		home_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				complete_status_animation();
				returning = true;
				if (game_home_ui != null) {
					game_home_ui.apply_bag_character(selected_character);
				} else {
					HomeUi home_ui = new HomeUi();
					home_ui.setVisible(true);
				}
				dispose();
			}
		});

		result_label = new JLabel(show_test_tools
				? "測試方式：先模擬受傷，再使用恢復道具，確認數量與 HP／MP 變化。"
				: "選擇消耗品即可使用；素材與任務道具可查看但不能直接使用。");
		result_label.setFont(new Font("Microsoft JhengHei", Font.BOLD, 14));
		result_label.setHorizontalAlignment(SwingConstants.CENTER);
		result_label.setBounds(30, 575, 815, 25);
		content_pane.add(result_label);
		MedievalTheme.finish(this);
		hp_bar.setForeground(MedievalTheme.BLOOD);
		mp_bar.setForeground(MedievalTheme.MANA);
		update_type_button_styles();
	}

	private JProgressBar create_status_bar() {
		JProgressBar bar = new JProgressBar();
		bar.setStringPainted(true);
		bar.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 13));
		return bar;
	}

	private JButton create_button(String text, int x) {
		JButton button = new JButton(text);
		button.setFont(new Font("Microsoft JhengHei", Font.BOLD, 15));
		button.setBounds(x, 530, 170, 38);
		content_pane.add(button);
		return button;
	}

	private void load_selected_character() {
		if (characters.length == 0) {
			selected_character = null;
			return;
		}

		String selected_character_id = characters[0].get_character_id();
		if (game_home_ui != null) {
			selected_character = characters[0];
			update_character_status();
			load_inventory();
			return;
		}
		Character refreshed_characters[] = item_service.load_characters();
		selected_character = null;
		for (int i = 0; i < refreshed_characters.length; i++) {
			if (refreshed_characters[i].get_character_id().equals(selected_character_id)) {
				selected_character = refreshed_characters[i];
			}
		}
		if (selected_character == null) {
			return;
		}
		update_character_status();
		load_inventory();
	}

	private void load_inventory() {
		item_list_model.clear();
		item_detail.setText("");
		if (selected_character == null
				|| selected_type_index < 0
				|| selected_type_index >= item_types.length) {
			return;
		}

		String item_type = item_types[selected_type_index];
		inventory = item_service.load_inventory(selected_character.get_character_id(), item_type);
		for (int i = 0; i < inventory.length; i++) {
			item_list_model.addElement("");
		}
		use_button.setEnabled("CONSUMABLE".equals(item_type)
				|| "SKILL_SCROLL".equals(item_type));
		if (inventory.length > 0) {
			item_list.setSelectedIndex(0);
		} else {
			item_detail.setText("這個分類目前沒有道具。");
		}
	}

	private void select_item_type(int type_index) {
		if (type_index < 0 || type_index >= item_types.length) {
			return;
		}
		selected_type_index = type_index;
		update_type_button_styles();
		load_inventory();
	}

	private void update_type_button_styles() {
		for (int i = 0; i < type_buttons.length; i++) {
			JButton button = type_buttons[i];
			if (button == null) continue;
			if (i == selected_type_index) {
				button.setBackground(MedievalTheme.GOLD);
				button.setForeground(MedievalTheme.INK);
				button.setBorder(new LineBorder(MedievalTheme.GOLD_LIGHT, 3));
			} else {
				button.setBackground(MedievalTheme.LEATHER_LIGHT);
				button.setForeground(MedievalTheme.PARCHMENT_LIGHT);
				button.setBorder(new LineBorder(MedievalTheme.GOLD, 1));
			}
		}
	}

	private void show_item_detail() {
		int selected_index = item_list.getSelectedIndex();
		if (selected_index < 0 || selected_index >= inventory.length) {
			return;
		}

		CharacterItem character_item = inventory[selected_index];
		Item item = character_item.get_item();
		String out = "道具名稱：" + item.get_item_name() + "\n"
				+ "道具種類：" + get_type_name(item.get_item_type()) + "\n"
				+ "持有數量：" + character_item.get_quantity() + "\n"
				+ "堆疊上限：" + item.get_max_stack() + "\n"
				+ "出售價格：" + item.get_sell_price() + "\n\n"
				+ "道具描述：\n" + item.get_description() + "\n\n";

		out += ItemUiSupport.create_effect_text(item, item_service);
		EffectTextStyle.set_item_text(item_detail, out);
		SwingUtilities.invokeLater(new Runnable() {
			@Override
			public void run() {
				detail_scroll.getViewport().setViewPosition(new Point(0, 0));
			}
		});
	}

	private void use_selected_item() {
		int selected_index = item_list.getSelectedIndex();
		if (selected_index < 0 || selected_index >= inventory.length) {
			MedievalDialog.show_message(this, "請先選擇要使用的道具。");
			return;
		}
		boolean is_skill_scroll = "SKILL_SCROLL".equals(
				inventory[selected_index].get_item().get_item_type());
		animation_start_hp = selected_character.get_current_hp();
		animation_start_mp = selected_character.get_current_mp();
		String result = item_service.use_item(selected_character, inventory[selected_index]);
		result_label.setText(result);
		if (is_skill_scroll) {
			show_skill_scroll_result(result);
			if (result.startsWith("使用「")) {
				load_inventory();
			}
			return;
		}
		if (!result.startsWith("使用「")) {
			return;
		}
		animation_target_hp = selected_character.get_current_hp();
		animation_target_mp = selected_character.get_current_mp();
		animation_current_hp = animation_start_hp;
		animation_current_mp = animation_start_mp;
		selected_character.set_current_hp(animation_current_hp);
		selected_character.set_current_mp(animation_current_mp);
		update_character_status();
		use_button.setEnabled(false);
		start_status_animation();
	}

	private void show_skill_scroll_result(String result) {
		boolean learned = result.startsWith("使用「");
		String message = result.replace("。請", "。\n\n請");
		MedievalDialog.show_message(this, message,
				learned ? "學會新技能" : "無法使用技能卷軸",
				learned ? JOptionPane.INFORMATION_MESSAGE
						: JOptionPane.WARNING_MESSAGE);
	}

	private void start_status_animation() {
		animation_hp_step = Math.max(1, (int) Math.ceil(
				Math.abs(animation_target_hp - animation_start_hp) / 20.0));
		animation_mp_step = Math.max(1, (int) Math.ceil(
				Math.abs(animation_target_mp - animation_start_mp) / 20.0));
		status_animation_timer = new Timer(22, new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				move_status_one_step();
			}
		});
		status_animation_timer.start();
	}

	private void move_status_one_step() {
		animation_current_hp = move_toward(
				animation_current_hp, animation_target_hp, animation_hp_step);
		animation_current_mp = move_toward(
				animation_current_mp, animation_target_mp, animation_mp_step);
		selected_character.set_current_hp(animation_current_hp);
		selected_character.set_current_mp(animation_current_mp);
		update_character_status();
		if (animation_current_hp == animation_target_hp
				&& animation_current_mp == animation_target_mp) {
			status_animation_timer.stop();
			status_animation_timer = null;
			load_inventory();
		}
	}

	private int move_toward(int current, int target, int step) {
		if (current < target) {
			return Math.min(target, current + step);
		}
		if (current > target) {
			return Math.max(target, current - step);
		}
		return current;
	}

	private void complete_status_animation() {
		if (status_animation_timer == null) {
			return;
		}
		status_animation_timer.stop();
		status_animation_timer = null;
		if (selected_character != null) {
			selected_character.set_current_hp(animation_target_hp);
			selected_character.set_current_mp(animation_target_mp);
			update_character_status();
		}
	}

	private void apply_test_damage() {
		if (item_service.apply_test_damage(selected_character)) {
			result_label.setText("已模擬受到傷害：HP -120、MP -50。");
			update_character_status();
		}
	}

	private void update_character_status() {
		if (selected_character == null) {
			return;
		}
		character_name_label.setText(selected_character.get_character_name()
				+ "　Lv" + selected_character.get_level());
		hp_bar.setMaximum(selected_character.get_hp().get_actual_value());
		hp_bar.setValue(selected_character.get_current_hp());
		hp_bar.setString("HP " + selected_character.get_current_hp() + " / "
				+ selected_character.get_hp().get_actual_value());
		mp_bar.setMaximum(selected_character.get_mp().get_actual_value());
		mp_bar.setValue(selected_character.get_current_mp());
		mp_bar.setString("MP " + selected_character.get_current_mp() + " / "
				+ selected_character.get_mp().get_actual_value());
	}

	private String get_type_name(String item_type) {
		if ("SKILL_SCROLL".equals(item_type)) {
			return "技能卷軸";
		}
		if ("MATERIAL".equals(item_type)) {
			return "素材";
		}
		if ("QUEST".equals(item_type)) {
			return "任務道具";
		}
		return "消耗品";
	}

	private class ItemIconRenderer extends DefaultListCellRenderer {
		private static final long serialVersionUID = 1L;
		@Override
		public Component getListCellRendererComponent(JList<?> list, Object value,
				int index, boolean is_selected, boolean cell_has_focus) {
			JLabel label = (JLabel) super.getListCellRendererComponent(
					list, "", index, is_selected, cell_has_focus);
			label.setHorizontalAlignment(SwingConstants.CENTER);
			if (index >= 0 && index < inventory.length) {
				label.setIcon(GameIconRegistry.item(inventory[index].get_item_id(), 50));
				label.setToolTipText(inventory[index].get_item().get_item_name());
			}
			return label;
		}
	}
}
