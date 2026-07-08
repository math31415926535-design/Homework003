package controller;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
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

import model.buff.BattleBuff;
import model.buff.BuffEffect;

public final class BattleStatusUiSupport {

	private BattleStatusUiSupport() {
	}

	public static ImageIcon buff_icon(BattleBuff battle_buff, int size) {
		ImageIcon source = GameIconRegistry.buff(
				battle_buff.get_buff().get_buff_id(), size);
		return add_numbers(source, size, battle_buff.get_stack_count(),
				battle_buff.get_remaining_turns());
	}

	public static String buff_tooltip(BattleBuff battle_buff) {
		return "<html><b>" + battle_buff.get_buff().get_buff_name()
				+ "</b><br>" + battle_buff.get_buff().get_buff_description()
				+ "<br>" + duration_text(battle_buff)
				+ (battle_buff.get_stack_count() > 1
						? "<br>目前層數：" + battle_buff.get_stack_count() : "")
				+ "</html>";
	}

	public static JPanel create_detail_panel(final BattleBuff buffs[],
			int width, int height) {
		JPanel panel = new JPanel(null);
		panel.setBorder(new LineBorder(MedievalTheme.GOLD, 1));

		JLabel title = new JLabel("當前持有狀態");
		title.setFont(MedievalTheme.font(Font.BOLD, 18));
		title.setHorizontalAlignment(SwingConstants.CENTER);
		title.setBounds(10, 5, width - 20, 28);
		panel.add(title);

		final DefaultListModel<Object> model = new DefaultListModel<Object>();
		for (int i = 0; i < buffs.length; i++) {
			model.addElement(buffs[i]);
		}

		final JList<Object> list = new JList<Object>(model);
		list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		list.setFixedCellHeight(48);
		list.setCellRenderer(new StatusRenderer());
		JScrollPane list_scroll = new JScrollPane(list);
		list_scroll.setBounds(12, 38, width / 2 - 18, height - 50);
		panel.add(list_scroll);

		final JTextPane detail = new JTextPane();
		detail.setEditable(false);
		detail.setBorder(new EmptyBorder(7, 9, 7, 9));
		JScrollPane detail_scroll = new JScrollPane(detail);
		detail_scroll.setBounds(width / 2 + 3, 38,
				width / 2 - 15, height - 50);
		panel.add(detail_scroll);

		if (!model.isEmpty()) {
			list.addListSelectionListener(new ListSelectionListener() {
				@Override
				public void valueChanged(ListSelectionEvent e) {
					if (!e.getValueIsAdjusting()) {
						show_detail(detail, list.getSelectedValue());
					}
				}
			});
			list.setSelectedIndex(0);
		}
		return panel;
	}

	private static void show_detail(JTextPane detail, Object value) {
		if (value instanceof BattleBuff) {
			BattleBuff battle_buff = (BattleBuff) value;
			String text = "【" + battle_buff.get_buff().get_buff_name() + "】\n"
					+ battle_buff.get_buff().get_buff_description() + "\n\n"
					+ effect_text(battle_buff)
					+ duration_text(battle_buff);
			if (battle_buff.get_stack_count() > 1) {
				text += "\n目前層數：" + battle_buff.get_stack_count();
			}
			detail.setText(text);
		}
		detail.setCaretPosition(0);
	}

