package controller;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import model.account.Member;
import service.impl.MemberServiceImpl;

public class MemberLoginUi extends JFrame {
	private static final long serialVersionUID = 1L;

	private JTextField username_field;
	private JPasswordField password_field;
	private MemberServiceImpl member_service = new MemberServiceImpl();

	public MemberLoginUi() {
		setTitle("冒險者登入");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(190, 75, 900, 600);
		setResizable(false);

		MedievalTheme.MedievalBackgroundPanel root =
				new MedievalTheme.MedievalBackgroundPanel(170);
		root.setBorder(new EmptyBorder(20, 20, 20, 20));
		setContentPane(root);

		JPanel card = new JPanel();
		card.setLayout(null);
		card.setBounds(235, 70, 430, 430);
		root.add(card);

		JLabel title = new JLabel("冒險者通行證");
		title.setFont(MedievalTheme.font(Font.BOLD, 30));
		title.setHorizontalAlignment(SwingConstants.CENTER);
		title.setBounds(65, 35, 300, 45);
		card.add(title);

		JLabel note = new JLabel("登入後才能進入冒險者公會");
		note.setHorizontalAlignment(SwingConstants.CENTER);
		note.setBounds(65, 85, 300, 25);
		card.add(note);

		add_label(card, "帳號", 125);
		username_field = new JTextField();
		username_field.setText("admin");
		username_field.setBounds(125, 125, 240, 38);
		card.add(username_field);

		add_label(card, "密碼", 185);
		password_field = new JPasswordField();
		password_field.setText("1234");
		password_field.setBounds(125, 185, 240, 38);
		password_field.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				login();
			}
		});
		card.add(password_field);

		JButton login_button = new JButton("登入王國");
		login_button.setBounds(65, 260, 300, 48);
		login_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				login();
			}
		});
		card.add(login_button);

		JButton register_button = new JButton("建立新帳號");
		register_button.setBounds(65, 325, 145, 44);
		register_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				new MemberSignUpUi().setVisible(true);
				dispose();
			}
		});
		card.add(register_button);

		JButton back_button = new JButton("返回主頁");
		back_button.setBounds(220, 325, 145, 44);
		back_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				new HomeUi().setVisible(true);
				dispose();
			}
		});
		card.add(back_button);
		MedievalTheme.finish(this);
	}

	private void add_label(JPanel panel, String text, int y) {
		JLabel label = new JLabel(text);
		label.setFont(MedievalTheme.font(Font.BOLD, 16));
		label.setBounds(55, y, 60, 38);
		panel.add(label);
	}

	private void login() {
		Member member = member_service.login(username_field.getText(),
				new String(password_field.getPassword()));
		if (member == null) {
			MedievalDialog.show_message(this, "帳號或密碼不正確。");
			password_field.setText("");
			return;
		}
		if (member.is_admin()) {
			new AdminHomeUi(member).setVisible(true);
			dispose();
			return;
		}
		new CharacterSelectUi(member).setVisible(true);
		dispose();
	}
}
