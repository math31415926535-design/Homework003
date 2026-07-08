package controller;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import model.account.Member;

public class AdminHomeUi extends JFrame {
	private static final long serialVersionUID = 1L;

	private Member member;

	public AdminHomeUi(Member member) {
		if (member == null || !member.is_admin()) {
			throw new IllegalArgumentException("僅限管理員進入。");
		}
		this.member = member;
		setTitle("王國管理員中樞");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(190, 70, 900, 620);
		setResizable(false);

		MedievalTheme.MedievalBackgroundPanel root =
				new MedievalTheme.MedievalBackgroundPanel(175);
		setContentPane(root);

		JPanel card = new JPanel();
		card.setLayout(null);
		card.setBounds(190, 65, 520, 455);
		root.add(card);

		JLabel title = new JLabel("王國管理員中樞");
		title.setFont(MedievalTheme.font(Font.BOLD, 30));
		title.setHorizontalAlignment(SwingConstants.CENTER);
		title.setBounds(75, 35, 370, 45);
		card.add(title);

		JLabel account = new JLabel("已登入：" + member.get_name() + "　｜　身分：管理員");
		account.setHorizontalAlignment(SwingConstants.CENTER);
		account.setBounds(65, 88, 390, 28);
		card.add(account);

		JButton game_button = new JButton("進入遊戲");
		game_button.setBounds(90, 145, 340, 55);
		game_button.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				new CharacterSelectUi(member).setVisible(true);
				dispose();
			}
		});
		card.add(game_button);

		JButton database_button = new JButton("王國典籍・資料庫管理");
		database_button.setBounds(90, 220, 340, 50);
		database_button.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				new DatabaseManagementUi(member).setVisible(true);
				dispose();
			}
		});
		card.add(database_button);

		JButton skill_create_button = new JButton("技能建立器");
		skill_create_button.setBounds(90, 285, 340, 50);
		skill_create_button.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				new SkillCreateUi(member).setVisible(true);
				dispose();
			}
		});
		card.add(skill_create_button);

		JLabel warning = new JLabel("資料庫與測試參數僅限管理員使用");
		warning.setHorizontalAlignment(SwingConstants.CENTER);
		warning.setBounds(90, 345, 340, 28);
		card.add(warning);

		JButton logout = new JButton("登出");
		logout.setBounds(170, 385, 180, 45);
		logout.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				new HomeUi().setVisible(true);
				dispose();
			}
		});
		card.add(logout);
		MedievalTheme.finish(this);
	}
}
