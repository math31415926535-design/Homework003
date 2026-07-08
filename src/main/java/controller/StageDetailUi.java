package controller;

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
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import model.account.Member;
import model.character.Character;
import model.equipment.Equipment;
import model.equipment.EquipmentStat;
import model.equipment.MonsterEquipmentDrop;
import model.item.Item;
import model.monster.Monster;
import model.monster.MonsterDrop;
import model.region.AdventureStage;
import model.region.Region;
import model.region.RegionMonster;
import model.skill.Skill;
import model.trait.Trait;
import service.impl.BattleServiceImpl;
import service.impl.EquipmentServiceImpl;
import service.impl.ItemServiceImpl;
import service.impl.RegionServiceImpl;
import service.impl.StageProgressServiceImpl;
import service.impl.TraitServiceImpl;

/**
 * 地圖與戰鬥之間的出征確認頁。
 */
public class StageDetailUi extends JFrame implements GameHomeParent {
	private static final long serialVersionUID = 1L;

	private Member member;
	private Character character;
	private Region region;
	private AdventureStage stage;
	private RegionMonster stage_monsters[];
	private Skill equipped_skills[];
	private BattleServiceImpl battle_service = new BattleServiceImpl();
	private RegionServiceImpl region_service = new RegionServiceImpl();
	private ItemServiceImpl item_service = new ItemServiceImpl();
	private EquipmentServiceImpl equipment_service = new EquipmentServiceImpl();
	private TraitServiceImpl trait_service = new TraitServiceImpl();
	private StageProgressServiceImpl stage_progress_service =
			new StageProgressServiceImpl();
	private DefaultListModel<String> skill_model = new DefaultListModel<String>();
	private JList<String> skill_list = new JList<String>(skill_model);
	private DefaultListModel<DropEntry> drop_model = new DefaultListModel<DropEntry>();
	private JList<DropEntry> drop_list = new JList<DropEntry>(drop_model);
	private JTextPane drop_detail;

	public StageDetailUi(Member member, Character character, Region region, AdventureStage stage) {
		this.member = member;
		this.character = character;
		this.region = region;
		this.stage = stage;
		stage_monsters = region_service.load_stage_monsters(stage.get_stage_id());
		equipped_skills = battle_service.load_character_skills(character.get_character_id());
		create_ui();
		refresh_skills();
	}

