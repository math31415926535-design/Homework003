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
import model.equipment.CharacterEquipment;
import model.equipment.Equipment;
import model.equipment.EquipmentStat;
import model.item.CharacterItem;
import model.shop.Shop;
import model.shop.ShopBuyback;
import model.shop.ShopEquipment;
import model.shop.ShopItem;
import model.shop.ShopMaterialRequirement;
import service.impl.EquipmentServiceImpl;
import service.impl.ShopServiceImpl;

public class ShopUi extends JFrame {
	private static final long serialVersionUID = 1L;

	private static final int BUY_ITEM = 0;
	private static final int BUY_EQUIPMENT = 1;
	private static final int SELL_ITEM = 2;
	private static final int SELL_EQUIPMENT = 3;
	private static final int BUYBACK = 4;

	private GameHomeParent parent;
	private Character character;
	private Shop shop;
	private ShopServiceImpl shop_service = new ShopServiceImpl();
	private EquipmentServiceImpl equipment_service = new EquipmentServiceImpl();
	private int mode = BUY_EQUIPMENT;
	private boolean returning;

	private ShopItem shop_items[] = new ShopItem[0];
	private ShopEquipment shop_equipments[] = new ShopEquipment[0];
	private CharacterItem sell_items[] = new CharacterItem[0];
	private CharacterEquipment sell_equipments[] = new CharacterEquipment[0];
	private ShopBuyback buybacks[] = new ShopBuyback[0];

	private JLabel title_label;
	private JLabel gold_label;
	private JLabel status_label;
	private DefaultListModel<String> product_model =
			new DefaultListModel<String>();
	private JList<String> product_list = new JList<String>(product_model);
	private JTextPane detail_text;
	private JButton action_button;

	public ShopUi(GameHomeParent parent, Character character) {
		this.parent = parent;
		this.character = character;
		shop = shop_service.load_shop("SH001");
		create_ui();
		refresh_all();
	}

