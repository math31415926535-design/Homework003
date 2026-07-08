package controller;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import model.battle.BattleMonster;
import service.impl.TraitServiceImpl;

public class MonsterInfoUi extends JFrame {
	private static final long serialVersionUID = 1L;

	private BattleMonster monster;
	private TraitServiceImpl trait_service = new TraitServiceImpl();

	public MonsterInfoUi(BattleMonster battle_monster) {
		monster = battle_monster;
		create_ui();
	}

	private void create_ui() {
		setTitle("敵方狀態・" + monster.get_monster().get_monster_name());
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(185, 25, 900, 790);
		setResizable(false);

		MedievalTheme.MedievalBackgroundPanel root =
				new MedievalTheme.MedievalBackgroundPanel(195);
		setContentPane(root);
		root.add(label("敵方狀態", Font.BOLD, 30, 250, 18, 400, 45));

		JPanel identity = panel(40, 80, 300, 630);
		root.add(identity);
		JLabel rank = label(rank_name(), Font.BOLD, 20, 75, 25, 150, 70);
		rank.setBorder(new LineBorder(MedievalTheme.GOLD_LIGHT, 3));
		identity.add(rank);
		identity.add(label(monster.get_monster().get_monster_name(),
				Font.BOLD, 23, 20, 115, 260, 35));
		identity.add(label(trait_service.load_race_name(
				monster.get_monster().get_race_id()) + "　Lv" + monster.get_level(),
				Font.PLAIN, 16, 20, 150, 260, 28));

		JProgressBar hp = status_bar("HP", monster.get_current_hp(),
				monster.get_hp().get_actual_value(), MedievalTheme.BLOOD);
		hp.setBounds(25, 205, 250, 32);
		identity.add(hp);
		JProgressBar mp = status_bar("MP", monster.get_current_mp(),
				monster.get_mp().get_actual_value(), MedievalTheme.MANA);
		mp.setBounds(25, 250, 250, 32);
		identity.add(mp);
		JProgressBar action = status_bar("行動值", (int) monster.get_position(),
				10000, new Color(190, 122, 54));
		action.setBounds(25, 295, 250, 32);
		identity.add(action);

		identity.add(label("擊敗經驗　" + monster.get_experience_reward(),
				Font.PLAIN, 16, 25, 365, 250, 30));
		identity.add(label("擊敗金幣　" + monster.get_gold_reward(),
				Font.PLAIN, 16, 25, 405, 250, 30));
		JPanel stats = panel(365, 80, 495, 240);
		root.add(stats);
		stats.add(label("能力值", Font.BOLD, 21, 145, 12, 205, 34));
		add_stat_card(stats, "ATK", monster.get_actual_attack(), 25, 60);
		add_stat_card(stats, "AP", monster.get_actual_magic(), 255, 60);
		add_stat_card(stats, "DEF", monster.get_actual_defense(), 25, 140);
		add_stat_card(stats, "SPEED", monster.get_actual_speed(), 255, 140);

		JPanel status = BattleStatusUiSupport.create_detail_panel(
				monster.get_active_buffs(), 495, 150);
		status.setBounds(365, 340, 495, 150);
		root.add(status);

		JPanel traits = panel(365, 505, 495, 205);
		root.add(traits);
		traits.add(label("種族與個體特性", Font.BOLD, 21, 100, 8, 295, 34));
		JTextArea text = new JTextArea(create_trait_text());
		text.setEditable(false);
		text.setLineWrap(true);
		text.setWrapStyleWord(true);
		text.setBorder(new EmptyBorder(14, 18, 14, 18));
		JScrollPane scroll = new JScrollPane(text);
		scroll.setBounds(25, 45, 445, 100);
		traits.add(scroll);

		JButton close = new JButton("關閉");
		close.setBounds(160, 153, 175, 40);
		close.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				dispose();
			}
		});
		traits.add(close);

		MedievalTheme.finish(this);
		hp.setForeground(MedievalTheme.BLOOD);
		mp.setForeground(MedievalTheme.MANA);
		action.setForeground(new Color(190, 122, 54));
	}

	private String create_trait_text() {
		return "種族特性\n"
				+ trait_service.format_traits(trait_service.load_race_traits(
						monster.get_monster().get_race_id()))
				+ "\n\n個體特性\n"
				+ trait_service.format_traits(trait_service.load_monster_traits(
						monster.get_monster().get_monster_id()));
	}

	private String rank_name() {
		String id = monster.get_monster().get_rank_id();
		if ("K003".equals(id)) return "首領";
		if ("K002".equals(id)) return "菁英怪";
		return "普通怪";
	}

	private void add_stat_card(JPanel panel, String name, int value, int x, int y) {
		JPanel card = new JPanel(null);
		card.setBounds(x, y, 215, 62);
		card.setBorder(new LineBorder(MedievalTheme.GOLD, 1));
		card.add(label(name, Font.BOLD, 15, 10, 8, 85, 42));
		card.add(label(String.valueOf(value), Font.BOLD, 25, 90, 8, 110, 42));
		panel.add(card);
	}

	private JProgressBar status_bar(String name, int value, int maximum, Color color) {
		JProgressBar bar = new JProgressBar(0, Math.max(1, maximum));
		bar.setValue(Math.max(0, Math.min(value, maximum)));
		bar.setStringPainted(true);
		bar.setString(name + "　" + value + " / " + maximum);
		bar.setForeground(color);
		bar.setBackground(MedievalTheme.NIGHT);
		bar.setBorder(new LineBorder(MedievalTheme.GOLD, 1));
		return bar;
	}

	private JPanel panel(int x, int y, int width, int height) {
		JPanel panel = new JPanel(null);
		panel.setBounds(x, y, width, height);
		return panel;
	}

	private JLabel label(String text, int style, int size,
			int x, int y, int width, int height) {
		JLabel label = new JLabel(text);
		label.setFont(MedievalTheme.font(style, size));
		label.setHorizontalAlignment(SwingConstants.CENTER);
		label.setBounds(x, y, width, height);
		return label;
	}
}
