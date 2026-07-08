package controller;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;

import model.account.Member;
import model.character.Character;
import model.item.Item;
import service.impl.AdminTestServiceImpl;
import service.impl.MemberServiceImpl;

public class AdminTestToolUi extends JFrame {
	private static final long serialVersionUID = 1L;

	private GameHomeParent parent;
	private Member member;
	private Character character;
	private AdminTestServiceImpl admin_test_service =
			new AdminTestServiceImpl();
	private MemberServiceImpl member_service = new MemberServiceImpl();

	private JLabel character_info;
	private JLabel status_info;
	private JLabel progress_info;
	private JComboBox<ItemEntry> item_box;
	private JSpinner quantity_spinner;

	public AdminTestToolUi(GameHomeParent parent, Member member,
			Character character) {
		this.parent = parent;
		this.member = member;
		this.character = character;
		if (!can_open()) {
			MedievalDialog.show_message(this, "只有管理員可以使用測試工具。");
			dispose();
			return;
		}
		create_ui();
		refresh_all();
	}

	private boolean can_open() {
		return member != null && member.is_admin() && character != null;
	}

	private void create_ui() {
		setTitle("管理員測試工具");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(165, 45, 760, 660);
		setResizable(false);
		MedievalTheme.MedievalBackgroundPanel root =
				new MedievalTheme.MedievalBackgroundPanel(185);
		setContentPane(root);

		JLabel title = label("管理員測試工具", Font.BOLD, 28, 200, 18, 360, 38);
		root.add(title);

		JPanel info_panel = panel(40, 75, 680, 115);
		root.add(info_panel);
		info_panel.add(section("目前角色", 20, 12, 640));
		character_info = label("", Font.BOLD, 17, 25, 45, 630, 28);
		info_panel.add(character_info);
		status_info = label("", Font.PLAIN, 15, 25, 75, 630, 25);
		info_panel.add(status_info);

		JPanel level_panel = panel(40, 210, 320, 115);
		root.add(level_panel);
		level_panel.add(section("等級測試", 20, 12, 280));
		add_button(level_panel, "等級 +1", 35, 60, 115, new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				character = admin_test_service.add_level(character.get_character_id());
				refresh_all();
			}
		});
		add_button(level_panel, "等級 -1", 170, 60, 115, new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				character = admin_test_service.reduce_level(character.get_character_id());
				refresh_all();
			}
		});

		JPanel gold_panel = panel(400, 210, 320, 115);
		root.add(gold_panel);
		gold_panel.add(section("金幣測試", 20, 12, 280));
		add_button(gold_panel, "金幣 +1000", 30, 60, 125, new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				character = admin_test_service.add_gold(character.get_character_id(), 1000);
				refresh_all();
			}
		});
		add_button(gold_panel, "金幣 -1000", 170, 60, 125, new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				character = admin_test_service.reduce_gold(character.get_character_id(), 1000);
				refresh_all();
			}
		});

		JPanel item_panel = panel(40, 345, 680, 100);
		root.add(item_panel);
		item_panel.add(section("取得指定道具", 20, 8, 640));
		item_box = new JComboBox<ItemEntry>();
		item_box.setFont(MedievalTheme.font(Font.PLAIN, 14));
		item_box.setBounds(30, 50, 360, 32);
		item_panel.add(item_box);
		quantity_spinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
		quantity_spinner.setBounds(410, 50, 80, 32);
		item_panel.add(quantity_spinner);
		add_button(item_panel, "取得道具", 520, 50, 120, new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) { add_selected_item(); }
		});

		JPanel progress_panel = panel(40, 470, 680, 115);
		root.add(progress_panel);
		progress_panel.add(section("關卡進度測試", 20, 8, 640));
		progress_info = label("", Font.PLAIN, 14, 25, 35, 630, 22);
		progress_panel.add(progress_info);
		add_button(progress_panel, "解鎖下一關", 40, 68, 145, new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				admin_test_service.unlock_next_stage(character.get_character_id());
				refresh_all();
			}
		});
		add_button(progress_panel, "解鎖全部關卡", 265, 68, 155, new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				admin_test_service.unlock_all_stages(character.get_character_id());
				refresh_all();
			}
		});
		add_button(progress_panel, "重設關卡進度", 500, 68, 145, new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				admin_test_service.reset_stage_progress(character.get_character_id());
				refresh_all();
			}
		});

		addWindowListener(new WindowAdapter() {
			@Override public void windowClosed(WindowEvent e) { notify_parent(); }
		});
		MedievalTheme.finish(this);
	}

	private void refresh_all() {
		if (character != null) {
			character = admin_test_service.reload_character(
					character.get_character_id());
		}
		refresh_character_info();
		refresh_items();
		refresh_progress();
	}

	private void refresh_character_info() {
		if (character == null) return;
		character_info.setText(character.get_character_name()
				+ "　" + profession_name(character.get_profession_id())
				+ "　Lv" + character.get_level()
				+ "　EXP " + character.get_experience()
				+ "　金幣 " + character.get_gold());
		status_info.setText("HP " + character.get_current_hp() + " / "
				+ character.get_hp().get_actual_value()
				+ "　MP " + character.get_current_mp() + " / "
				+ character.get_mp().get_actual_value());
	}

	private void refresh_items() {
		if (item_box.getItemCount() > 0) return;
		Item items[] = admin_test_service.load_items();
		for (int i = 0; i < items.length; i++) {
			item_box.addItem(new ItemEntry(items[i]));
		}
	}

	private void refresh_progress() {
		progress_info.setText(admin_test_service.get_stage_progress_summary(
				character.get_character_id()));
	}

	private void add_selected_item() {
		ItemEntry entry = (ItemEntry) item_box.getSelectedItem();
		if (entry == null) return;
		int quantity = ((Integer) quantity_spinner.getValue()).intValue();
		int added = admin_test_service.add_item(character.get_character_id(),
				entry.item.get_item_id(), quantity);
		MedievalDialog.show_message(this, "已取得 "
				+ entry.item.get_item_name() + " × " + added);
		refresh_all();
	}

	private String profession_name(String profession_id) {
		model.character.Profession professions[] =
				member_service.load_professions();
		for (int i = 0; i < professions.length; i++) {
			if (professions[i].get_profession_id().equals(profession_id)) {
				return professions[i].get_profession_name();
			}
		}
		return profession_id;
	}

	private void notify_parent() {
		if (parent != null) {
			parent.apply_bag_character(character);
		}
	}

	private JPanel panel(int x, int y, int width, int height) {
		JPanel panel = new JPanel(null);
		panel.setBounds(x, y, width, height);
		panel.setBackground(MedievalTheme.LEATHER);
		panel.setBorder(new LineBorder(MedievalTheme.GOLD, 1));
		return panel;
	}

	private JLabel label(String text, int style, int size,
			int x, int y, int width, int height) {
		JLabel label = new JLabel(text);
		label.setFont(MedievalTheme.font(style, size));
		label.setHorizontalAlignment(SwingConstants.CENTER);
		label.setBounds(x, y, width, height);
		return label;
	}

	private JLabel section(String text, int x, int y, int width) {
		return label(text, Font.BOLD, 18, x, y, width, 26);
	}

	private void add_button(JPanel panel, String text, int x, int y,
			int width, ActionListener listener) {
		JButton button = new JButton(text);
		button.setBounds(x, y, width, 32);
		button.setFont(MedievalTheme.font(Font.BOLD, 14));
		button.addActionListener(listener);
		panel.add(button);
	}

	private class ItemEntry {
		private Item item;

		ItemEntry(Item item) {
			this.item = item;
		}

		@Override public String toString() {
			return item.get_item_name() + " (" + item.get_item_id() + ")";
		}
	}
}
