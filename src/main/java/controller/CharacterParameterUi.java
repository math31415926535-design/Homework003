package controller;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import model.character.Character;

public class CharacterParameterUi extends JFrame {
	private static final long serialVersionUID = 1L;

	private GameHomeParent game_home_ui;
	private BattleTestUi battle_ui;
	private Character character;
	private JTextField level_field;
	private JTextField hp_field;
	private JTextField mp_field;
	private JTextField atk_field;
	private JTextField ap_field;
	private JTextField def_field;
	private JTextField speed_field;
	private JCheckBox auto_growth;
	private boolean applied;

	public CharacterParameterUi(GameHomeParent game_home_ui, Character character) {
		this.game_home_ui = game_home_ui;
		this.character = character;
		create_ui();
		load_values();
		MedievalTheme.finish(this);
	}

	public CharacterParameterUi(BattleTestUi battle_ui, Character character) {
		this.battle_ui = battle_ui;
		this.character = character;
		create_ui();
		load_values();
		MedievalTheme.finish(this);
	}

	private void create_ui() {
		setTitle("角色參數設定");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(330, 60, 500, 650);
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosed(WindowEvent e) {
				if (!applied) {
					close_parent();
				}
			}
		});

		JPanel content_pane = new JPanel();
		content_pane.setBackground(new Color(233, 241, 228));
		content_pane.setBorder(new EmptyBorder(10, 10, 10, 10));
		content_pane.setLayout(null);
		setContentPane(content_pane);

		JLabel title = new JLabel("調整角色參數");
		title.setFont(new Font("Microsoft JhengHei", Font.BOLD, 24));
		title.setHorizontalAlignment(SwingConstants.CENTER);
		title.setBounds(120, 15, 240, 40);
		content_pane.add(title);

		level_field = create_field(content_pane, "等級", 75);
		auto_growth = new JCheckBox("依職業成長值自動計算");
		auto_growth.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 15));
		auto_growth.setBackground(new Color(233, 241, 228));
		auto_growth.setSelected(true);
		auto_growth.setBounds(175, 115, 230, 30);
		auto_growth.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				set_stat_editable(!auto_growth.isSelected());
				if (auto_growth.isSelected()) {
					show_growth_values();
				}
			}
		});
		content_pane.add(auto_growth);

		hp_field = create_field(content_pane, "HP", 160);
		mp_field = create_field(content_pane, "MP", 210);
		atk_field = create_field(content_pane, "ATK", 260);
		ap_field = create_field(content_pane, "AP", 310);
		def_field = create_field(content_pane, "DEF", 360);
		speed_field = create_field(content_pane, "SPEED", 410);
		set_stat_editable(false);

		JButton calculate_button = new JButton("重新計算");
		calculate_button.setFont(new Font("Microsoft JhengHei", Font.BOLD, 15));
		calculate_button.setBounds(75, 480, 150, 40);
		calculate_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				show_growth_values();
			}
		});
		content_pane.add(calculate_button);

		JButton apply_button = new JButton("套用參數");
		apply_button.setFont(new Font("Microsoft JhengHei", Font.BOLD, 15));
		apply_button.setBounds(255, 480, 150, 40);
		apply_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				apply_parameter();
			}
		});
		content_pane.add(apply_button);

		JButton cancel_button = new JButton("取消");
		cancel_button.setFont(new Font("Microsoft JhengHei", Font.BOLD, 15));
		cancel_button.setBounds(165, 545, 150, 40);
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
		level_field.setText(String.valueOf(character.get_level()));
		show_growth_values();
	}

	private void show_growth_values() {
		try {
			int level = Integer.parseInt(level_field.getText());
			if (level < 1) {
				return;
			}
			hp_field.setText(String.valueOf(character.get_base_hp()
					+ character.get_growth_hp() * (level - 1)));
			mp_field.setText(String.valueOf(character.get_base_mp()
					+ character.get_growth_mp() * (level - 1)));
			atk_field.setText(String.valueOf(character.get_base_atk()
					+ character.get_growth_atk() * (level - 1)));
			ap_field.setText(String.valueOf(character.get_base_ap()
					+ character.get_growth_ap() * (level - 1)));
			def_field.setText(String.valueOf(character.get_base_def()
					+ character.get_growth_def() * (level - 1)));
			speed_field.setText(String.valueOf(character.get_base_speed()
					+ character.get_growth_speed() * (level - 1)));
		} catch (NumberFormatException e) {
			return;
		}
	}

	private void set_stat_editable(boolean editable) {
		JTextField fields[] = {hp_field, mp_field, atk_field, ap_field, def_field, speed_field};
		for (int i = 0; i < fields.length; i++) {
			fields[i].setEditable(editable);
			fields[i].setBackground(editable ? Color.WHITE : new Color(232, 232, 232));
		}
	}

	private void apply_parameter() {
		try {
			int level = parse_positive(level_field, "等級");
			character.set_level(level);
			if (auto_growth.isSelected()) {
				character.calculate_level_stats();
			} else {
				character.get_hp().set_base_value(parse_positive(hp_field, "HP"));
				character.get_mp().set_base_value(parse_non_negative(mp_field, "MP"));
				character.get_atk().set_base_value(parse_non_negative(atk_field, "ATK"));
				character.get_ap().set_base_value(parse_non_negative(ap_field, "AP"));
				character.get_def().set_base_value(parse_non_negative(def_field, "DEF"));
				character.get_speed().set_base_value(parse_positive(speed_field, "SPEED"));
				character.recalculate_stats();
			}
			character.set_current_hp(character.get_hp().get_actual_value());
			character.set_current_mp(character.get_mp().get_actual_value());
			applied = true;
			if (game_home_ui != null) {
				game_home_ui.apply_character_parameter(character);
			}
			if (battle_ui != null) {
				battle_ui.apply_character_parameter(character);
			}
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

	private void close_parent() {
		if (game_home_ui != null) {
			game_home_ui.close_child_window();
		}
		if (battle_ui != null) {
			battle_ui.cancel_parameter_setting();
		}
	}
}
