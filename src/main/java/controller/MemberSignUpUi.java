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

import model.account.Member;
import service.impl.MemberServiceImpl;

public class MemberSignUpUi extends JFrame {
	private static final long serialVersionUID = 1L;

	private JTextField username_field;
	private JPasswordField password_field;
	private JPasswordField confirm_field;
	private JTextField name_field;
	private MemberServiceImpl member_service = new MemberServiceImpl();

	public MemberSignUpUi() {
		setTitle("建立冒險者帳號");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(190, 55, 900, 660);
		setResizable(false);
		MedievalTheme.MedievalBackgroundPanel root =
				new MedievalTheme.MedievalBackgroundPanel(180);
		setContentPane(root);

		JPanel card = new JPanel();
		card.setLayout(null);
		card.setBounds(225, 45, 450, 530);
		root.add(card);

		JLabel title = new JLabel("登記冒險者名冊");
		title.setFont(MedievalTheme.font(Font.BOLD, 28));
		title.setHorizontalAlignment(SwingConstants.CENTER);
		title.setBounds(70, 25, 310, 45);
		card.add(title);

		username_field = add_field(card, "登入帳號", 95, false);
		password_field = (JPasswordField) add_field(card, "登入密碼", 160, true);
		confirm_field = (JPasswordField) add_field(card, "確認密碼", 225, true);
		name_field = add_field(card, "玩家稱呼", 290, false);

		JLabel rule = new JLabel("帳號與密碼至少 4 個字元");
		rule.setHorizontalAlignment(SwingConstants.CENTER);
		rule.setBounds(90, 350, 270, 25);
		card.add(rule);

		JButton create_button = new JButton("建立帳號並創建角色");
		create_button.setBounds(70, 390, 310, 48);
		create_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				register();
			}
		});
		card.add(create_button);

		JButton back_button = new JButton("返回登入");
		back_button.setBounds(145, 455, 160, 42);
		back_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				new MemberLoginUi().setVisible(true);
				dispose();
			}
		});
		card.add(back_button);
		MedievalTheme.finish(this);
	}

	private JTextField add_field(JPanel card, String label_text, int y, boolean password) {
		JLabel label = new JLabel(label_text);
		label.setFont(MedievalTheme.font(Font.BOLD, 15));
		label.setBounds(45, y, 90, 38);
		card.add(label);
		JTextField field = password ? new JPasswordField() : new JTextField();
		field.setBounds(145, y, 250, 38);
		card.add(field);
		return field;
	}

	private void register() {
		String username = username_field.getText().trim();
		String password = new String(password_field.getPassword());
		String name = name_field.getText().trim();
		if (username.length() < 4 || password.length() < 4 || name.equals("")) {
			MedievalDialog.show_message(this,
					"資料不完整；帳號與密碼至少需要 4 個字元，玩家稱呼不可空白。");
			return;
		}
		if (!password.equals(new String(confirm_field.getPassword()))) {
			MedievalDialog.show_message(this, "兩次輸入的密碼不一致。");
			return;
		}
		if (!member_service.username_is_available(username)) {
			MedievalDialog.show_message(this, "這個帳號已被使用。");
			return;
		}
		Member member = member_service.register(username, password, name);
		if (member == null) {
			MedievalDialog.show_message(this,
					"帳號建立失敗，請確認資料庫連線與資料表版本。");
			return;
		}
		new CharacterSelectUi(member).setVisible(true);
		dispose();
	}
}
