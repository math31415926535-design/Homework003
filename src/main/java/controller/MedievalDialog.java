package controller;

import java.awt.Component;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * 專案共用提示視窗，避免 Swing 預設 JOptionPane 破壞整體風格。
 */
public final class MedievalDialog {

	private static int answer;

	private MedievalDialog() {
	}

	public static void show_message(Component parent, Object message) {
		show_message(parent, message, "訊息", JOptionPane.INFORMATION_MESSAGE);
	}

	public static void show_message(Component parent, Object message,
			String title, int message_type) {
		show_dialog(parent, title, String.valueOf(message), false);
	}

	public static int show_confirm_dialog(Component parent, Object message,
			String title, int option_type) {
		return show_dialog(parent, title, String.valueOf(message), true);
	}

	private static int show_dialog(Component parent, String title,
			String message, boolean confirm) {
		answer = JOptionPane.CLOSED_OPTION;
		Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
		final JDialog dialog = owner instanceof Frame
				? new JDialog((Frame) owner, title, true)
				: new JDialog((Frame) null, title, true);
		dialog.setUndecorated(false);
		dialog.setSize(520, confirm ? 265 : 250);
		dialog.setLocationRelativeTo(parent);
		dialog.setResizable(false);

		JPanel root = new JPanel(null);
		root.setBackground(MedievalTheme.LEATHER);
		root.setBorder(new LineBorder(MedievalTheme.GOLD, 2));
		dialog.setContentPane(root);

		JLabel title_label = new JLabel(title);
		title_label.setFont(MedievalTheme.font(Font.BOLD, 20));
		title_label.setForeground(MedievalTheme.GOLD_LIGHT);
		title_label.setHorizontalAlignment(SwingConstants.CENTER);
		title_label.setBounds(25, 18, 470, 34);
		root.add(title_label);

		JTextArea text = new JTextArea(message);
		text.setEditable(false);
		text.setLineWrap(true);
		text.setWrapStyleWord(true);
		text.setBackground(MedievalTheme.PARCHMENT_LIGHT);
		text.setForeground(MedievalTheme.INK);
		text.setFont(MedievalTheme.font(Font.PLAIN, 15));
		text.setBorder(new EmptyBorder(12, 14, 12, 14));
		text.setBounds(45, 66, 430, confirm ? 100 : 92);
		root.add(text);

		if (confirm) {
			JButton yes = create_button("確定", 145, 185);
			yes.addActionListener(new ActionListener() {
				@Override public void actionPerformed(ActionEvent e) {
					answer = JOptionPane.YES_OPTION;
					dialog.dispose();
				}
			});
			root.add(yes);
			JButton no = create_button("取消", 275, 185);
			no.addActionListener(new ActionListener() {
				@Override public void actionPerformed(ActionEvent e) {
					answer = JOptionPane.NO_OPTION;
					dialog.dispose();
				}
			});
			root.add(no);
		} else {
			JButton ok = create_button("確定", 210, 180);
			ok.addActionListener(new ActionListener() {
				@Override public void actionPerformed(ActionEvent e) {
					answer = JOptionPane.OK_OPTION;
					dialog.dispose();
				}
			});
			root.add(ok);
		}
		dialog.setVisible(true);
		return answer;
	}

	private static JButton create_button(String text, int x, int y) {
		JButton button = new JButton(text);
		button.setBounds(x, y, 100, 36);
		MedievalTheme.style_button(button);
		return button;
	}
}