	private void create_ui() {
		setTitle("維爾薩王國・出征準備");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(55, 15, 1180, 840);
		setResizable(false);
		MedievalTheme.MedievalBackgroundPanel root =
				new MedievalTheme.MedievalBackgroundPanel(195);
		setContentPane(root);

		JLabel title = new JLabel(stage.get_stage_name());
		title.setFont(MedievalTheme.font(Font.BOLD, 31));
		title.setHorizontalAlignment(SwingConstants.CENTER);
		title.setBounds(290, 18, 600, 45);
		root.add(title);
		JLabel path = new JLabel(region.get_region_name() + "　｜　"
				+ rank_name(stage.get_rank_id()) + "　｜　建議 Lv"
				+ stage.get_recommended_level());
		path.setHorizontalAlignment(SwingConstants.CENTER);
		path.setBounds(290, 62, 600, 28);
		root.add(path);

		JPanel summary = panel(45, 105, 1090, 105);
		root.add(summary);
		JLabel character_name = new JLabel(character.get_character_name()
				+ "　Lv" + character.get_level());
		character_name.setIcon(GameIconRegistry.profession(character.get_profession_id(), 58));
		character_name.setIconTextGap(12);
		character_name.setFont(MedievalTheme.font(Font.BOLD, 19));
		character_name.setBounds(30, 17, 320, 70);
		summary.add(character_name);
		JLabel status = new JLabel("HP " + character.get_current_hp() + "/"
				+ character.get_hp().get_actual_value() + "　　MP "
				+ character.get_current_mp() + "/" + character.get_mp().get_actual_value()
				+ "　　ATK " + character.get_atk().get_actual_value()
				+ "　DEF " + character.get_def().get_actual_value());
		status.setBounds(370, 22, 680, 28);
		summary.add(status);
		JLabel warning = new JLabel(character.get_current_hp()
				< character.get_hp().get_actual_value() / 3
				? "目前生命值偏低，建議先使用背包中的恢復道具。"
				: "出征狀態正常。確認敵情與攜帶技能後即可開始戰鬥。");
		warning.setBounds(370, 55, 680, 28);
		summary.add(warning);

		JPanel mission = panel(35, 230, 295, 430);
		root.add(mission);
		mission.add(section_title("關卡情報", 20, 15, 255));
		JTextArea mission_text = text_area();
		mission_text.setText(stage.get_description() + "\n\n"
				+ "關卡級別：" + rank_name(stage.get_rank_id()) + "\n"
				+ "建議等級：Lv" + stage.get_recommended_level() + "\n\n"
				+ "敵人會依關卡設定的等級範圍出現。"
				+ "菁英與首領關卡有機會取得稀有技能卷軸。");
		JScrollPane mission_scroll = new JScrollPane(mission_text);
		mission_scroll.setBounds(20, 60, 255, 340);
		mission.add(mission_scroll);

		JPanel enemy = panel(350, 230, 470, 450);
		root.add(enemy);
		enemy.add(section_title("敵人與掉落物", 20, 10, 430));
		JLabel enemy_portrait = create_enemy_portrait();
		enemy_portrait.setBounds(20, 48, 120, 125);
		enemy.add(enemy_portrait);
		JTextArea enemy_text = text_area();
		enemy_text.setText(build_enemy_detail());
		enemy_text.setCaretPosition(0);
		enemy_text.setBorder(new javax.swing.border.LineBorder(
				MedievalTheme.GOLD, 1));
		enemy_text.setBounds(150, 48, 300, 125);
		enemy.add(enemy_text);
		enemy.add(section_title("可能掉落", 20, 178, 150));
		drop_list.setLayoutOrientation(JList.HORIZONTAL_WRAP);
		drop_list.setVisibleRowCount(1);
		drop_list.setFixedCellWidth(62);
		drop_list.setFixedCellHeight(62);
		drop_list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		drop_list.setCellRenderer(new DropRenderer());
		drop_list.addListSelectionListener(new ListSelectionListener() {
			@Override public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()) show_drop_detail();
			}
		});
		JScrollPane drop_scroll = new JScrollPane(drop_list);
		drop_scroll.setHorizontalScrollBarPolicy(
				JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		drop_scroll.setVerticalScrollBarPolicy(
				JScrollPane.VERTICAL_SCROLLBAR_NEVER);
		drop_scroll.setBounds(20, 212, 430, 84);
		enemy.add(drop_scroll);
		drop_detail = new JTextPane();
		drop_detail.setEditable(false);
		drop_detail.setFont(MedievalTheme.font(Font.PLAIN, 13));
		drop_detail.setBorder(new EmptyBorder(6, 8, 6, 8));
		JScrollPane drop_detail_scroll = new JScrollPane(drop_detail);
		drop_detail_scroll.setBounds(20, 300, 430, 128);
		enemy.add(drop_detail_scroll);
		load_drop_entries();

		JPanel skills = panel(840, 230, 305, 430);
		root.add(skills);
		skills.add(section_title("已攜帶技能", 20, 15, 265));
		skill_list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		skill_list.setFixedCellHeight(66);
		skill_list.setCellRenderer(new SkillRenderer());
		JScrollPane skill_scroll = new JScrollPane(skill_list);
		skill_scroll.setBounds(20, 60, 265, 270);
		skills.add(skill_scroll);
		JButton equip = new JButton("調整攜帶技能");
		equip.setBounds(42, 350, 220, 48);
		equip.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				setEnabled(false);
				new SkillEquipUi(StageDetailUi.this, character, equipped_skills).setVisible(true);
			}
		});
		skills.add(equip);

		JButton back = new JButton("返回冒險地圖");
		back.setBounds(215, 700, 260, 52);
		back.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				new MapAdventureLobbyUi(
						member, character, region.get_region_id()).setVisible(true);
				dispose();
			}
		});
		root.add(back);

		JButton battle = new JButton("確認出征・開始戰鬥");
		battle.setBounds(705, 700, 300, 52);
		battle.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				if (!stage_progress_service.is_stage_unlocked(
						character.get_character_id(), stage.get_stage_id())) {
					MedievalDialog.show_message(StageDetailUi.this,
							"尚未解鎖此關卡，請先通關前一關。");
					return;
				}
				new BattleTestUi(member, character, region, stage).setVisible(true);
				dispose();
			}
		});
		root.add(battle);
		MedievalTheme.finish(this);
	}

	private String build_enemy_detail() {
		if (stage_monsters.length == 0) return "這個關卡尚未配置敵人。";
		StringBuilder out = new StringBuilder();
		for (int i = 0; i < stage_monsters.length; i++) {
			RegionMonster setting = stage_monsters[i];
			Monster monster = battle_service.load_monster(setting.get_monster_id());
			if (monster == null) continue;
			out.append("【").append(monster.get_monster_name()).append("】\n")
					.append("種族：").append(trait_service.load_race_name(
							monster.get_race_id())).append("\n")
					.append("種族特性：").append(trait_service.format_traits(
							trait_service.load_race_traits(monster.get_race_id()))).append("\n")
					.append("個體特性：").append(trait_service.format_traits(
							trait_service.load_monster_traits(
									monster.get_monster_id()))).append("\n")
					.append("出現等級：").append(level_range(
							setting.get_min_level(), setting.get_max_level())).append("\n")
					.append("基礎 HP：").append(monster.get_base_hp())
					.append("　ATK：").append(monster.get_base_atk()).append("\n")
					.append("DEF：").append(monster.get_base_def())
					.append("　MDEF：").append(monster.get_base_mdef())
					.append("　SPEED：").append(monster.get_base_speed()).append("\n");
			out.append("\n");
		}
		return out.toString();
	}

	private JLabel create_enemy_portrait() {
		JLabel portrait = new JLabel();
		portrait.setHorizontalAlignment(SwingConstants.CENTER);
		portrait.setBorder(new javax.swing.border.LineBorder(
				MedievalTheme.GOLD, 2));
		for (int i = 0; i < stage_monsters.length; i++) {
			Monster monster = battle_service.load_monster(
					stage_monsters[i].get_monster_id());
			if (monster != null) {
				portrait.setIcon(GameIconRegistry.monster(
						monster.get_monster_id(), 116));
				portrait.setToolTipText(monster.get_monster_name());
				return portrait;
			}
		}
		portrait.setText("無敵人");
		return portrait;
	}

	private void load_drop_entries() {
		drop_model.clear();
		for (int i = 0; i < stage_monsters.length; i++) {
			String monster_id = stage_monsters[i].get_monster_id();
			MonsterDrop item_drops[] = item_service.load_monster_drops(monster_id);
			for (int j = 0; j < item_drops.length; j++) {
				Item item = item_service.load_item(item_drops[j].get_item_id());
				if (item != null) drop_model.addElement(
						new DropEntry(item, item_drops[j]));
			}
			MonsterEquipmentDrop equipment_drops[] =
					equipment_service.load_monster_drops(monster_id);
			for (int j = 0; j < equipment_drops.length; j++) {
				Equipment equipment = equipment_service.load_equipment(
						equipment_drops[j].get_equipment_id());
				if (equipment != null) drop_model.addElement(
						new DropEntry(equipment, equipment_drops[j]));
			}
		}
		if (drop_model.size() > 0) drop_list.setSelectedIndex(0);
		else drop_detail.setText("這個敵人沒有額外掉落物。");
	}

	private void show_drop_detail() {
		DropEntry entry = drop_list.getSelectedValue();
		if (entry == null) return;
		if (entry.item != null) {
			MonsterDrop drop = entry.item_drop;
			String quantity = String.valueOf(drop.get_min_quantity());
			if (drop.get_max_quantity() != drop.get_min_quantity()) {
				quantity += "～" + drop.get_max_quantity();
			}
			String out = "【" + entry.item.get_item_name() + "】　"
					+ format_rate(drop.get_drop_rate()) + "%\n"
					+ "種類：" + item_type_name(entry.item.get_item_type())
					+ "　數量：" + quantity + "\n"
					+ entry.item.get_description() + "\n"
					+ ItemUiSupport.create_effect_text(entry.item, item_service);
			EffectTextStyle.set_item_text(drop_detail, out);
			drop_detail.setCaretPosition(0);
			return;
		}
		Equipment equipment = entry.equipment;
		String out = "【" + equipment.get_equipment_name() + "】　"
				+ format_rate(entry.equipment_drop.get_drop_rate()) + "%\n"
				+ "部位：" + equipment_type_name(equipment.get_equipment_type())
				+ "　需求：Lv" + equipment.get_required_level() + "\n"
				+ "可用職業：" + equipment_profession_text(equipment) + "\n"
				+ equipment_stat_text(equipment.get_equipment_id())
				+ equipment_trait_text(equipment.get_equipment_id())
				+ equipment.get_description();
		drop_detail.setText(out);
		drop_detail.setCaretPosition(0);
	}

	private String equipment_profession_text(Equipment equipment) {
		if ("UNIVERSAL".equals(equipment.get_usage_type())) return "全職業";
		String profession_ids[] = equipment_service.load_profession_ids(
				equipment.get_equipment_id());
		String out = "";
		for (int i = 0; i < profession_ids.length; i++) {
			if (i > 0) out += "、";
			out += profession_name(profession_ids[i]);
		}
		return out.equals("") ? "尚未設定" : out;
	}

	private String profession_name(String profession_id) {
		if ("E001".equals(profession_id)) return "戰士";
		if ("E002".equals(profession_id)) return "法師";
		if ("E003".equals(profession_id)) return "刺客";
		if ("E004".equals(profession_id)) return "聖騎士";
		if ("E005".equals(profession_id)) return "遊俠";
		if ("E006".equals(profession_id)) return "牧師";
		return profession_id;
	}

	private String item_type_name(String type) {
		if ("CONSUMABLE".equals(type)) return "消耗品";
		if ("SKILL_SCROLL".equals(type)) return "技能卷軸";
		if ("MATERIAL".equals(type)) return "素材";
		return "任務道具";
	}

	private String equipment_type_name(String type) {
		if ("WEAPON".equals(type)) return "武器";
		if ("OFF_HAND".equals(type)) return "副手";
		if ("ARMOR".equals(type)) return "護甲";
		if ("SHOES".equals(type)) return "鞋子";
		return "飾品";
	}

	private String equipment_stat_text(String equipment_id) {
		EquipmentStat stats[] = equipment_service.load_stats(equipment_id);
		String out = "";
		for (int i = 0; i < stats.length; i++) {
			String name = stats[i].get_stat_type();
			if ("PHYSICAL_PENETRATION".equals(name)) name = "物理穿透";
			else if ("CRITICAL_RATE".equals(name)) name = "爆擊機率";
			else if ("PHYSICAL_LIFESTEAL".equals(name)) name = "物理吸血";
			boolean percent = "PERCENT".equals(stats[i].get_modifier_type())
					|| "MULTIPLIER".equals(stats[i].get_modifier_type())
					|| "CRITICAL_RATE".equals(stats[i].get_stat_type())
					|| "PHYSICAL_LIFESTEAL".equals(stats[i].get_stat_type());
			out += name + " +" + format_rate(stats[i].get_modifier_value())
					+ (percent ? "%" : "") + "　";
		}
		return out.equals("") ? "" : out + "\n";
	}

	private String equipment_trait_text(String equipment_id) {
		Trait traits[] = equipment_service.load_traits(equipment_id);
		String out = "";
		for (int i = 0; i < traits.length; i++) {
			out += traits[i].get_trait_name() + "：" + traits[i].get_description() + "\n";
		}
		return out;
	}

	private String format_rate(double rate) {
		return rate == Math.floor(rate) ? String.valueOf((int) rate) : String.valueOf(rate);
	}

	private String level_range(int min_level, int max_level) {
		if (min_level == max_level) {
			return "Lv" + min_level;
		}
		return "Lv" + min_level + "～" + max_level;
	}

	private void refresh_skills() {
		equipped_skills = battle_service.load_character_skills(character.get_character_id());
		skill_model.clear();
		for (int i = 0; i < equipped_skills.length; i++) {
			skill_model.addElement(equipped_skills[i].get_skill_name() + "　MP "
					+ equipped_skills[i].get_mp_cost());
		}
		if (equipped_skills.length == 0) skill_model.addElement("尚未攜帶任何技能");
	}

	private JPanel panel(int x, int y, int width, int height) {
		JPanel panel = new JPanel(null);
		panel.setBounds(x, y, width, height);
		return panel;
	}

	private JLabel section_title(String text, int x, int y, int width) {
		JLabel label = new JLabel(text);
		label.setFont(MedievalTheme.font(Font.BOLD, 21));
		label.setHorizontalAlignment(SwingConstants.CENTER);
		label.setBounds(x, y, width, 34);
		return label;
	}

	private JTextArea text_area() {
		JTextArea area = new JTextArea();
		area.setEditable(false);
		area.setLineWrap(true);
		area.setWrapStyleWord(true);
		area.setBorder(new EmptyBorder(12, 14, 12, 14));
		return area;
	}

	private String rank_name(String rank_id) {
		if ("K002".equals(rank_id)) return "菁英討伐";
		if ("K003".equals(rank_id)) return "首領決戰";
		return "一般探索";
	}

	@Override public void apply_character_parameter(Character changed) {
		character = changed;
	}
	@Override public void apply_equipped_skills(Skill skills[]) {
		equipped_skills = skills;
		refresh_skills();
		MedievalTheme.restore_window(this);
	}
	@Override public void close_child_window() {
		MedievalTheme.restore_window(this);
		refresh_skills();
	}
	@Override public void apply_bag_character(Character changed) {
		character = changed;
		MedievalTheme.restore_window(this);
	}
	@Override public boolean is_admin() {
		return member != null && member.is_admin();
	}

	private class DropEntry {
		private Item item;
		private MonsterDrop item_drop;
		private Equipment equipment;
		private MonsterEquipmentDrop equipment_drop;

		DropEntry(Item item, MonsterDrop item_drop) {
			this.item = item;
			this.item_drop = item_drop;
		}

		DropEntry(Equipment equipment, MonsterEquipmentDrop equipment_drop) {
			this.equipment = equipment;
			this.equipment_drop = equipment_drop;
		}

		@Override public String toString() {
			return "";
		}
	}

	private class DropRenderer extends DefaultListCellRenderer {
		private static final long serialVersionUID = 1L;
		@Override
		public Component getListCellRendererComponent(JList<?> list, Object value,
				int index, boolean selected, boolean focus) {
			JLabel label = (JLabel) super.getListCellRendererComponent(
					list, "", index, selected, focus);
			label.setHorizontalAlignment(SwingConstants.CENTER);
			DropEntry entry = value instanceof DropEntry ? (DropEntry) value : null;
			if (entry != null && entry.item != null) {
				label.setIcon(GameIconRegistry.item(entry.item.get_item_id(), 52));
				label.setToolTipText(entry.item.get_item_name());
			} else if (entry != null && entry.equipment != null) {
				label.setIcon(GameIconRegistry.equipment(
						entry.equipment.get_equipment_id(), 52));
				label.setToolTipText(entry.equipment.get_equipment_name());
			}
			return label;
		}
	}

	private class SkillRenderer extends DefaultListCellRenderer {
		private static final long serialVersionUID = 1L;
		@Override
		public Component getListCellRendererComponent(JList<?> list, Object value,
				int index, boolean selected, boolean focus) {
			JLabel label = (JLabel) super.getListCellRendererComponent(
					list, value, index, selected, focus);
			if (index >= 0 && index < equipped_skills.length) {
				SkillUiSupport.configure_skill_label(label, equipped_skills[index],
						index, true, 48);
			}
			return label;
		}
	}
}