	private void create_ui() {
		setTitle("冒險者商店");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(135, 25, 1000, 750);
		setResizable(false);
		addWindowListener(new WindowAdapter() {
			@Override public void windowClosed(WindowEvent e) {
				if (!returning && parent != null) {
					parent.apply_bag_character(character);
				}
			}
		});

		JPanel root = new JPanel(null);
		root.setBackground(new Color(48, 37, 27));
		root.setBorder(new EmptyBorder(10, 10, 10, 10));
		setContentPane(root);

		title_label = label(shop == null ? "冒險者商店" : shop.get_shop_name(),
				Font.BOLD, 28, 250, 12, 480, 42);
		title_label.setForeground(MedievalTheme.GOLD_LIGHT);
		root.add(title_label);

		gold_label = label("", Font.BOLD, 16, 700, 20, 240, 30);
		gold_label.setForeground(MedievalTheme.GOLD_LIGHT);
		root.add(gold_label);

		String tab_names[] = {
				"購買裝備", "購買道具", "出售道具", "出售裝備", "買回"
		};
		final int tab_modes[] = {
				BUY_EQUIPMENT, BUY_ITEM, SELL_ITEM, SELL_EQUIPMENT, BUYBACK
		};
		for (int i = 0; i < tab_names.length; i++) {
			final int selected_mode = tab_modes[i];
			JButton button = new JButton(tab_names[i]);
			button.setBounds(35 + i * 184, 65, 165, 38);
			button.addActionListener(new ActionListener() {
				@Override public void actionPerformed(ActionEvent e) {
					mode = selected_mode;
					load_product_list();
				}
			});
			root.add(button);
		}

		JPanel list_panel = panel(30, 120, 400, 455);
		root.add(list_panel);
		list_panel.add(label("商品／背包清單", Font.BOLD, 19,
				80, 10, 240, 32));
		product_list.setFont(MedievalTheme.font(Font.PLAIN, 15));
		product_list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		product_list.setFixedCellHeight(58);
		product_list.setCellRenderer(new ShopProductRenderer());
		product_list.addListSelectionListener(new ListSelectionListener() {
			@Override public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()) show_detail();
			}
		});
		JScrollPane product_scroll = new JScrollPane(product_list);
		product_scroll.setBounds(15, 52, 370, 385);
		list_panel.add(product_scroll);

		JPanel detail_panel = panel(450, 120, 500, 455);
		root.add(detail_panel);
		detail_panel.add(label("詳細資訊", Font.BOLD, 19,
				145, 10, 210, 32));
		detail_text = new JTextPane();
		detail_text.setEditable(false);
		detail_text.setFont(MedievalTheme.font(Font.PLAIN, 15));
		detail_text.setBorder(new EmptyBorder(12, 15, 12, 15));
		JScrollPane detail_scroll = new JScrollPane(detail_text);
		detail_scroll.setBounds(15, 52, 470, 325);
		detail_panel.add(detail_scroll);

		action_button = new JButton("購買選擇商品");
		action_button.setBounds(145, 392, 210, 42);
		action_button.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				perform_action();
			}
		});
		detail_panel.add(action_button);

		status_label = label("商店裝備為全職業通用的穩定選擇。",
				Font.BOLD, 14, 40, 590, 900, 28);
		status_label.setForeground(MedievalTheme.GOLD_LIGHT);
		root.add(status_label);

		JButton close_button = new JButton("返回遊戲主頁");
		close_button.setBounds(390, 640, 200, 42);
		close_button.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				returning = true;
				if (parent != null) parent.apply_bag_character(character);
				dispose();
			}
		});
		root.add(close_button);
		MedievalTheme.finish(this);
	}

	private void refresh_all() {
		Character refreshed = shop_service.load_character(
				character.get_character_id());
		if (refreshed != null) character = refreshed;
		shop_items = shop_service.load_items(
				"SH001", character.get_character_id());
		shop_equipments = shop_service.load_equipments(
				"SH001", character.get_character_id());
		sell_items = shop_service.load_sellable_items(
				character.get_character_id());
		sell_equipments = shop_service.load_sellable_equipments(
				character.get_character_id());
		buybacks = shop_service.load_buybacks(character.get_character_id());
		gold_label.setText("持有金幣：" + character.get_gold());
		load_product_list();
	}

	private void load_product_list() {
		product_model.clear();
		if (mode == BUY_ITEM) {
			for (int i = 0; i < shop_items.length; i++) {
				product_model.addElement(shop_items[i].get_item().get_item_name()
						+ "　" + shop_items[i].get_buy_price() + " 金幣");
			}
			action_button.setText("購買選擇道具");
		} else if (mode == BUY_EQUIPMENT) {
			for (int i = 0; i < shop_equipments.length; i++) {
				Equipment equipment = shop_equipments[i].get_equipment();
				product_model.addElement("Lv" + equipment.get_required_level()
						+ "　" + equipment.get_equipment_name()
						+ "　" + shop_equipments[i].get_buy_price() + " 金幣"
						+ limit_list_text(shop_equipments[i]));
			}
			action_button.setText("購買選擇裝備");
		} else if (mode == SELL_ITEM) {
			for (int i = 0; i < sell_items.length; i++) {
				product_model.addElement(sell_items[i].get_item().get_item_name()
						+ " × " + sell_items[i].get_quantity()
						+ "　售價 " + sell_items[i].get_item().get_sell_price());
			}
			action_button.setText("出售一個");
		} else if (mode == SELL_EQUIPMENT) {
			for (int i = 0; i < sell_equipments.length; i++) {
				product_model.addElement(
						sell_equipments[i].get_equipment().get_equipment_name()
						+ "　售價 "
						+ sell_equipments[i].get_equipment().get_sell_price());
			}
			action_button.setText("出售選擇裝備");
		} else {
			for (int i = 0; i < buybacks.length; i++) {
				product_model.addElement(product_name(buybacks[i])
						+ "　買回 " + buybacks[i].get_buyback_price());
			}
			action_button.setText("買回選擇物品");
		}
		if (product_model.size() > 0) product_list.setSelectedIndex(0);
		else detail_text.setText(empty_text());
	}

	private String empty_text() {
		if (mode == SELL_ITEM) return "背包中沒有可出售的道具。";
		if (mode == SELL_EQUIPMENT) return "裝備背包中沒有可出售的未穿戴裝備。";
		if (mode == BUYBACK) return "目前沒有可買回的物品。";
		return "商店目前沒有這類商品。";
	}

	private void show_detail() {
		int index = product_list.getSelectedIndex();
		if (index < 0) return;
		if (mode == BUY_ITEM && index < shop_items.length) {
			ShopItem product = shop_items[index];
			detail_text.setText("商品：" + product.get_item().get_item_name()
					+ "\n種類：" + item_type_name(
							product.get_item().get_item_type())
					+ "\n購買價格：" + product.get_buy_price() + " 金幣\n"
					+ requirement_text(product.get_material_requirements())
					+ "\n說明：\n" + product.get_item().get_description());
		} else if (mode == BUY_EQUIPMENT
				&& index < shop_equipments.length) {
			ShopEquipment product = shop_equipments[index];
			Equipment equipment = product.get_equipment();
			detail_text.setText("裝備：" + equipment.get_equipment_name()
					+ "\n部位：" + equipment_type_name(
							equipment.get_equipment_type())
					+ "\n需求等級：Lv" + equipment.get_required_level()
					+ "\n可用職業：全職業通用"
					+ "\n購買價格：" + product.get_buy_price() + " 金幣\n"
					+ limit_detail_text(product)
					+ requirement_text(product.get_material_requirements())
					+ "\n屬性：\n" + stat_text(equipment.get_equipment_id())
					+ "\n說明：\n" + equipment.get_description());
		} else if (mode == SELL_ITEM && index < sell_items.length) {
			CharacterItem owned = sell_items[index];
			detail_text.setText("道具：" + owned.get_item().get_item_name()
					+ "\n持有數量：" + owned.get_quantity()
					+ "\n出售一個可得：" + owned.get_item().get_sell_price()
					+ " 金幣\n買回價格："
					+ owned.get_item().get_sell_price()
					+ " 金幣\n\n出售後可從買回清單取回。");
		} else if (mode == SELL_EQUIPMENT
				&& index < sell_equipments.length) {
			Equipment equipment = sell_equipments[index].get_equipment();
			detail_text.setText("裝備：" + equipment.get_equipment_name()
					+ "\n需求等級：Lv" + equipment.get_required_level()
					+ "\n出售可得：" + equipment.get_sell_price()
					+ " 金幣\n買回價格："
					+ equipment.get_sell_price()
					+ " 金幣\n\n屬性：\n"
					+ stat_text(equipment.get_equipment_id())
					+ "\n出售後可從買回清單取回。");
		} else if (mode == BUYBACK && index < buybacks.length) {
			ShopBuyback buyback = buybacks[index];
			detail_text.setText("物品：" + product_name(buyback)
					+ "\n數量：" + buyback.get_quantity()
					+ "\n出售時獲得：" + buyback.get_sell_price()
					+ " 金幣\n買回需要：" + buyback.get_buyback_price()
					+ " 金幣\n\n買回不會再次消耗素材。");
		}
		detail_text.setCaretPosition(0);
	}

	private void perform_action() {
		int index = product_list.getSelectedIndex();
		if (index < 0) return;
		String result = "";
		if (mode == BUY_ITEM && index < shop_items.length) {
			result = shop_service.buy_item(character.get_character_id(),
					shop_items[index].get_id());
		} else if (mode == BUY_EQUIPMENT
				&& index < shop_equipments.length) {
			result = shop_service.buy_equipment(character.get_character_id(),
					shop_equipments[index].get_id());
		} else if (mode == SELL_ITEM && index < sell_items.length) {
			result = shop_service.sell_item(character.get_character_id(),
					sell_items[index].get_id());
		} else if (mode == SELL_EQUIPMENT
				&& index < sell_equipments.length) {
			result = shop_service.sell_equipment(character.get_character_id(),
					sell_equipments[index].get_id());
		} else if (mode == BUYBACK && index < buybacks.length) {
			result = shop_service.buy_back(character.get_character_id(),
					buybacks[index].get_id());
		}
		status_label.setText(result);
		refresh_all();
	}

	private String requirement_text(ShopMaterialRequirement requirements[]) {
		if (requirements.length == 0) return "所需素材：無\n";
		String out = "所需素材：\n";
		for (int i = 0; i < requirements.length; i++) {
			out += "・" + requirements[i].get_material_name() + " × "
					+ requirements[i].get_required_quantity() + "（持有 "
					+ requirements[i].get_owned_quantity() + "）\n";
		}
		return out;
	}

	private String limit_list_text(ShopEquipment product) {
		if (product.get_purchase_limit() <= 0) return "";
		return "　限定 " + product.get_purchased_quantity() + "/"
				+ product.get_purchase_limit();
	}

	private String limit_detail_text(ShopEquipment product) {
		if (product.get_purchase_limit() <= 0) return "購買限制：無\n";
		return "購買限制：每名角色 " + product.get_purchase_limit()
				+ " 件（已購買 " + product.get_purchased_quantity() + "）\n";
	}

	private String stat_text(String equipment_id) {
		EquipmentStat stats[] = equipment_service.load_stats(equipment_id);
		String out = "";
		for (int i = 0; i < stats.length; i++) {
			out += "・" + stat_name(stats[i].get_stat_type()) + " +"
					+ number_text(stats[i].get_modifier_value())
					+ (is_percent(stats[i]) ? "%" : "") + "\n";
		}
		return out.equals("") ? "無\n" : out;
	}

	private boolean is_percent(EquipmentStat stat) {
		return "MULTIPLIER".equals(stat.get_modifier_type())
				|| "PERCENT".equals(stat.get_modifier_type())
				|| "CRITICAL_RATE".equals(stat.get_stat_type())
				|| "PHYSICAL_LIFESTEAL".equals(stat.get_stat_type());
	}

	private String product_name(ShopBuyback buyback) {
		if ("ITEM".equals(buyback.get_product_type())) {
			return buyback.get_item() == null ? buyback.get_product_id()
					: buyback.get_item().get_item_name();
		}
		return buyback.get_equipment() == null ? buyback.get_product_id()
				: buyback.get_equipment().get_equipment_name();
	}

	private String item_type_name(String type) {
		if ("CONSUMABLE".equals(type)) return "消耗品";
		if ("SKILL_SCROLL".equals(type)) return "技能卷軸";
		if ("MATERIAL".equals(type)) return "素材";
		return "其他";
	}

	private String equipment_type_name(String type) {
		if ("WEAPON".equals(type)) return "武器";
		if ("OFF_HAND".equals(type)) return "副手";
		if ("ARMOR".equals(type)) return "護甲";
		if ("SHOES".equals(type)) return "鞋子";
		return "飾品";
	}

	private String stat_name(String type) {
		if ("PHYSICAL_PENETRATION".equals(type)) return "物理穿透";
		if ("CRITICAL_RATE".equals(type)) return "爆擊機率";
		if ("PHYSICAL_LIFESTEAL".equals(type)) return "物理吸血";
		return type;
	}

	private String number_text(double value) {
		return value == (int) value ? String.valueOf((int) value)
				: String.valueOf(value);
	}

	private class ShopProductRenderer extends DefaultListCellRenderer {
		private static final long serialVersionUID = 1L;

		@Override
		public Component getListCellRendererComponent(JList<?> list,
				Object value, int index, boolean selected, boolean focus) {
			JLabel label = (JLabel) super.getListCellRendererComponent(
					list, value, index, selected, focus);
			label.setIconTextGap(12);
			label.setBorder(new EmptyBorder(4, 8, 4, 8));
			if (mode == BUY_ITEM && index >= 0 && index < shop_items.length) {
				label.setIcon(GameIconRegistry.item(
						shop_items[index].get_item_id(), 42));
				label.setToolTipText(shop_items[index].get_item()
						.get_item_name());
			} else if (mode == BUY_EQUIPMENT && index >= 0
					&& index < shop_equipments.length) {
				label.setIcon(GameIconRegistry.equipment(
						shop_equipments[index].get_equipment_id(), 42));
				label.setToolTipText(shop_equipments[index].get_equipment()
						.get_equipment_name());
			} else if (mode == SELL_ITEM && index >= 0
					&& index < sell_items.length) {
				label.setIcon(GameIconRegistry.item(
						sell_items[index].get_item_id(), 42));
				label.setToolTipText(sell_items[index].get_item()
						.get_item_name());
			} else if (mode == SELL_EQUIPMENT && index >= 0
					&& index < sell_equipments.length) {
				label.setIcon(GameIconRegistry.equipment(
						sell_equipments[index].get_equipment_id(), 42));
				label.setToolTipText(sell_equipments[index].get_equipment()
						.get_equipment_name());
			} else if (mode == BUYBACK && index >= 0
					&& index < buybacks.length) {
				if ("ITEM".equals(buybacks[index].get_product_type())) {
					label.setIcon(GameIconRegistry.item(
							buybacks[index].get_product_id(), 42));
				} else {
					label.setIcon(GameIconRegistry.equipment(
							buybacks[index].get_product_id(), 42));
				}
				label.setToolTipText(product_name(buybacks[index]));
			} else {
				label.setIcon(null);
				label.setToolTipText(null);
			}
			return label;
		}
	}

	private JPanel panel(int x, int y, int width, int height) {
		JPanel panel = new JPanel(null);
		panel.setBounds(x, y, width, height);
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
}
