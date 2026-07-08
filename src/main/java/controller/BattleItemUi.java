package controller;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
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
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import model.character.Character;
import model.item.CharacterItem;
import service.impl.ItemServiceImpl;

public class BattleItemUi extends JFrame {
	private static final long serialVersionUID = 1L;

	private BattleTestUi battle_ui;
	private Character character;
	private CharacterItem inventory[] = new CharacterItem[0];
	private ItemServiceImpl item_service = new ItemServiceImpl();
	private DefaultListModel<String> item_model = new DefaultListModel<String>();
	private JList<String> item_list = new JList<String>(item_model);
	private JTextPane detail;
	private boolean item_used;

	public BattleItemUi(BattleTestUi battle_ui, Character character) {
		this.battle_ui = battle_ui;
		this.character = character;
		inventory = item_service.load_inventory(character.get_character_id(), "CONSUMABLE");
		create_ui();
		load_items();
	}

	private void create_ui() {
		setTitle("戰鬥中使用道具");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(300, 110, 650, 480);
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosed(WindowEvent e) {
				if (!item_used) {
					battle_ui.cancel_battle_item();
				}
			}
		});

		JPanel content_pane = new JPanel();
		content_pane.setBackground(new Color(235, 241, 228));
		content_pane.setBorder(new EmptyBorder(10, 10, 10, 10));
		content_pane.setLayout(null);
		setContentPane(content_pane);

		JLabel title = new JLabel("選擇要使用的消耗品");
		title.setFont(new Font("Microsoft JhengHei", Font.BOLD, 22));
		title.setHorizontalAlignment(SwingConstants.CENTER);
		title.setBounds(165, 15, 300, 35);
		content_pane.add(title);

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
					show_detail();
				}
			}
		});
		JScrollPane list_scroll = new JScrollPane(item_list);
		list_scroll.setBounds(25, 70, 260, 270);
		content_pane.add(list_scroll);

		detail = new JTextPane();
		detail.setEditable(false);
		detail.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 15));
		JScrollPane detail_scroll = new JScrollPane(detail);
		detail_scroll.setBounds(310, 70, 295, 270);
		content_pane.add(detail_scroll);

		JButton use_button = new JButton("使用道具");
		use_button.setFont(new Font("Microsoft JhengHei", Font.BOLD, 16));
		use_button.setBounds(150, 365, 150, 42);
		use_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				use_selected_item();
			}
		});
		content_pane.add(use_button);

		JButton cancel_button = new JButton("取消");
		cancel_button.setFont(new Font("Microsoft JhengHei", Font.BOLD, 16));
		cancel_button.setBounds(330, 365, 150, 42);
		cancel_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				dispose();
			}
		});
		content_pane.add(cancel_button);
		MedievalTheme.finish(this);
	}

	private void load_items() {
		item_model.clear();
		for (int i = 0; i < inventory.length; i++) {
			item_model.addElement("");
		}
		if (inventory.length > 0) {
			item_list.setSelectedIndex(0);
		} else {
			detail.setText("背包中沒有可使用的消耗品。");
		}
	}

	private void show_detail() {
		int selected_index = item_list.getSelectedIndex();
		if (selected_index < 0 || selected_index >= inventory.length) {
			return;
		}
		CharacterItem character_item = inventory[selected_index];
		EffectTextStyle.set_item_text(detail,
				"道具名稱：" + character_item.get_item().get_item_name() + "\n\n"
				+ "持有數量：" + character_item.get_quantity() + "\n\n"
				+ "道具描述：\n" + character_item.get_item().get_description() + "\n\n"
				+ ItemUiSupport.create_effect_text(
						character_item.get_item(), item_service));
	}

	private void use_selected_item() {
		int selected_index = item_list.getSelectedIndex();
		if (selected_index < 0 || selected_index >= inventory.length) {
			MedievalDialog.show_message(this, "請先選擇道具。");
			return;
		}
		String result = item_service.use_item(character, inventory[selected_index]);
		if (!result.startsWith("使用「")) {
			MedievalDialog.show_message(this, result);
			return;
		}
		item_used = true;
		battle_ui.apply_battle_item(result);
		dispose();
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
