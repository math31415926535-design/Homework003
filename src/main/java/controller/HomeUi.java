package controller;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class HomeUi extends JFrame {
	private static final long serialVersionUID = 1L;

	private MedievalTheme.MedievalBackgroundPanel content_pane;

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					HomeUi frame = new HomeUi();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public HomeUi() {
		setTitle("維爾薩王國：冒險者編年史");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(180, 70, 900, 600);
		setResizable(false);

		content_pane = new MedievalTheme.MedievalBackgroundPanel(135);
		content_pane.setBorder(new EmptyBorder(20, 20, 20, 20));
		setContentPane(content_pane);

		JLabel crest = new JLabel("—  THE CHRONICLES OF VALTHERA  —");
		crest.setFont(MedievalTheme.font(Font.BOLD, 16));
		crest.setForeground(MedievalTheme.GOLD_LIGHT);
		crest.setHorizontalAlignment(SwingConstants.CENTER);
		crest.setBounds(180, 75, 540, 30);
		content_pane.add(crest);

		JLabel title = new JLabel("維爾薩王國");
		title.setFont(MedievalTheme.font(Font.BOLD, 44));
		title.setForeground(MedievalTheme.PARCHMENT_LIGHT);
		title.setHorizontalAlignment(SwingConstants.CENTER);
		title.setBounds(170, 110, 560, 65);
		content_pane.add(title);

		JLabel subtitle = new JLabel("冒 險 者 編 年 史");
		subtitle.setFont(MedievalTheme.font(Font.BOLD, 22));
		subtitle.setForeground(MedievalTheme.GOLD_LIGHT);
		subtitle.setHorizontalAlignment(SwingConstants.CENTER);
		subtitle.setBounds(250, 175, 400, 35);
		content_pane.add(subtitle);

		JButton game_button = create_home_button("冒險者登入", 300);
		game_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				new MemberLoginUi().setVisible(true);
				dispose();
			}
		});

		JLabel footer = new JLabel("登入冒險者帳號後即可整備角色並探索王國");
		footer.setFont(MedievalTheme.font(Font.PLAIN, 15));
		footer.setForeground(MedievalTheme.PARCHMENT);
		footer.setHorizontalAlignment(SwingConstants.CENTER);
		footer.setBounds(200, 455, 500, 28);
		content_pane.add(footer);
		MedievalTheme.finish(this);
	}

	private JButton create_home_button(String text, int y) {
		JButton button = new JButton(text);
		button.setFont(MedievalTheme.font(Font.BOLD, 20));
		button.setBounds(275, y, 350, 62);
		content_pane.add(button);
		MedievalTheme.style_button(button);
		return button;
	}
}