	private static String effect_text(BattleBuff battle_buff) {
		String out = "";
		BuffEffect effects[] = battle_buff.get_buff().get_effects();
		for (int i = 0; i < effects.length; i++) {
			String type = effects[i].get_effect_type();
			if ("ADD_SHIELD".equals(type)) {
				out += "・護盾 +" + effects[i].get_int_parameter("flat_value") + "\n";
			} else if ("STAT_MULTIPLY".equals(type)) {
				out += "・" + effects[i].get_parameter("stat_name") + " "
						+ signed_percent(effects[i].get_int_parameter("percent"))
						+ "\n";
			} else if ("ACTION_END_GAIN".equals(type)) {
				out += "・行動結束後獲得 "
						+ effects[i].get_int_parameter("action_percent")
						+ "% 行動值\n";
			} else if ("NEXT_ATTACK_DAMAGE".equals(type)) {
				out += "・下一次攻擊傷害 "
						+ signed_percent(
								effects[i].get_int_parameter("percent"))
						+ "\n";
			} else if ("CRITICAL_RATE_BONUS".equals(type)) {
				out += "・爆擊機率 "
						+ signed_percent(
								effects[i].get_int_parameter("percent"))
						+ "\n";
			} else if ("DAMAGE_REFLECTION".equals(type)) {
				out += "・護盾存在期間反彈 "
						+ effects[i].get_int_parameter("reflect_percent")
						+ "% 傷害\n";
			} else if ("KILLING_INTENT".equals(type)) {
				out += "・每層殺意使本次傷害追加10%真實傷害\n";
			}
		}
		return out.equals("") ? "" : out + "\n";
	}

	private static String signed_percent(int value) {
		return (value >= 0 ? "+" : "") + value + "%";
	}

	private static String duration_text(int turns) {
		return turns < 0 ? "持續至成功觸發" : "剩餘回合：" + turns;
	}

	private static String duration_text(BattleBuff battle_buff) {
		if ("B015".equals(battle_buff.get_buff().get_buff_id())) {
			return "本場戰鬥中持續";
		}
		return duration_text(battle_buff.get_remaining_turns());
	}

	private static ImageIcon add_numbers(ImageIcon source, int size,
			int stack_count, int remaining_turns) {
		BufferedImage image = new BufferedImage(
				size, size, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		graphics.drawImage(source.getImage(), 0, 0, size, size, null);
		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
				RenderingHints.VALUE_ANTIALIAS_ON);
		if (stack_count > 1) {
			draw_badge(graphics, size, stack_count, false);
		}
		if (remaining_turns > 0) {
			draw_badge(graphics, size, remaining_turns, true);
		}
		graphics.dispose();
		return new ImageIcon(image);
	}

	private static void draw_badge(Graphics2D graphics, int size,
			int number, boolean right_side) {
		String text = number > 99 ? "99+" : String.valueOf(number);
		int badge_width = text.length() > 2 ? 23 : 17;
		int badge_height = 17;
		int x = right_side ? size - badge_width : 0;
		int y = size - badge_height;
		graphics.setColor(new Color(48, 34, 25, 230));
		graphics.fillOval(x, y, badge_width, badge_height);
		graphics.setColor(MedievalTheme.GOLD_LIGHT);
		graphics.drawOval(x, y, badge_width - 1, badge_height - 1);
		graphics.setFont(MedievalTheme.font(Font.BOLD, 11));
		java.awt.FontMetrics metrics = graphics.getFontMetrics();
		graphics.setColor(Color.WHITE);
		graphics.drawString(text,
				x + (badge_width - metrics.stringWidth(text)) / 2,
				y + (badge_height - metrics.getHeight()) / 2
						+ metrics.getAscent());
	}

	private static class StatusRenderer extends DefaultListCellRenderer {
		private static final long serialVersionUID = 1L;

		@Override
		public Component getListCellRendererComponent(JList<?> list,
				Object value, int index, boolean selected, boolean focus) {
			JLabel label = (JLabel) super.getListCellRendererComponent(
					list, "", index, selected, focus);
			label.setFont(MedievalTheme.font(Font.BOLD, 13));
			if (value instanceof BattleBuff) {
				BattleBuff battle_buff = (BattleBuff) value;
				label.setText(battle_buff.get_buff().get_buff_name());
				label.setIcon(buff_icon(battle_buff, 38));
				label.setToolTipText(buff_tooltip(battle_buff));
			}
			return label;
		}
	}
}
