package controller;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import model.battle.BattleMonster;
import model.character.Stat;

public class MonsterParameterUi extends JFrame {
	private static final long serialVersionUID = 1L;

	private BattleTestUi battle_ui;
	private BattleMonster battle_monster;
	private JTextField level_field;
	private JTextField hp_field;
	private JTextField mp_field;
	private JTextField atk_field;
	private JTextField ap_field;
	private JTextField def_field;
	private JTextField speed_field;
	private boolean applied;

	public MonsterParameterUi(BattleTestUi battle_ui, BattleMonster battle_monster) {
		this.battle_ui = battle_ui;
		this.battle_monster = battle_monster;
		create_ui();
		load_values();
		MedievalTheme.finish(this);
	}

	private void create_ui() {
		setTitle("敵方參數設定");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(330, 70, 500, 600);
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosed(WindowEvent e) {
				if (!applied) {
					battle_ui.cancel_parameter_setting();
				}
			}
		});

		JPanel content_pane = new JPanel();
		content_pane.setBackground(new Color(244, 234, 226));
		content_pane.setBorder(new EmptyBorder(10, 10, 10, 10));
		content_pane.setLayout(null);
		setContentPane(content_pane);

		JLabel title = new JLabel("調整敵方參數");
		title.setFont(new Font("Microsoft JhengHei", Font.BOLD, 24));
		title.setHorizontalAlignment(SwingConstants.CENTER);
		title.setBounds(120, 15, 240, 40);
		content_pane.add(title);

		level_field = create_field(content_pane, "等級", 75);
		hp_field = create_field(content_pane, "HP", 125);
		mp_field = create_field(content_pane, "MP", 175);
		atk_field = create_field(content_pane, "ATK", 225);
		ap_field = create_field(content_pane, "AP", 275);
		def_field = create_field(content_pane, "DEF", 325);
		speed_field = create_field(content_pane, "SPEED", 375);

		JButton apply_button = new JButton("套用參數");
		apply_button.setFont(new Font("Microsoft JhengHei", Font.BOLD, 16));
		apply_button.setBounds(80, 450, 150, 42);
		apply_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				apply_parameter();
			}
		});
		content_pane.add(apply_button);

		JButton cancel_button = new JButton("取消");
		cancel_button.setFont(new Font("Microsoft JhengHei", Font.BOLD, 16));
		cancel_button.setBounds(255, 450, 150, 42);
		cancel_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				dispose();
			}
		});
		content_pane.add(cancel_button);
	}

	private JTextField create_field(JPanel panel, String name, int y) {
		JLabel label = new JLabel(name);
		label.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 16));
		label.setHorizontalAlignment(SwingConstants.RIGHT);
		label.setBounds(70, y, 90, 30);
		panel.add(label);

		JTextField field = new JTextField();
		field.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 16));
		field.setBounds(175, y, 230, 30);
		panel.add(field);
		return field;
	}

	private void load_values() {
		level_field.setText(String.valueOf(battle_monster.get_level()));
		hp_field.setText(String.valueOf(battle_monster.get_hp().get_actual_value()));
		mp_field.setText(String.valueOf(battle_monster.get_mp().get_actual_value()));
		atk_field.setText(String.valueOf(battle_monster.get_atk().get_actual_value()));
		ap_field.setText(String.valueOf(battle_monster.get_ap().get_actual_value()));
		def_field.setText(String.valueOf(battle_monster.get_def().get_actual_value()));
		speed_field.setText(String.valueOf(battle_monster.get_speed().get_actual_value()));
	}

	private void apply_parameter() {
		try {
			battle_monster.set_level(parse_positive(level_field, "等級"));
			battle_monster.set_hp(new Stat(parse_positive(hp_field, "HP")));
			battle_monster.set_mp(new Stat(parse_non_negative(mp_field, "MP")));
			battle_monster.set_atk(new Stat(parse_non_negative(atk_field, "ATK")));
			battle_monster.set_ap(new Stat(parse_non_negative(ap_field, "AP")));
			battle_monster.set_def(new Stat(parse_non_negative(def_field, "DEF")));
			battle_monster.set_speed(new Stat(parse_positive(speed_field, "SPEED")));
			battle_monster.set_current_hp(battle_monster.get_hp().get_actual_value());
			battle_monster.set_current_mp(battle_monster.get_mp().get_actual_value());
			applied = true;
			battle_ui.apply_monster_parameter();
			dispose();
		} catch (NumberFormatException e) {
			MedievalDialog.show_message(this, e.getMessage());
		}
	}

	private int parse_positive(JTextField field, String name) {
		int value = Integer.parseInt(field.getText());
		if (value <= 0) {
			throw new NumberFormatException(name + " 必須大於 0。");
		}
		return value;
	}

	private int parse_non_negative(JTextField field, String name) {
		int value = Integer.parseInt(field.getText());
		if (value < 0) {
			throw new NumberFormatException(name + " 不可小於 0。");
		}
		return value;
	}
}
