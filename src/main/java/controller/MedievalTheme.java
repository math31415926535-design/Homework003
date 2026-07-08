package controller;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.io.File;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JScrollBar;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicScrollBarUI;

public final class MedievalTheme {

	public static final Color NIGHT = new Color(24, 20, 17);
	public static final Color LEATHER = new Color(52, 39, 29);
	public static final Color LEATHER_LIGHT = new Color(82, 57, 37);
	public static final Color PARCHMENT = new Color(232, 214, 169);
	public static final Color PARCHMENT_LIGHT = new Color(247, 235, 199);
	public static final Color INK = new Color(48, 34, 24);
	public static final Color GOLD = new Color(190, 145, 61);
	public static final Color GOLD_LIGHT = new Color(229, 194, 111);
	public static final Color BLOOD = new Color(133, 42, 35);
	public static final Color MANA = new Color(49, 78, 127);

	private MedievalTheme() {
	}

	public static Font font(int style, int size) {
		return new Font("Microsoft JhengHei", style, size);
	}

	public static void finish(JFrame frame) {
		frame.getContentPane().setBackground(NIGHT);
		style_tree(frame.getContentPane());
	}

	public static void restore_window(final JFrame frame) {
		if (frame == null || !frame.isDisplayable()) {
			return;
		}
		frame.setEnabled(true);
		frame.setVisible(true);
		frame.setState(JFrame.NORMAL);
		frame.setAlwaysOnTop(true);
		frame.toFront();
		frame.requestFocus();
		frame.requestFocusInWindow();
		SwingUtilities.invokeLater(new Runnable() {
			@Override
			public void run() {
				frame.setAlwaysOnTop(false);
				frame.toFront();
				frame.requestFocusInWindow();
			}
		});
	}

	public static void style_tree(Component component) {
		if (component instanceof JButton) {
			JButton button = (JButton) component;
			if (!(button.getParent() instanceof JScrollBar)) {
				style_button(button);
			}
		} else if (component instanceof JComboBox<?>) {
			JComboBox<?> combo = (JComboBox<?>) component;
			combo.setFont(font(Font.BOLD, Math.max(14, combo.getFont().getSize())));
			combo.setBackground(PARCHMENT_LIGHT);
			combo.setForeground(INK);
			combo.setBorder(new LineBorder(GOLD, 1));
		} else if (component instanceof JTextArea) {
			JTextArea area = (JTextArea) component;
			area.setBackground(PARCHMENT_LIGHT);
			area.setForeground(INK);
			area.setCaretColor(INK);
			area.setFont(font(Font.PLAIN, Math.max(14, area.getFont().getSize())));
		} else if (component instanceof JTextPane) {
			JTextPane pane = (JTextPane) component;
			pane.setBackground(PARCHMENT_LIGHT);
			pane.setForeground(INK);
			pane.setFont(font(Font.PLAIN, Math.max(14, pane.getFont().getSize())));
		} else if (component instanceof JTextField) {
			JTextField field = (JTextField) component;
			field.setBackground(PARCHMENT_LIGHT);
			field.setForeground(INK);
			field.setCaretColor(INK);
			field.setBorder(new CompoundBorder(new LineBorder(GOLD, 1), new EmptyBorder(3, 7, 3, 7)));
		} else if (component instanceof JList<?>) {
			JList<?> list = (JList<?>) component;
			list.setBackground(new Color(39, 31, 25));
			list.setForeground(PARCHMENT_LIGHT);
			list.setSelectionBackground(LEATHER_LIGHT);
			list.setSelectionForeground(GOLD_LIGHT);
			list.setFont(font(Font.PLAIN, Math.max(14, list.getFont().getSize())));
		} else if (component instanceof JCheckBox) {
			JCheckBox check_box = (JCheckBox) component;
			check_box.setOpaque(false);
			check_box.setForeground(PARCHMENT_LIGHT);
			check_box.setFont(font(Font.PLAIN, Math.max(14, check_box.getFont().getSize())));
		} else if (component instanceof JTable) {
			JTable table = (JTable) component;
			table.setBackground(PARCHMENT_LIGHT);
			table.setForeground(INK);
			table.setGridColor(GOLD);
			table.setSelectionBackground(LEATHER_LIGHT);
			table.setSelectionForeground(PARCHMENT_LIGHT);
			table.setFont(font(Font.PLAIN, Math.max(13, table.getFont().getSize())));
			table.getTableHeader().setBackground(LEATHER_LIGHT);
			table.getTableHeader().setForeground(PARCHMENT_LIGHT);
			table.getTableHeader().setFont(font(Font.BOLD, 14));
		} else if (component instanceof JLabel) {
			JLabel label = (JLabel) component;
			label.setForeground(PARCHMENT_LIGHT);
			label.setFont(font(label.getFont().getStyle(), label.getFont().getSize()));
		} else if (component instanceof JProgressBar) {
			JProgressBar bar = (JProgressBar) component;
			bar.setForeground(BLOOD);
			bar.setBackground(NIGHT);
			bar.setBorder(new LineBorder(GOLD, 1));
			bar.setFont(font(Font.BOLD, Math.max(12, bar.getFont().getSize())));
		} else if (component instanceof JPanel
				&& !(component instanceof MedievalBackgroundPanel)) {
			JPanel panel = (JPanel) component;
			// Swing 的 opaque 元件不可使用半透明背景，否則動畫重繪會累積殘影。
			panel.setOpaque(true);
			panel.setDoubleBuffered(true);
			panel.setBackground(new Color(48, 37, 28));
			style_border(panel);
		} else if (component instanceof JScrollPane) {
			JScrollPane scroll = (JScrollPane) component;
			scroll.setBorder(new LineBorder(GOLD, 1));
			scroll.getViewport().setBackground(PARCHMENT_LIGHT);
			style_scroll_bar(scroll.getHorizontalScrollBar());
			style_scroll_bar(scroll.getVerticalScrollBar());
		} else if (component instanceof JScrollBar) {
			style_scroll_bar((JScrollBar) component);
		} else if (component instanceof JViewport) {
			((JViewport) component).setBackground(PARCHMENT_LIGHT);
		}

		if (component instanceof Container) {
			Component children[] = ((Container) component).getComponents();
			for (int i = 0; i < children.length; i++) {
				style_tree(children[i]);
			}
		}
	}

