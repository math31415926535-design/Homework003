package controller;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.JTextPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import model.battle.BattleCharacter;
import model.buff.BattleBuff;
import model.character.Character;
import model.character.Profession;
import model.skill.Skill;
import service.impl.BattleServiceImpl;
import service.impl.LevelServiceImpl;
import service.impl.MemberServiceImpl;
import service.impl.TraitServiceImpl;

public class CharacterInfoUi extends JFrame {
	private static final long serialVersionUID = 1L;

	private Character character;
	private BattleCharacter battle_character;
	private int turn_count;
	private double battle_time;
	private Skill equipped_skills[] = new Skill[0];
	private TraitServiceImpl trait_service = new TraitServiceImpl();
	private LevelServiceImpl level_service = new LevelServiceImpl();
	private BattleServiceImpl battle_service = new BattleServiceImpl();
	private MemberServiceImpl member_service = new MemberServiceImpl();

	public CharacterInfoUi(Character character) {
		this.character = character;
		create_ui();
	}

	public CharacterInfoUi(BattleCharacter battle_character, int turn_count, double battle_time) {
		this.character = battle_character.get_character();
		this.battle_character = battle_character;
		this.turn_count = turn_count;
		this.battle_time = battle_time;
		create_ui();
	}

	private void create_ui() {
		equipped_skills = battle_service.load_character_skills(character.get_character_id());
		setTitle("角色狀態・" + character.get_character_name());
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(35, 18, 1200, 770);
		setResizable(false);

		MedievalTheme.MedievalBackgroundPanel root =
				new MedievalTheme.MedievalBackgroundPanel(190);
		setContentPane(root);

		JLabel title = label("角色狀態", Font.BOLD, 30, 400, 18, 400, 45);
		root.add(title);

		JPanel identity = panel(30, 80, 280, 490);
		root.add(identity);
		JLabel portrait = new JLabel(GameIconRegistry.profession(
				character.get_profession_id(), 100));
		portrait.setHorizontalAlignment(SwingConstants.CENTER);
		portrait.setBounds(90, 20, 100, 100);
		identity.add(portrait);
		identity.add(label(character.get_character_name(), Font.BOLD, 23,
				10, 125, 260, 35));
		identity.add(label(get_profession_name(character.get_profession_id())
				+ "　Lv" + character.get_level(), Font.PLAIN, 16,
				10, 160, 260, 28));

		JProgressBar hp = status_bar("HP", character.get_current_hp(),
				character.get_hp().get_actual_value(), MedievalTheme.BLOOD);
		hp.setBounds(15, 205, 250, 32);
		identity.add(hp);
		JProgressBar mp = status_bar("MP", character.get_current_mp(),
				character.get_mp().get_actual_value(), MedievalTheme.MANA);
		mp.setBounds(15, 250, 250, 32);
		identity.add(mp);

		long next_exp = level_service.get_next_level_exp(character.get_level());
		JProgressBar exp = status_bar("EXP", safe_int(character.get_experience()),
				safe_int(next_exp), MedievalTheme.GOLD);
		exp.setBounds(15, 295, 250, 32);
		identity.add(exp);

		JProgressBar action = null;
		if (battle_character != null) {
			action = status_bar("行動值",
					(int) battle_character.get_position(), 10000,
					new Color(101, 142, 78));
			action.setBounds(15, 340, 250, 32);
			identity.add(action);
		}

		int info_y = battle_character == null ? 345 : 380;
		identity.add(label("持有金幣　" + character.get_gold(), Font.PLAIN, 16,
				15, info_y, 250, 28));
		identity.add(label("技能欄位　" + character.get_total_skill_slot_count(),
				Font.PLAIN, 16, 15, info_y + 30, 250, 28));
		if (battle_character != null) {
			identity.add(label("護盾 " + battle_character.get_shield()
					+ "　｜　第 " + turn_count + " 回合　｜　時間 "
					+ String.format("%.2f", battle_time), Font.PLAIN, 13,
					5, info_y + 60, 270, 28));
		}

		JPanel ability = panel(330, 80, 220, 520);
		root.add(ability);
		ability.add(label("能力值", Font.BOLD, 21, 35, 12, 150, 34));
		add_attribute_card(ability, "ATK", atk_display_value(),
				15, 55, 190, new Color(151, 70, 52));
		add_attribute_card(ability, "AP", String.valueOf(actual_ap()),
				15, 105, 190, new Color(65, 91, 145));
		add_attribute_card(ability, "DEF", String.valueOf(actual_def()),
				15, 155, 190, new Color(110, 103, 91));
		add_attribute_card(ability, "MDEF", String.valueOf(actual_mdef()),
				15, 205, 190, new Color(77, 125, 82));
		add_attribute_card(ability, "SPEED", String.valueOf(actual_speed()),
				15, 255, 190, new Color(77, 125, 82));
		JSeparator stat_separator = new JSeparator();
		stat_separator.setBounds(15, 305, 190, 2);
		ability.add(stat_separator);
		add_attribute_card(ability, "物理穿透",
				format_number(character.get_percent_physical_penetration())
				+ "% + " + character.get_flat_physical_penetration(),
				15, 320, 190, new Color(104, 75, 128));
		add_attribute_card(ability, "爆擊機率",
				format_number(character.get_critical_rate()) + "%",
				15, 365, 190, new Color(138, 91, 53));
		add_attribute_card(ability, "物理吸血",
				format_number(character.get_physical_lifesteal()) + "%",
				15, 410, 190, new Color(125, 58, 65));

		BattleBuff active_buffs[] = battle_character == null
				? new BattleBuff[0] : battle_character.get_active_buffs();

		JPanel detail = panel(570, 80, 590, 620);
		root.add(detail);
		detail.add(label("職業特性與目前狀態", Font.BOLD, 21, 120, 12, 350, 34));

		JTextArea trait_text = new JTextArea("職業特性　"
				+ trait_service.format_traits(trait_service.load_profession_traits(
						character.get_profession_id())) + equipment_effect_text());
		trait_text.setEditable(false);
		trait_text.setLineWrap(true);
		trait_text.setWrapStyleWord(true);
		trait_text.setBorder(new EmptyBorder(8, 12, 8, 12));
		JScrollPane trait_scroll = new JScrollPane(trait_text);
		trait_scroll.setBounds(20, 52, 550, 92);
		detail.add(trait_scroll);

		JPanel status = BattleStatusUiSupport.create_detail_panel(
				active_buffs, 550, 385);
		status.setBounds(20, 160, 550, 385);
		detail.add(status);

/*
		DefaultListModel<Skill> skill_model = new DefaultListModel<Skill>();
		for (int i = 0; i < equipped_skills.length; i++) {
			skill_model.addElement(equipped_skills[i]);
		}
		JList<Skill> skill_list = new JList<Skill>(skill_model);
		skill_list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		skill_list.setFixedCellHeight(58);
		skill_list.setCellRenderer(new CharacterSkillRenderer());
		JScrollPane skill_scroll = new JScrollPane(skill_list);
		skill_scroll.setBounds(20, 155, 230, 385);
		skill_scroll.setHorizontalScrollBarPolicy(
				ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		detail.add(skill_scroll);

		final JTextPane skill_text = new JTextPane();
		skill_text.setEditable(false);
		skill_text.setBorder(new EmptyBorder(8, 10, 8, 10));
		JScrollPane skill_detail_scroll = new JScrollPane(skill_text);
		skill_detail_scroll.setBounds(260, 155, 310, 385);
		skill_detail_scroll.setHorizontalScrollBarPolicy(
				ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		detail.add(skill_detail_scroll);

		if (equipped_skills.length == 0) {
			skill_text.setText("尚未攜帶技能。");
		} else {
			skill_list.addListSelectionListener(new ListSelectionListener() {
				@Override
				public void valueChanged(ListSelectionEvent e) {
					if (!e.getValueIsAdjusting()) {
						show_skill_detail(skill_text,
								((JList<?>) e.getSource()).getSelectedIndex());
					}
				}
			});
			skill_list.setSelectedIndex(0);
		}
*/

		JButton close = new JButton("關閉");
		close.setBounds(208, 558, 175, 44);
		close.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				dispose();
			}
		});
		detail.add(close);

		MedievalTheme.finish(this);
		hp.setForeground(MedievalTheme.BLOOD);
		mp.setForeground(MedievalTheme.MANA);
		exp.setForeground(MedievalTheme.GOLD);
		if (action != null) {
			action.setForeground(new Color(101, 142, 78));
		}
	}

	private void show_skill_detail(JTextPane area, int index) {
		if (index < 0 || index >= equipped_skills.length) {
			area.setText("請選擇技能查看說明。");
			return;
		}
		EffectTextStyle.set_skill_text(area,
				SkillUiSupport.create_skill_detail(equipped_skills[index],
						actual_atk(), actual_ap(), null));
	}

	private int actual_atk() {
		return battle_character == null ? character.get_atk().get_actual_value()
				: battle_character.get_actual_attack();
	}

	private String atk_display_value() {
		if (battle_character != null) {
			return String.valueOf(battle_character.get_actual_attack());
		}
		return character.get_atk().get_base_value() + " + "
				+ character.get_atk().get_base_bonus_value();
	}

	private int actual_ap() {
		return battle_character == null ? character.get_ap().get_actual_value()
				: battle_character.get_actual_magic();
	}

	private int actual_def() {
		return battle_character == null ? character.get_def().get_actual_value()
				: battle_character.get_actual_defense();
	}

	private int actual_mdef() {
		return battle_character == null ? character.get_mdef().get_actual_value()
				: battle_character.get_actual_mdef();
	}

	private int actual_speed() {
		return battle_character == null ? character.get_speed().get_actual_value()
				: battle_character.get_actual_speed();
	}

	private String equipment_effect_text() {
		String out = "";
		if (character.get_damage_reflection() > 0) {
			out += "\n裝備特性　反彈 "
					+ format_number(character.get_damage_reflection()) + "% 傷害";
		}
		if (character.get_turn_end_mp_recovery() > 0) {
			out += "\n裝備特性　回合結束恢復 "
					+ character.get_turn_end_mp_recovery() + " MP";
		}
		return out;
	}

	private String format_number(double value) {
		return value == (int) value ? String.valueOf((int) value)
				: String.valueOf(value);
	}

	private void add_compact_stat_card(JPanel panel, String name, int value,
			int x, int y, Color color) {
		JPanel card = new JPanel(null);
		card.setBounds(x, y, 130, 40);
		card.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 210));
		card.setBorder(new LineBorder(MedievalTheme.GOLD, 1));
		card.add(label(name, Font.BOLD, 13, 5, 4, 58, 32));
		card.add(label(String.valueOf(value), Font.BOLD, 20, 58, 4, 68, 32));
		panel.add(card);
	}

	private void add_attribute_card(JPanel panel, String name, String value,
			int x, int y, int width, Color color) {
		JPanel card = new JPanel(null);
		card.setBounds(x, y, width, 42);
		card.setBackground(new Color(color.getRed(), color.getGreen(),
				color.getBlue(), 210));
		card.setBorder(new LineBorder(MedievalTheme.GOLD, 1));
		int name_width = width / 2;
		card.add(label(name, Font.BOLD, 13, 4, 5, name_width, 32));
		card.add(label(value, Font.BOLD, 18, name_width, 5,
				width - name_width - 4, 32));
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

	private int safe_int(long value) {
		return value > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) value;
	}

	private String get_profession_name(String profession_id) {
		Profession professions[] = member_service.load_professions();
		for (int i = 0; i < professions.length; i++) {
			if (professions[i].get_profession_id().equals(profession_id)) {
				return professions[i].get_profession_name();
			}
		}
		return profession_id;
	}

	private class CharacterSkillRenderer extends DefaultListCellRenderer {
		private static final long serialVersionUID = 1L;

		@Override
		public Component getListCellRendererComponent(JList<?> list, Object value,
				int index, boolean selected, boolean focus) {
			JLabel label = (JLabel) super.getListCellRendererComponent(
					list, value, index, selected, focus);
			Skill skill = value instanceof Skill ? (Skill) value : null;
			SkillUiSupport.configure_skill_label(label, skill, index, true, 38);
			return label;
		}
	}
}
