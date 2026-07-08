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

import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import model.character.Character;
import model.character.Profession;
import model.equipment.CharacterEquipment;
import model.equipment.Equipment;
import model.equipment.EquipmentStat;
import model.trait.Trait;
import service.impl.BattleServiceImpl;
import service.impl.EquipmentServiceImpl;
import service.impl.MemberServiceImpl;

public class EquipmentUi extends JFrame {
	private static final long serialVersionUID = 1L;

	private GameHomeParent parent;
	private Character character;
	private EquipmentServiceImpl equipment_service = new EquipmentServiceImpl();
	private BattleServiceImpl battle_service = new BattleServiceImpl();
	private MemberServiceImpl member_service = new MemberServiceImpl();
	private CharacterEquipment inventory[] = new CharacterEquipment[0];
	private CharacterEquipment all_inventory[] = new CharacterEquipment[0];
	private CharacterEquipment equipped[] = new CharacterEquipment[0];
	private DefaultListModel<String> slot_model = new DefaultListModel<String>();
	private DefaultListModel<String> inventory_model = new DefaultListModel<String>();
	private JList<String> slot_list = new JList<String>(slot_model);
	private JList<String> inventory_list = new JList<String>(inventory_model);
	private JTextPane detail_text;
	private JLabel status_label;
	private JCheckBox profession_filter;
	private boolean returning;
	private String slots[] = {
			"WEAPON", "OFF_HAND", "ARMOR", "SHOES", "ACCESSORY_1", "ACCESSORY_2"
	};

	public EquipmentUi(GameHomeParent parent, Character character) {
		this.parent = parent;
		this.character = character;
		create_ui();
		load_equipment();
	}

