package controller;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class BattleResultUi extends JDialog {
	private static final long serialVersionUID = 1L;

	private BattleTestUi battle_ui;
	private boolean returning;

	public BattleResultUi(BattleTestUi battle_ui, boolean victory,
			String opponent_name, String details) {
		super(battle_ui, true);
		this.battle_ui = battle_ui;
		setTitle(victory ? "戰鬥勝利" : "戰鬥失敗");
		setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
		setBounds(300, 120, 650, 570);
		setResizable(false);
		setLocationRelativeTo(battle_ui);
		addWindowListener(new WindowAdapter() {
			@Override public void windowClosing(WindowEvent e) {
				confirm_and_return();
			}
		});

		JPanel root = new JPanel();
		root.setLayout(null);
		root.setBackground(MedievalTheme.NIGHT);
		root.setBorder(new EmptyBorder(15, 15, 15, 15));
		setContentPane(root);

		JPanel card = new JPanel();
		card.setLayout(null);
		card.setBackground(new Color(48, 37, 28));
		card.setBorder(new LineBorder(victory ? MedievalTheme.GOLD_LIGHT
				: MedievalTheme.BLOOD, 3));
		card.setBounds(25, 20, 585, 475);
		root.add(card);

		JLabel english_title = new JLabel(victory ? "V I C T O R Y" : "D E F E A T");
		english_title.setFont(MedievalTheme.font(Font.BOLD, 38));
		english_title.setForeground(victory ? MedievalTheme.GOLD_LIGHT : new Color(220, 90, 78));
		english_title.setHorizontalAlignment(SwingConstants.CENTER);
		english_title.setBounds(60, 28, 465, 55);
		card.add(english_title);

		JLabel subtitle = new JLabel(victory
				? "成功擊敗「" + opponent_name + "」"
				: "冒險者在「" + opponent_name + "」面前倒下");
		subtitle.setFont(MedievalTheme.font(Font.BOLD, 18));
		subtitle.setHorizontalAlignment(SwingConstants.CENTER);
		subtitle.setBounds(45, 92, 495, 32);
		card.add(subtitle);

		JTextArea result = new JTextArea(details);
		result.setEditable(false);
		result.setLineWrap(true);
		result.setWrapStyleWord(true);
		result.setFont(MedievalTheme.font(Font.PLAIN, 16));
		result.setBorder(new EmptyBorder(15, 18, 15, 18));
		JScrollPane scroll = new JScrollPane(result);
		scroll.setBounds(55, 140, 475, 235);
		card.add(scroll);

		JLabel hint = new JLabel("可再次挑戰同一關，或返回先前選擇的地區");
		hint.setHorizontalAlignment(SwingConstants.CENTER);
		hint.setBounds(130, 388, 325, 25);
		card.add(hint);

		JButton confirm = new JButton("返回冒險地圖");
		confirm.setBounds(55, 425, 220, 45);
		confirm.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				confirm_and_return();
			}
		});
		card.add(confirm);
		JButton repeat = new JButton("連續挑戰同一關");
		repeat.setBounds(310, 425, 220, 45);
		repeat.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				repeat_battle();
			}
		});
		card.add(repeat);
		MedievalTheme.style_tree(root);
		english_title.setForeground(victory ? MedievalTheme.GOLD_LIGHT : new Color(220, 90, 78));
	}

	private void confirm_and_return() {
		if (returning) return;
		returning = true;
		dispose();
		battle_ui.return_after_result();
	}

	private void repeat_battle() {
		if (returning) return;
		returning = true;
		dispose();
		battle_ui.repeat_after_result();
	}
}