	public static void style_button(JButton button) {
		button.setFont(font(Font.BOLD, Math.max(14, button.getFont().getSize())));
		button.setBackground(LEATHER_LIGHT);
		button.setForeground(PARCHMENT_LIGHT);
		button.setFocusPainted(false);
		button.setContentAreaFilled(true);
		button.setOpaque(true);
		button.setBorder(new CompoundBorder(
				new LineBorder(GOLD, 2),
				new EmptyBorder(6, 12, 6, 12)));
	}

	private static void style_scroll_bar(final JScrollBar scroll_bar) {
		scroll_bar.setBackground(LEATHER);
		scroll_bar.setForeground(GOLD);
		scroll_bar.setUnitIncrement(18);
		scroll_bar.setUI(new BasicScrollBarUI() {
			@Override
			protected void configureScrollBarColors() {
				trackColor = LEATHER;
				trackHighlightColor = LEATHER_LIGHT;
				thumbColor = GOLD;
				thumbDarkShadowColor = INK;
				thumbHighlightColor = GOLD_LIGHT;
				thumbLightShadowColor = LEATHER_LIGHT;
			}

			@Override
			protected JButton createDecreaseButton(int orientation) {
				return create_scroll_button(orientation);
			}

			@Override
			protected JButton createIncreaseButton(int orientation) {
				return create_scroll_button(orientation);
			}
		});
	}

	private static JButton create_scroll_button(int orientation) {
		BasicArrowButton button = new BasicArrowButton(
				orientation, LEATHER_LIGHT, GOLD, GOLD_LIGHT, NIGHT);
		button.setBorder(new LineBorder(GOLD, 1));
		button.setFocusPainted(false);
		return button;
	}

	private static void style_border(JPanel panel) {
		if (panel.getBorder() instanceof TitledBorder) {
			TitledBorder current = (TitledBorder) panel.getBorder();
			TitledBorder styled = BorderFactory.createTitledBorder(
					new LineBorder(GOLD, 1), current.getTitle());
			styled.setTitleColor(GOLD_LIGHT);
			styled.setTitleFont(font(Font.BOLD, 15));
			panel.setBorder(styled);
		} else if (panel.getBorder() != null) {
			panel.setBorder(new LineBorder(GOLD, 1));
		}
	}

	public static class MedievalBackgroundPanel extends JPanel {
		private static final long serialVersionUID = 1L;

		private Image background;
		private int overlay_alpha;

		public MedievalBackgroundPanel(int overlay_alpha) {
			this.overlay_alpha = overlay_alpha;
			setLayout(null);
			setOpaque(true);
			background = load_background();
		}

		@Override
		protected void paintComponent(Graphics graphics) {
			super.paintComponent(graphics);
			Graphics2D g2 = (Graphics2D) graphics.create();
			g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
					RenderingHints.VALUE_INTERPOLATION_BICUBIC);
			if (background != null) {
				double scale = Math.max(
						getWidth() / (double) background.getWidth(null),
						getHeight() / (double) background.getHeight(null));
				int width = (int) Math.ceil(background.getWidth(null) * scale);
				int height = (int) Math.ceil(background.getHeight(null) * scale);
				int x = (getWidth() - width) / 2;
				int y = (getHeight() - height) / 2;
				g2.drawImage(background, x, y, width, height, null);
			} else {
				g2.setColor(LEATHER);
				g2.fillRect(0, 0, getWidth(), getHeight());
			}
			g2.setColor(new Color(18, 14, 12, overlay_alpha));
			g2.fillRect(0, 0, getWidth(), getHeight());
			g2.setColor(new Color(190, 145, 61, 110));
			g2.drawRect(9, 9, getWidth() - 19, getHeight() - 19);
			g2.drawRect(13, 13, getWidth() - 27, getHeight() - 27);
			g2.dispose();
		}

		private Image load_background() {
			File file = new File("picture/EuP.jpg");
			if (file.isFile()) {
				return new ImageIcon(file.getAbsolutePath()).getImage();
			}
			java.net.URL resource = MedievalTheme.class.getResource("/picture/EuP.jpg");
			return resource == null ? null : new ImageIcon(resource).getImage();
		}
	}
}