	private void create_ui() {
		setTitle("角色裝備");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(145, 45, 980, 700);
		setResizable(false);
		addWindowListener(new WindowAdapter() {
			@Override public void windowClosed(WindowEvent e) {
				if (!returning && parent != null) parent.apply_bag_character(character);
			}
		});

		JPanel root = new JPanel(null);
		root.setBackground(new Color(230, 238, 224));
		root.setBorder(new EmptyBorder(10, 10, 10, 10));
		setContentPane(root);

		JLabel title = label("角色裝備・" + character.get_character_name(),
				Font.BOLD, 26, 250, 12, 480, 40);
		root.add(title);

		JPanel equipped_panel = panel(25, 70, 270, 480);
		root.add(equipped_panel);
		equipped_panel.add(label("目前穿戴", Font.BOLD, 19, 55, 12, 160, 32));
		slot_list.setFont(MedievalTheme.font(Font.PLAIN, 15));
		slot_list.setFixedCellHeight(58);
		slot_list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		slot_list.setCellRenderer(new EquippedSlotRenderer());
		slot_list.addListSelectionListener(new ListSelectionListener() {
			@Override public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()) show_equipped_detail();
			}
		});
		slot_list.addMouseListener(new MouseAdapter() {
			@Override public void mousePressed(MouseEvent e) {
				if (e.getButton() == MouseEvent.BUTTON3) {
					int index = slot_list.locationToIndex(e.getPoint());
					if (index >= 0 && slot_list.getCellBounds(index, index)
							.contains(e.getPoint())) {
						slot_list.setSelectedIndex(index);
						unequip_slot(index);
					}
				}
			}
		});
		JScrollPane slot_scroll = new JScrollPane(slot_list);
		slot_scroll.setBounds(15, 55, 240, 400);
		equipped_panel.add(slot_scroll);

		JPanel inventory_panel = panel(315, 70, 280, 480);
		root.add(inventory_panel);
		inventory_panel.add(label("裝備背包", Font.BOLD, 19, 60, 12, 160, 32));
		profession_filter = new JCheckBox("只顯示目前職業可用裝備");
		profession_filter.setFont(MedievalTheme.font(Font.PLAIN, 13));
		profession_filter.setBounds(25, 43, 230, 25);
		profession_filter.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				apply_inventory_filter();
			}
		});
		inventory_panel.add(profession_filter);
		inventory_list.setFont(MedievalTheme.font(Font.PLAIN, 15));
		inventory_list.setLayoutOrientation(JList.HORIZONTAL_WRAP);
		inventory_list.setVisibleRowCount(-1);
		inventory_list.setFixedCellWidth(72);
		inventory_list.setFixedCellHeight(72);
		inventory_list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		inventory_list.setCellRenderer(new EquipmentIconRenderer());
		inventory_list.addListSelectionListener(new ListSelectionListener() {
			@Override public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()) show_detail();
			}
		});
		inventory_list.addMouseListener(new MouseAdapter() {
			@Override public void mouseClicked(MouseEvent e) {
				if (e.getButton() == MouseEvent.BUTTON1 && e.getClickCount() == 2) {
					equip_selected();
				}
			}
		});
		JScrollPane inventory_scroll = new JScrollPane(inventory_list);
		inventory_scroll.setBounds(15, 75, 250, 380);
		inventory_panel.add(inventory_scroll);

		JPanel detail_panel = panel(615, 70, 325, 480);
		root.add(detail_panel);
		detail_panel.add(label("裝備詳細資訊", Font.BOLD, 19, 65, 12, 195, 32));
		detail_text = new JTextPane();
		detail_text.setEditable(false);
		detail_text.setFont(MedievalTheme.font(Font.PLAIN, 14));
		detail_text.setBorder(new EmptyBorder(10, 12, 10, 12));
		JScrollPane detail_scroll = new JScrollPane(detail_text);
		detail_scroll.setBounds(15, 55, 295, 405);
		detail_panel.add(detail_scroll);

		status_label = label("雙擊背包圖示穿戴；在左側穿戴欄位按右鍵即可卸下。",
				Font.BOLD, 14, 60, 570, 860, 30);
		root.add(status_label);
		JButton close = new JButton("返回遊戲主頁");
		close.setBounds(390, 610, 200, 42);
		close.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				returning = true;
				if (parent != null) parent.apply_bag_character(character);
				dispose();
			}
		});
		root.add(close);
		MedievalTheme.finish(this);
	}

	private void load_equipment() {
		all_inventory = equipment_service.load_inventory(character.get_character_id());
		equipped = equipment_service.load_equipped(character.get_character_id());
		slot_model.clear();
		for (int i = 0; i < slots.length; i++) {
			slot_model.addElement(slot_name(slots[i]));
		}
		apply_inventory_filter();
	}

	private void apply_inventory_filter() {
		int count = 0;
		for (int i = 0; i < all_inventory.length; i++) {
			if (!profession_filter.isSelected()
					|| profession_matches(all_inventory[i].get_equipment())) {
				count++;
			}
		}
		inventory = new CharacterEquipment[count];
		int position = 0;
		for (int i = 0; i < all_inventory.length; i++) {
			if (!profession_filter.isSelected()
					|| profession_matches(all_inventory[i].get_equipment())) {
				inventory[position] = all_inventory[i];
				position++;
			}
		}
		inventory_model.clear();
		for (int i = 0; i < inventory.length; i++) inventory_model.addElement("");
		if (inventory.length > 0) inventory_list.setSelectedIndex(0);
		else detail_text.setText(profession_filter.isSelected()
				? "目前沒有適合此職業的未穿戴裝備。" : "目前沒有持有裝備。");
	}

	private boolean profession_matches(Equipment equipment) {
		if ("UNIVERSAL".equals(equipment.get_usage_type())) return true;
		String profession_ids[] = equipment_service.load_profession_ids(
				equipment.get_equipment_id());
		for (int i = 0; i < profession_ids.length; i++) {
			if (character.get_profession_id().equals(profession_ids[i])) return true;
		}
		return false;
	}

	private CharacterEquipment find_equipped(String slot) {
		for (int i = 0; i < equipped.length; i++) {
			if (slot.equals(equipped[i].get_equipped_slot())) return equipped[i];
		}
		return null;
	}

	private void show_detail() {
		int index = inventory_list.getSelectedIndex();
		if (index < 0 || index >= inventory.length) return;
		show_detail(inventory[index]);
	}

	private void show_equipped_detail() {
		int index = slot_list.getSelectedIndex();
		if (index < 0 || index >= slots.length) return;
		CharacterEquipment selected = find_equipped(slots[index]);
		if (selected == null) {
			detail_text.setText(slot_name(slots[index]) + "目前沒有穿戴裝備。");
			return;
		}
		show_detail(selected);
	}

	private void show_detail(CharacterEquipment owned) {
		Equipment equipment = owned.get_equipment();
		String out = "裝備名稱：" + equipment.get_equipment_name() + "\n"
				+ "裝備部位：" + equipment_type_name(equipment.get_equipment_type()) + "\n"
				+ "需求等級：Lv" + equipment.get_required_level() + "\n"
				+ "可用職業：" + profession_text(equipment) + "\n"
				+ "目前位置：" + (owned.get_equipped_slot() == null
						? "裝備背包" : slot_name(owned.get_equipped_slot())) + "\n\n"
				+ "屬性加成：\n" + stat_text(equipment.get_equipment_id()) + "\n"
				+ "裝備特性：\n" + trait_text(equipment.get_equipment_id()) + "\n\n"
				+ "裝備描述：\n" + equipment.get_description();
		detail_text.setText(out);
	}

	private String profession_text(Equipment equipment) {
		if ("UNIVERSAL".equals(equipment.get_usage_type())) return "全職業通用";
		String ids[] = equipment_service.load_profession_ids(equipment.get_equipment_id());
		Profession professions[] = member_service.load_professions();
		String out = "";
		for (int i = 0; i < ids.length; i++) {
			if (i > 0) out += "、";
			out += profession_name(ids[i], professions);
		}
		return out.equals("") ? "尚未設定" : out;
	}

	private String profession_name(String id, Profession professions[]) {
		for (int i = 0; i < professions.length; i++) {
			if (id.equals(professions[i].get_profession_id())) {
				return professions[i].get_profession_name();
			}
		}
		return id;
	}

	private String stat_text(String equipment_id) {
		EquipmentStat stats[] = equipment_service.load_stats(equipment_id);
		if (stats.length == 0) return "無\n";
		String out = "";
		for (int i = 0; i < stats.length; i++) {
			out += "・" + stat_name(stats[i].get_stat_type()) + " +"
					+ number_text(stats[i].get_modifier_value())
					+ (is_percent(stats[i]) ? "%" : "") + "\n";
		}
		return out;
	}

	private boolean is_percent(EquipmentStat stat) {
		return "MULTIPLIER".equals(stat.get_modifier_type())
				|| "PERCENT".equals(stat.get_modifier_type())
				|| "CRITICAL_RATE".equals(stat.get_stat_type())
				|| "PHYSICAL_LIFESTEAL".equals(stat.get_stat_type());
	}

	private String trait_text(String equipment_id) {
		Trait traits[] = equipment_service.load_traits(equipment_id);
		if (traits.length == 0) return "無\n";
		String out = "";
		for (int i = 0; i < traits.length; i++) {
			out += "・" + traits[i].get_trait_name() + "：" + traits[i].get_description() + "\n";
		}
		return out;
	}

	private void equip_selected() {
		int index = inventory_list.getSelectedIndex();
		if (index < 0 || index >= inventory.length) return;
		String slot = get_equipment_slot(inventory[index].get_equipment());
		String result = equipment_service.equip(
				character, inventory[index], slot);
		status_label.setText(result);
		if (result.startsWith("已將")) refresh_character();
	}

	private String get_equipment_slot(Equipment equipment) {
		if (!"ACCESSORY".equals(equipment.get_equipment_type())) {
			return equipment.get_equipment_type();
		}
		if (find_equipped("ACCESSORY_1") == null) return "ACCESSORY_1";
		if (find_equipped("ACCESSORY_2") == null) return "ACCESSORY_2";
		return "ACCESSORY_1";
	}

	private void unequip_slot(int index) {
		CharacterEquipment selected = find_equipped(slots[index]);
		if (selected == null) {
			status_label.setText("這個部位目前沒有裝備。");
			return;
		}
		if (equipment_service.unequip(character, selected)) {
			status_label.setText("已卸下「" + selected.get_equipment().get_equipment_name() + "」。");
			refresh_character();
		}
	}

	private class EquipmentIconRenderer extends DefaultListCellRenderer {
		private static final long serialVersionUID = 1L;
		@Override
		public Component getListCellRendererComponent(JList<?> list, Object value,
				int index, boolean selected, boolean focus) {
			JLabel label = (JLabel) super.getListCellRendererComponent(
					list, "", index, selected, focus);
			label.setHorizontalAlignment(SwingConstants.CENTER);
			if (index >= 0 && index < inventory.length) {
				label.setIcon(GameIconRegistry.equipment(
						inventory[index].get_equipment_id(), 48));
				label.setToolTipText(inventory[index].get_equipment()
						.get_equipment_name());
			}
			return label;
		}
	}

	private class EquippedSlotRenderer extends DefaultListCellRenderer {
		private static final long serialVersionUID = 1L;
		@Override
		public Component getListCellRendererComponent(JList<?> list, Object value,
				int index, boolean selected, boolean focus) {
			JLabel label = (JLabel) super.getListCellRendererComponent(
					list, value, index, selected, focus);
			if (index >= 0 && index < slots.length) {
				CharacterEquipment selected_equipment = find_equipped(slots[index]);
				if (selected_equipment != null) {
					label.setIcon(GameIconRegistry.equipment(
							selected_equipment.get_equipment_id(), 48));
					label.setToolTipText(selected_equipment.get_equipment()
							.get_equipment_name());
				} else {
					label.setIcon(null);
					label.setToolTipText("尚未穿戴");
				}
			}
			return label;
		}
	}

	private void refresh_character() {
		Character refreshed = battle_service.load_character(character.get_character_id());
		if (refreshed != null) character = refreshed;
		load_equipment();
	}

	private JPanel panel(int x, int y, int w, int h) {
		JPanel panel = new JPanel(null);
		panel.setBounds(x, y, w, h);
		panel.setBorder(new LineBorder(MedievalTheme.GOLD, 1));
		return panel;
	}

	private JLabel label(String text, int style, int size, int x, int y, int w, int h) {
		JLabel label = new JLabel(text);
		label.setFont(MedievalTheme.font(style, size));
		label.setHorizontalAlignment(SwingConstants.CENTER);
		label.setBounds(x, y, w, h);
		return label;
	}

	private String equipment_type_name(String type) {
		if ("WEAPON".equals(type)) return "武器";
		if ("OFF_HAND".equals(type)) return "副手";
		if ("ARMOR".equals(type)) return "護甲";
		if ("SHOES".equals(type)) return "鞋子";
		return "飾品";
	}

	private String slot_name(String slot) {
		if ("WEAPON".equals(slot)) return "武器";
		if ("OFF_HAND".equals(slot)) return "副手";
		if ("ARMOR".equals(slot)) return "護甲";
		if ("SHOES".equals(slot)) return "鞋子";
		if ("ACCESSORY_1".equals(slot)) return "飾品一";
		if ("ACCESSORY_2".equals(slot)) return "飾品二";
		return slot;
	}

	private String stat_name(String type) {
		if ("PHYSICAL_PENETRATION".equals(type)) return "物理穿透";
		if ("CRITICAL_RATE".equals(type)) return "爆擊機率";
		if ("PHYSICAL_LIFESTEAL".equals(type)) return "物理吸血";
		return type;
	}

	private String number_text(double value) {
		return value == (int) value ? String.valueOf((int) value) : String.valueOf(value);
	}
}
