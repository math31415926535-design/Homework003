package controller;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.DefaultListModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.JTextPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;

import model.account.Member;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

import model.battle.BattleCharacter;
import model.battle.BattleMonster;
import model.character.Character;
import model.monster.Monster;
import model.monster.MonsterSkill;
import model.region.Region;
import model.region.RegionMonster;
import model.region.AdventureStage;
import model.skill.ProfessionSkill;
import model.skill.Skill;
import model.skill.SkillEffect;
import model.buff.SkillBuff;
import model.buff.BattleBuff;
import service.impl.BattleServiceImpl;
import service.impl.BuffServiceImpl;
import service.impl.LevelServiceImpl;
import service.impl.ItemServiceImpl;
import service.impl.EquipmentServiceImpl;
import service.impl.RegionServiceImpl;
import service.impl.StageProgressServiceImpl;
import service.impl.TraitServiceImpl;
import service.impl.SkillEffectServiceImpl;

public class BattleTestUi extends JFrame {
	private static final long serialVersionUID = 1L;

	private static final double FINISH_POSITION = 10000.0;
	private static final double POSITION_ERROR = 0.0001;
	private static final double ACTION_BAR_UNIT_PER_FRAME = 300.0;
	private static final int ACTION_ANIMATION_DELAY = 20;

	private JPanel content_pane;
	private JLabel character_name_label;
	private JLabel character_value_label;
	private JLabel monster_name_label;
	private JLabel monster_value_label;
	private DamagePortrait character_portrait;
	private DamagePortrait monster_portrait;
	private JLabel battle_status_label;
	private JProgressBar character_hp_bar;
	private JProgressBar character_mp_bar;
	private JProgressBar character_position_bar;
	private JProgressBar monster_hp_bar;
	private JProgressBar monster_mp_bar;
	private JProgressBar monster_position_bar;
	private JPanel character_status_panel;
	private JPanel monster_status_panel;
	private String character_status_signature = "";
	private String monster_status_signature = "";
	private JTextPane battle_log;
	private JTextPane skill_detail;
	private DefaultListModel<String> skill_list_model = new DefaultListModel<String>();
	private JList<String> skill_list = new JList<String>(skill_list_model);
	private JButton use_skill_button;
	private JButton use_item_button;

	private BattleCharacter battle_character;
	private BattleMonster battle_monster;
	private Skill character_skills[] = new Skill[0];
	private Skill monster_skills[] = new Skill[0];
	private MonsterSkill monster_skill_settings[] = new MonsterSkill[0];
	private BattleServiceImpl battle_service = new BattleServiceImpl();
	private LevelServiceImpl level_service = new LevelServiceImpl();
	private ItemServiceImpl item_service = new ItemServiceImpl();
	private EquipmentServiceImpl equipment_service = new EquipmentServiceImpl();
	private Member member;
	private RegionServiceImpl region_service = new RegionServiceImpl();
	private StageProgressServiceImpl stage_progress_service =
			new StageProgressServiceImpl();
	private TraitServiceImpl trait_service = new TraitServiceImpl();
	private BuffServiceImpl buff_service = new BuffServiceImpl();
	private SkillEffectServiceImpl skill_effect_service =
			new SkillEffectServiceImpl();
	private boolean waiting_character_action;
	private boolean battle_finished;
	private String current_region_id;
	private String current_region_name = "尚未選擇";
	private Region current_region;
	private String current_rank_id;
	private AdventureStage current_stage;

	private Timer hp_animation_timer;
	private Timer item_status_animation_timer;
	private Timer action_animation_timer;
	private Timer delay_timer;
	private JProgressBar changing_hp_bar;
	private int changing_hp_value;
	private int changing_hp_target;
	private int changing_hp_step;
	private boolean changing_monster_hp;
	private boolean action_by_character;
	private String pending_result_message;
	private double character_position_target;
	private double monster_position_target;
	private double character_position_step;
	private double monster_position_step;
	private int action_animation_count;
	private int action_animation_frame_count;
	private int turn_count;
	private double battle_time;
	private CharacterInfoUi character_info_window;
	private MonsterInfoUi monster_info_window;
	private int item_start_hp;
	private int item_start_mp;
	private int item_target_hp;
	private int item_target_mp;
	private int item_current_hp;
	private int item_current_mp;
	private int item_hp_step;
	private int item_mp_step;

	public BattleTestUi(Character character, Region region, String rank_id) {
		this(null, character, region, rank_id);
	}

	public BattleTestUi(Member member, Character character, Region region, String rank_id) {
		this.member = member;
		current_region = region;
		current_rank_id = rank_id;
		create_ui();
		Skill loaded_character_skills[] = battle_service
				.load_character_skills(character.get_character_id());
		battle_character = new BattleCharacter(character);
		character_skills = loaded_character_skills;
		current_region_id = region.get_region_id();
		current_region_name = region.get_region_name();
		battle_finished = true;
		refresh_character_skill_list();
		update_display();
		update_battle_status();
		start_region_battle(rank_id);
	}

	public BattleTestUi(Member member, Character character, Region region,
			AdventureStage stage) {
		this.member = member;
		current_region = region;
		current_stage = stage;
		create_ui();
		Skill loaded_character_skills[] = battle_service
				.load_character_skills(character.get_character_id());
		battle_character = new BattleCharacter(character);
		character_skills = loaded_character_skills;
		current_region_id = region.get_region_id();
		current_region_name = region.get_region_name() + "・" + stage.get_stage_name();
		battle_finished = true;
		refresh_character_skill_list();
		update_display();
		update_battle_status();
		start_stage_battle(stage);
	}

	private void create_ui() {
		setTitle("維薩爾戰記・遭遇戰");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(80, 15, 1080, 880);
		setResizable(false);

		content_pane = new JPanel();
		content_pane.setBackground(new Color(226, 235, 218));
		content_pane.setBorder(new EmptyBorder(10, 10, 10, 10));
		setContentPane(content_pane);
		content_pane.setLayout(null);

		JLabel title_label = new JLabel("維薩爾戰記・遭遇戰");
		title_label.setFont(new Font("Microsoft JhengHei", Font.BOLD, 26));
		title_label.setHorizontalAlignment(SwingConstants.CENTER);
		title_label.setBounds(330, 8, 400, 36);
		content_pane.add(title_label);

		battle_status_label = new JLabel();
		battle_status_label.setFont(new Font("Microsoft JhengHei", Font.BOLD, 14));
		battle_status_label.setHorizontalAlignment(SwingConstants.CENTER);
		battle_status_label.setBounds(80, 45, 900, 25);
		content_pane.add(battle_status_label);

		JPanel character_panel = create_character_panel();
		character_panel.setBounds(20, 75, 500, 215);
		content_pane.add(character_panel);

		JPanel monster_panel = create_monster_panel();
		monster_panel.setBounds(540, 75, 500, 215);
		content_pane.add(monster_panel);

		create_skill_list_panel();
		create_skill_detail_panel();
		create_battle_log_panel();

		JPanel battle_action_panel = create_control_panel("戰鬥操作");
		battle_action_panel.setBounds(20, 640, 1020, 80);
		content_pane.add(battle_action_panel);

		use_skill_button = new JButton("使用選擇的技能");
		use_skill_button.setFont(new Font("Microsoft JhengHei", Font.BOLD, 15));
		use_skill_button.setBounds(175, 25, 200, 40);
		use_skill_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				use_selected_skill();
			}
		});
		battle_action_panel.add(use_skill_button);

		use_item_button = new JButton("使用道具");
		use_item_button.setFont(new Font("Microsoft JhengHei", Font.BOLD, 15));
		use_item_button.setBounds(410, 25, 200, 40);
		use_item_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				open_battle_item();
			}
		});
		battle_action_panel.add(use_item_button);

		JButton escape_button = new JButton("逃離目前戰鬥");
		escape_button.setFont(new Font("Microsoft JhengHei", Font.BOLD, 15));
		escape_button.setBounds(645, 25, 200, 40);
		escape_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				escape_battle();
			}
		});
		battle_action_panel.add(escape_button);

		JPanel information_panel = create_control_panel(is_admin_account()
				? "資訊與測試參數" : "戰鬥資訊");
		information_panel.setBounds(20, 730, 1020, 80);
		content_pane.add(information_panel);

		JButton character_info_button = new JButton("角色資訊");
		character_info_button.setFont(new Font("Microsoft JhengHei", Font.BOLD, 15));
		character_info_button.setBounds(25, 25, 235, 40);
		character_info_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				open_character_info();
			}
		});
		information_panel.add(character_info_button);

		JButton monster_info_button = new JButton("敵方資訊");
		monster_info_button.setFont(new Font("Microsoft JhengHei", Font.BOLD, 15));
		monster_info_button.setBounds(270, 25, 235, 40);
		monster_info_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				open_monster_info();
			}
		});
		information_panel.add(monster_info_button);
		if (!is_admin_account()) {
			character_info_button.setBounds(300, 25, 180, 40);
			monster_info_button.setBounds(540, 25, 180, 40);
		}

		JButton character_parameter_button = new JButton("角色參數");
		character_parameter_button.setFont(new Font("Microsoft JhengHei", Font.BOLD, 15));
		character_parameter_button.setBounds(515, 25, 235, 40);
		character_parameter_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				open_character_parameter();
			}
		});
		if (is_admin_account()) {
			information_panel.add(character_parameter_button);
		}

		JButton monster_parameter_button = new JButton("敵方參數");
		monster_parameter_button.setFont(new Font("Microsoft JhengHei", Font.BOLD, 15));
		monster_parameter_button.setBounds(760, 25, 235, 40);
		monster_parameter_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				open_monster_parameter();
			}
		});
		if (is_admin_account()) {
			information_panel.add(monster_parameter_button);
		}
		MedievalTheme.finish(this);
		character_hp_bar.setForeground(MedievalTheme.BLOOD);
		character_mp_bar.setForeground(MedievalTheme.MANA);
		character_position_bar.setForeground(new Color(101, 142, 78));
		monster_hp_bar.setForeground(MedievalTheme.BLOOD);
		monster_mp_bar.setForeground(MedievalTheme.MANA);
		monster_position_bar.setForeground(new Color(190, 122, 54));
	}

	private JPanel create_control_panel(String title) {
		JPanel panel = new JPanel();
		panel.setBackground(new Color(235, 242, 230));
		TitledBorder border = new TitledBorder(new LineBorder(new Color(91, 112, 84)), title);
		border.setTitleFont(new Font("Microsoft JhengHei", Font.BOLD, 15));
		panel.setBorder(border);
		panel.setLayout(null);
		return panel;
	}

	private boolean is_admin_account() {
		return member != null && member.is_admin();
	}

	private JPanel create_character_panel() {
		JPanel panel = new JPanel();
		panel.setBackground(new Color(238, 244, 232));
		panel.setBorder(new LineBorder(new Color(67, 104, 69), 2));
		panel.setLayout(null);

		character_name_label = create_name_label();
		panel.add(character_name_label);
		character_value_label = create_value_label();
		panel.add(character_value_label);
		character_portrait = new DamagePortrait();
		character_portrait.setBounds(15, 15, 130, 130);
		panel.add(character_portrait);

		character_hp_bar = create_bar();
		character_hp_bar.setBounds(160, 72, 320, 30);
		panel.add(character_hp_bar);
		character_mp_bar = create_bar();
		character_mp_bar.setBounds(160, 112, 320, 30);
		panel.add(character_mp_bar);
		character_status_panel = create_status_panel();
		character_status_panel.setBounds(160, 148, 320, 30);
		panel.add(character_status_panel);
		character_position_bar = create_bar();
		character_position_bar.setMaximum((int) FINISH_POSITION);
		character_position_bar.setForeground(new Color(76, 143, 85));
		character_position_bar.setBounds(35, 184, 430, 20);
		panel.add(character_position_bar);
		return panel;
	}

	private JPanel create_monster_panel() {
		JPanel panel = new JPanel();
		panel.setBackground(new Color(245, 235, 225));
		panel.setBorder(new LineBorder(new Color(120, 72, 52), 2));
		panel.setLayout(null);

		monster_name_label = create_name_label();
		panel.add(monster_name_label);
		monster_value_label = create_value_label();
		panel.add(monster_value_label);
		monster_portrait = new DamagePortrait();
		monster_portrait.setBounds(15, 15, 130, 130);
		panel.add(monster_portrait);

		monster_hp_bar = create_bar();
		monster_hp_bar.setBounds(160, 72, 320, 30);
		panel.add(monster_hp_bar);
		monster_mp_bar = create_bar();
		monster_mp_bar.setBounds(160, 112, 320, 30);
		panel.add(monster_mp_bar);
		monster_status_panel = create_status_panel();
		monster_status_panel.setBounds(160, 148, 320, 30);
		panel.add(monster_status_panel);
		monster_position_bar = create_bar();
		monster_position_bar.setMaximum((int) FINISH_POSITION);
		monster_position_bar.setForeground(new Color(178, 103, 66));
		monster_position_bar.setBounds(35, 184, 430, 20);
		panel.add(monster_position_bar);
		return panel;
	}

	private JPanel create_status_panel() {
		JPanel panel = new JPanel();
		panel.setBackground(MedievalTheme.NIGHT);
		panel.setBorder(new LineBorder(MedievalTheme.GOLD, 1));
		panel.setLayout(new FlowLayout(FlowLayout.LEFT, 4, 0));
		return panel;
	}

	private JLabel create_name_label() {
		JLabel label = new JLabel();
		label.setFont(new Font("Microsoft JhengHei", Font.BOLD, 20));
		label.setHorizontalAlignment(SwingConstants.CENTER);
		label.setBounds(150, 8, 335, 30);
		return label;
	}

	private JLabel create_value_label() {
		JLabel label = new JLabel();
		label.setHorizontalAlignment(SwingConstants.CENTER);
		label.setBounds(150, 40, 335, 24);
		return label;
	}

	private JProgressBar create_bar() {
		JProgressBar bar = new JProgressBar();
		bar.setStringPainted(true);
		return bar;
	}

	private void create_skill_list_panel() {
		JPanel panel = new JPanel();
		panel.setBackground(new Color(238, 244, 232));
		panel.setBorder(new LineBorder(new Color(67, 104, 69)));
		panel.setLayout(null);
		panel.setBounds(20, 295, 235, 335);
		content_pane.add(panel);

		JLabel label = new JLabel("已攜帶技能");
		label.setFont(new Font("Microsoft JhengHei", Font.BOLD, 18));
		label.setHorizontalAlignment(SwingConstants.CENTER);
		label.setBounds(15, 10, 205, 30);
		panel.add(label);

		skill_list.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 16));
		skill_list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		skill_list.setFixedCellHeight(52);
		skill_list.setCellRenderer(new BattleSkillIconRenderer());
		skill_list.addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()) {
					show_selected_skill_detail();
				}
			}
		});

		JScrollPane scroll_pane = new JScrollPane(skill_list);
		scroll_pane.setBounds(15, 50, 205, 265);
		scroll_pane.setHorizontalScrollBarPolicy(
				ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		panel.add(scroll_pane);
	}

	private void create_skill_detail_panel() {
		JPanel panel = new JPanel();
		panel.setBackground(new Color(245, 241, 220));
		panel.setBorder(new LineBorder(new Color(124, 107, 52)));
		panel.setLayout(null);
		panel.setBounds(270, 295, 340, 335);
		content_pane.add(panel);

		JLabel label = new JLabel("技能詳細資訊");
		label.setFont(new Font("Microsoft JhengHei", Font.BOLD, 18));
		label.setHorizontalAlignment(SwingConstants.CENTER);
		label.setBounds(20, 10, 300, 30);
		panel.add(label);

		skill_detail = new JTextPane();
		skill_detail.setEditable(false);
		skill_detail.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 15));
		skill_detail.setBackground(new Color(250, 248, 235));

		JScrollPane scroll_pane = new JScrollPane(skill_detail);
		scroll_pane.setBounds(15, 50, 310, 265);
		scroll_pane.setHorizontalScrollBarPolicy(
				ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		panel.add(scroll_pane);
	}

	private void create_battle_log_panel() {
		JPanel panel = new JPanel();
		panel.setBackground(new Color(232, 237, 240));
		panel.setBorder(new LineBorder(new Color(73, 89, 99)));
		panel.setLayout(null);
		panel.setBounds(625, 295, 415, 335);
		content_pane.add(panel);

		JLabel label = new JLabel("戰鬥紀錄");
		label.setFont(new Font("Microsoft JhengHei", Font.BOLD, 18));
		label.setHorizontalAlignment(SwingConstants.CENTER);
		label.setBounds(20, 10, 375, 30);
		panel.add(label);

		battle_log = new JTextPane();
		battle_log.setEditable(false);
		battle_log.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 15));
		battle_log.setBackground(new Color(250, 252, 253));

		JScrollPane scroll_pane = new JScrollPane(battle_log);
		scroll_pane.setBounds(15, 50, 385, 265);
		scroll_pane.setHorizontalScrollBarPolicy(
				ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		panel.add(scroll_pane);
	}

	public void start_region_battle(String rank_id) {
		if (battle_character == null || !battle_character.is_alive()) {
			MedievalDialog.show_message(this, "角色目前無法戰鬥，請先重設練功測試。");
			return;
		}
		if (!battle_finished) {
			MedievalDialog.show_message(this, "目前的戰鬥尚未結束。");
			return;
		}
		if (current_region_id == null) {
			MedievalDialog.show_message(this, "請先選擇練功區域。");
			return;
		}

		RegionMonster region_monster = region_service.choose_random_monster(current_region_id, rank_id);
		if (region_monster == null) {
			MedievalDialog.show_message(this, "這個區域目前沒有此階級的怪物。");
			return;
		}

		start_monster_battle(region_monster, rank_id);
	}

	private void start_stage_battle(AdventureStage stage) {
		RegionMonster stage_monster = region_service.choose_random_stage_monster(
				stage.get_stage_id());
		if (stage_monster == null) {
			MedievalDialog.show_message(this, "這個關卡目前沒有配置敵人。");
			return;
		}
		start_monster_battle(stage_monster, stage.get_rank_id());
	}

	private void start_monster_battle(RegionMonster region_monster, String rank_id) {
		Monster monster = battle_service.load_monster(region_monster.get_monster_id());
		int monster_level = region_service.choose_random_level(region_monster);
		String rank_name = get_rank_name(rank_id);
		MonsterSkill loaded_monster_skills[] = battle_service
				.load_monster_skill_settings(region_monster.get_monster_id());
		if (monster == null || loaded_monster_skills.length == 0) {
			MedievalDialog.show_message(this, "無法載入這隻怪物的戰鬥資料。");
			return;
		}

		stop_animation();
		battle_finished = false;
		waiting_character_action = false;
		set_skill_selection_enabled(false);
		turn_count = 0;
		battle_time = 0;
		battle_log.setText("");
		battle_character.reset_battle_effects();
		int start_action_percent = battle_character.get_character()
				.get_battle_start_action_percent();
		if (start_action_percent > 0) {
			battle_character.set_position(
					FINISH_POSITION * start_action_percent / 100.0);
		}
		battle_monster = new BattleMonster(monster, monster_level);
		trait_service.apply_monster_traits(battle_monster);
		monster_skill_settings = loaded_monster_skills;
		monster_skills = battle_service.load_monster_skills(monster_skill_settings);

		append_log("【區域】在 " + current_region_name + " 展開戰鬥。");
		append_log("【遭遇】遇到 Lv" + monster_level + " 的" + rank_name + "「"
				+ monster.get_monster_name() + "」。");
		append_log("【種族特性】" + trait_service.format_traits(
				trait_service.load_race_traits(monster.get_race_id())));
		append_log("【個體特性】" + trait_service.format_traits(
				trait_service.load_monster_traits(monster.get_monster_id())));
		if (start_action_percent > 0) {
			append_log("【商會裝備】戰鬥開始時獲得 "
					+ start_action_percent + "% 行動值。");
		}
		append_log("");
		update_display();
		update_battle_status();
		run_after(350, new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				advance_to_next_turn();
			}
		});
	}

	private String get_rank_name(String rank_id) {
		if ("K002".equals(rank_id)) {
			return "菁英怪";
		}
		if ("K003".equals(rank_id)) {
			return "首領";
		}
		return "普通怪";
	}

	private void refresh_character_skill_list() {
		skill_list_model.clear();
		for (int i = 0; i < character_skills.length; i++) {
			skill_list_model.addElement((i + 1) + ". " + character_skills[i].get_skill_name());
		}
		if (character_skills.length > 0) {
			skill_list.setSelectedIndex(0);
		}
	}

	private void open_character_info() {
		if (battle_character != null) {
			if (character_info_window != null && character_info_window.isDisplayable()) {
				MedievalTheme.restore_window(character_info_window);
				return;
			}
			character_info_window = new CharacterInfoUi(
					battle_character, turn_count, battle_time);
			character_info_window.setVisible(true);
		}
	}

	private void open_monster_info() {
		if (battle_monster != null) {
			if (monster_info_window != null && monster_info_window.isDisplayable()) {
				MedievalTheme.restore_window(monster_info_window);
				return;
			}
			monster_info_window = new MonsterInfoUi(battle_monster);
			monster_info_window.setVisible(true);
		}
	}

	private void close_battle_info_windows() {
		if (character_info_window != null) {
			character_info_window.dispose();
			character_info_window = null;
		}
		if (monster_info_window != null) {
			monster_info_window.dispose();
			monster_info_window = null;
		}
	}

	private void open_character_parameter() {
		if (!waiting_character_action && !battle_finished) {
			MedievalDialog.show_message(this, "請在玩家行動時調整戰鬥參數。");
			return;
		}
		setEnabled(false);
		new CharacterParameterUi(this, battle_character.get_character()).setVisible(true);
	}

	private void open_monster_parameter() {
		if (!waiting_character_action && !battle_finished) {
			MedievalDialog.show_message(this, "請在玩家行動時調整戰鬥參數。");
			return;
		}
		setEnabled(false);
		new MonsterParameterUi(this, battle_monster).setVisible(true);
	}

	public void apply_character_parameter(Character character) {
		MedievalTheme.restore_window(this);
		update_display();
		update_battle_status();
		append_log("【系統】已套用新的角色測試參數。");
	}

	public void apply_monster_parameter() {
		MedievalTheme.restore_window(this);
		update_display();
		update_battle_status();
		append_log("【系統】已套用新的敵方測試參數。");
	}

	public void cancel_parameter_setting() {
		MedievalTheme.restore_window(this);
	}

	private void open_battle_item() {
		if (!waiting_character_action || battle_finished) {
			MedievalDialog.show_message(this, "現在不是玩家使用道具的時機。");
			return;
		}
		item_start_hp = battle_character.get_character().get_current_hp();
		item_start_mp = battle_character.get_character().get_current_mp();
		setEnabled(false);
		new BattleItemUi(this, battle_character.get_character()).setVisible(true);
	}

	public void apply_battle_item(String result_message) {
		MedievalTheme.restore_window(this);
		waiting_character_action = false;
		set_skill_selection_enabled(false);
		append_log("【道具】" + result_message);
		append_log("【行動】使用道具已消耗本回合行動。");
		append_log("");
		Character character = battle_character.get_character();
		item_target_hp = character.get_current_hp();
		item_target_mp = character.get_current_mp();
		item_current_hp = item_start_hp;
		item_current_mp = item_start_mp;
		character.set_current_hp(item_current_hp);
		character.set_current_mp(item_current_mp);
		battle_character.set_position(0);
		update_display();
		start_item_status_animation();
	}

	private void start_item_status_animation() {
		item_hp_step = Math.max(1,
				(int) Math.ceil(Math.abs(item_target_hp - item_start_hp) / 20.0));
		item_mp_step = Math.max(1,
				(int) Math.ceil(Math.abs(item_target_mp - item_start_mp) / 20.0));
		if (item_target_hp == item_start_hp && item_target_mp == item_start_mp) {
			item_status_animation_timer = null;
			finish_item_action();
			return;
		}
		item_status_animation_timer = new Timer(22, new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				move_item_status_one_step();
			}
		});
		item_status_animation_timer.start();
	}

	private void move_item_status_one_step() {
		item_current_hp = move_toward(item_current_hp, item_target_hp, item_hp_step);
		item_current_mp = move_toward(item_current_mp, item_target_mp, item_mp_step);
		Character character = battle_character.get_character();
		character.set_current_hp(item_current_hp);
		character.set_current_mp(item_current_mp);
		character_hp_bar.setValue(item_current_hp);
		character_hp_bar.setString("HP " + item_current_hp + " / "
				+ character.get_hp().get_actual_value());
		character_mp_bar.setValue(item_current_mp);
		character_mp_bar.setString("MP " + item_current_mp + " / "
				+ character.get_mp().get_actual_value());
		if (item_current_hp == item_target_hp && item_current_mp == item_target_mp) {
			item_status_animation_timer.stop();
			item_status_animation_timer = null;
			append_log("【恢復】生命與魔力恢復完成。");
			append_log("");
			finish_item_action();
		}
	}

	private int move_toward(int current, int target, int step) {
		if (current < target) {
			return Math.min(target, current + step);
		}
		if (current > target) {
			return Math.max(target, current - step);
		}
		return current;
	}

	private void finish_item_action() {
		recover_turn_end_mp();
		battle_character.set_position(0);
		int action_percent = battle_character.finish_own_action();
		if (action_percent > 0) {
			battle_character.set_position(Math.min(FINISH_POSITION,
					FINISH_POSITION * action_percent / 100.0));
			append_log("【行動值】使用道具後恢復 " + action_percent + "% 行動值。");
		}
		update_display();
		run_after(450, new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				advance_to_next_turn();
			}
		});
	}

	public void cancel_battle_item() {
		MedievalTheme.restore_window(this);
	}

	private void return_to_game_home() {
		if (!battle_finished) {
			MedievalDialog.show_message(this, "戰鬥尚未結束，請先擊敗敵人或逃離戰鬥。");
			return;
		}
		stop_animation();
		close_battle_info_windows();
		if (member == null) {
			new MemberLoginUi().setVisible(true);
		} else {
			new MapAdventureLobbyUi(member, battle_character.get_character(),
					current_region_id).setVisible(true);
		}
		dispose();
	}

	public void return_after_result() {
		return_to_game_home();
	}

	public void repeat_after_result() {
		stop_animation();
		close_battle_info_windows();
		if (current_stage != null) {
			start_stage_battle(current_stage);
		} else {
			start_region_battle(current_rank_id);
		}
	}

	private void escape_battle() {
		if (item_status_animation_timer != null
				&& item_status_animation_timer.isRunning()) {
			MedievalDialog.show_message(this, "道具效果正在生效，請稍候。");
			return;
		}
		if (battle_monster == null || battle_finished) {
			MedievalDialog.show_message(this, "目前沒有正在進行的戰鬥。");
			return;
		}
		stop_animation();
		close_battle_info_windows();
		battle_finished = true;
		waiting_character_action = false;
		set_skill_selection_enabled(false);
		return_to_game_home();
	}

	private boolean contains_skill(Skill skills[], int skill_count, String skill_id) {
		for (int i = 0; i < skill_count; i++) {
			if (skills[i].get_skill_id().equals(skill_id)) {
				return true;
			}
		}
		return false;
	}

	private void show_selected_skill_detail() {
		int skill_index = skill_list.getSelectedIndex();
		if (skill_index < 0 || skill_index >= character_skills.length || battle_character == null) {
			return;
		}

		Skill skill = character_skills[skill_index];
		Integer estimated_damage = null;
		if (!"HEAL".equals(skill.get_skill_type())
				&& !"SUPPORT".equals(skill.get_skill_type())
				&& battle_monster != null) {
			SkillEffect effects[] = skill_effect_service.load_by_skill_id(
					skill.get_skill_id());
			int enemy_defense = defense_for_skill(skill, true);
			if ("PHYSICAL".equals(skill.get_skill_type())) {
				enemy_defense = battle_character
					.get_enemy_defense_after_physical_penetration(enemy_defense,
							SkillEffectHelper.get_effect_int(effects,
									"PHYSICAL_PENETRATION", "percent"));
			}
			estimated_damage = Integer.valueOf(battle_service.calculate_damage(skill,
					battle_character.get_actual_attack(),
					battle_character.get_actual_magic(),
					enemy_defense));
			estimated_damage = Integer.valueOf((int) Math.ceil(
					estimated_damage.intValue()
						* SkillEffectHelper.get_total_hit_percent(effects) / 100.0));
			if (battle_character.get_next_attack_damage_percent() > 0) {
				estimated_damage = Integer.valueOf((int) Math.ceil(
						estimated_damage.intValue()
						* (1 + battle_character.get_next_attack_damage_percent()
								/ 100.0)));
			}
			int execute_hp_percent = SkillEffectHelper.get_effect_int(effects,
					"EXECUTE", "hp_percent_limit");
			int execute_hp_value = SkillEffectHelper.get_effect_int(effects,
					"EXECUTE", "hp_value_limit");
			if (can_execute(battle_monster.get_current_hp(),
					battle_monster.get_hp().get_actual_value(),
					execute_hp_percent, execute_hp_value)) {
				estimated_damage = Integer.valueOf(
						battle_monster.get_current_hp());
			}
			if (SkillEffectHelper.get_effect_int(effects,
					"CRITICAL_RATE_BONUS", "percent") >= 100) {
				estimated_damage = Integer.valueOf((int) Math.ceil(
						estimated_damage.intValue() * 1.5));
			}
		}
		EffectTextStyle.set_skill_text(skill_detail,
				SkillUiSupport.create_skill_detail(skill,
				battle_character.get_actual_attack(),
				battle_character.get_actual_magic(), estimated_damage));
	}

	// 找出最快抵達者，再用同一段經過時間推進雙方位置。
	private void advance_to_next_turn() {
		if (battle_finished) {
			return;
		}

		set_skill_selection_enabled(false);
		double character_time = (FINISH_POSITION - battle_character.get_position())
				/ battle_character.get_actual_speed();
		double monster_time = (FINISH_POSITION - battle_monster.get_position())
				/ battle_monster.get_actual_speed();
		double passed_time = character_time;
		if (monster_time < passed_time) {
			passed_time = monster_time;
		}
		battle_time += passed_time;
		update_battle_status();

		character_position_target = battle_character.get_position()
				+ battle_character.get_actual_speed() * passed_time;
		monster_position_target = battle_monster.get_position()
				+ battle_monster.get_actual_speed() * passed_time;
		if (character_position_target > FINISH_POSITION) {
			character_position_target = FINISH_POSITION;
		}
		if (monster_position_target > FINISH_POSITION) {
			monster_position_target = FINISH_POSITION;
		}

		double character_distance = character_position_target - battle_character.get_position();
		double monster_distance = monster_position_target - battle_monster.get_position();
		double longest_distance = character_distance;
		if (monster_distance > longest_distance) {
			longest_distance = monster_distance;
		}
		action_animation_frame_count = (int) Math.ceil(longest_distance / ACTION_BAR_UNIT_PER_FRAME);
		if (action_animation_frame_count < 1) {
			action_animation_frame_count = 1;
		}
		character_position_step = character_distance / action_animation_frame_count;
		monster_position_step = monster_distance / action_animation_frame_count;
		action_animation_count = 0;
		action_animation_timer = new Timer(ACTION_ANIMATION_DELAY, new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				move_action_bar_one_step();
			}
		});
		action_animation_timer.start();
	}

	private void move_action_bar_one_step() {
		action_animation_count++;
		battle_character.set_position(battle_character.get_position() + character_position_step);
		battle_monster.set_position(battle_monster.get_position() + monster_position_step);

		if (action_animation_count >= action_animation_frame_count) {
			battle_character.set_position(character_position_target);
			battle_monster.set_position(monster_position_target);
			action_animation_timer.stop();
		}
		update_action_bar();

		if (action_animation_count >= action_animation_frame_count) {
			handle_ready_unit();
		}
	}

	private void handle_ready_unit() {
		boolean character_ready = battle_character.get_position() >= FINISH_POSITION - POSITION_ERROR;
		boolean monster_ready = battle_monster.get_position() >= FINISH_POSITION - POSITION_ERROR;
		turn_count++;
		update_battle_status();
		append_log("────────── 第 " + turn_count + " 回合 ──────────");

		// 同時抵達時角色先動，怪物會留在終點等待下一次判定。
		if (character_ready) {
			waiting_character_action = true;
			append_log("【行動】輪到 " + battle_character.get_character().get_character_name() + "。");
			append_log("【操作】請從左側選擇技能並確認使用。");
			set_skill_selection_enabled(true);
		} else if (monster_ready) {
			append_log("【行動】輪到 " + battle_monster.get_monster().get_monster_name() + "。");
			run_after(400, new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					use_monster_skill();
				}
			});
		}
	}

	private void use_selected_skill() {
		if (!waiting_character_action || battle_finished) {
			return;
		}

		int skill_index = skill_list.getSelectedIndex();
		if (skill_index < 0 || skill_index >= character_skills.length) {
			MedievalDialog.show_message(this, "請先選擇技能。");
			return;
		}

		final Skill skill = character_skills[skill_index];
		final Character character = battle_character.get_character();
		if (character.get_current_mp() < skill.get_mp_cost()) {
			MedievalDialog.show_message(this, "MP 不足，無法使用這個技能。");
			return;
		}

		waiting_character_action = false;
		set_skill_selection_enabled(false);
		character.set_current_mp(character.get_current_mp() - skill.get_mp_cost());
		update_display();
		append_log("【技能】" + character.get_character_name() + " 使用 " + skill.get_skill_name() + "。");

		run_after(300, new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				append_log("【效果】" + skill.get_description());
				run_after(250, new ActionListener() {
					@Override
					public void actionPerformed(ActionEvent e) {
						perform_character_skill(skill);
					}
				});
			}
		});
	}

	private void perform_character_skill(Skill skill) {
		Character character = battle_character.get_character();
		SkillEffect effects[] = skill_effect_service.load_by_skill_id(
				skill.get_skill_id());
		if ("SUPPORT".equals(skill.get_skill_type())) {
			apply_character_effect(skill);
			update_display();
			append_log("【結果】強化效果已生效。");
			append_log("");
			action_by_character = true;
			finish_current_action();
			return;
		}
		if ("HEAL".equals(skill.get_skill_type())) {
			int heal = battle_service.calculate_heal(skill, battle_character.get_actual_magic());
			int target_hp = character.get_current_hp() + heal;
			if (target_hp > character.get_hp().get_actual_value()) {
				target_hp = character.get_hp().get_actual_value();
			}
			int actual_heal = target_hp - character.get_current_hp();
			apply_character_effect(skill);
			animate_hp_change(false, target_hp,
					character.get_character_name() + " 恢復 " + actual_heal + " 點 HP。", true);
		} else {
			int enemy_defense = defense_for_skill(skill, true);
			boolean physical = "PHYSICAL".equals(skill.get_skill_type());
			int penetration_percent = SkillEffectHelper.get_effect_int(effects,
					"PHYSICAL_PENETRATION", "percent");
			if (physical) {
				enemy_defense = battle_character
					.get_enemy_defense_after_physical_penetration(enemy_defense,
							penetration_percent);
			}
			int hp_cost = consume_character_hp_for_skill(skill, effects);
			int base_damage = battle_service.calculate_damage(skill,
					battle_character.get_actual_attack(),
					battle_character.get_actual_magic(), enemy_defense);
			if ("S013".equals(skill.get_skill_id())) {
				base_damage = calculate_lost_hp_damage(enemy_defense);
			}
			int marked_damage_percent = battle_character
					.consume_next_attack_damage_percent();
			int execute_hp_percent = SkillEffectHelper.get_effect_int(effects,
					"EXECUTE", "hp_percent_limit");
			int execute_hp_value = SkillEffectHelper.get_effect_int(effects,
					"EXECUTE", "hp_value_limit");
			if (can_execute(battle_monster.get_current_hp(),
					battle_monster.get_hp().get_actual_value(),
					execute_hp_percent, execute_hp_value)) {
				base_damage = battle_monster.get_current_hp();
				append_log("【斬殺】敵人生命已達斬殺條件，直接斬殺。");
			}
			boolean critical = physical && battle_character
					.roll_critical_hit(SkillEffectHelper.get_effect_int(effects,
							"CRITICAL_RATE_BONUS", "percent"));
			if (critical) {
				base_damage = (int) Math.ceil(base_damage * 1.5);
				append_log("【爆擊】本次物理傷害提升為 1.5 倍。");
				if ("E003".equals(character.get_profession_id())) {
					battle_character.add_killing_intent_stack(1);
					append_log("【殺意】獲得 1 層殺意。");
				}
			}
			if (hp_cost > 0) {
				append_log("【代價】消耗 " + hp_cost + " 點生命值。");
			}
			if (penetration_percent > 0) {
				append_log("【穿透】此技能額外忽略 "
						+ penetration_percent
						+ "% 物理防禦。");
			}
			apply_character_effect(skill);
			if (marked_damage_percent > 0) {
				append_log("【標記】獵鷹標記被引爆，本次技能傷害提升 "
						+ marked_damage_percent + "%。");
			}
			int damage = calculate_total_character_hit_damage(
					base_damage, effects, marked_damage_percent);
			int actual_damage = Math.min(damage,
					battle_monster.get_current_hp());
			if (physical) apply_physical_lifesteal(actual_damage);
			int true_damage = battle_character
					.calculate_killing_intent_true_damage(actual_damage);
			if (true_damage > 0) {
				damage += true_damage;
				append_log("【殺意】追加 " + true_damage + " 點真實傷害。");
			}
			if ("S003".equals(skill.get_skill_id())) {
				apply_s003_lost_hp_shield();
			}
			int target_hp = battle_monster.get_current_hp() - damage;
			if (target_hp < 0) {
				target_hp = 0;
			}
			animate_hp_change(true, target_hp,
					skill.get_skill_name()
					+ (SkillEffectHelper.get_hit_count(effects) > 1
								? " 連續命中 " + SkillEffectHelper.get_hit_count(effects)
										+ " 次，共造成 "
								: critical ? " 爆擊，造成 " : " 造成 ")
							+ damage + " 點傷害。", true);
		}
	}

	private int defense_for_skill(Skill skill, boolean target_is_monster) {
		if ("MAGICAL".equals(skill.get_skill_type())) {
			return target_is_monster
					? battle_monster.get_actual_mdef()
					: battle_character.get_actual_mdef();
		}
		return target_is_monster
				? battle_monster.get_actual_defense()
				: battle_character.get_actual_defense();
	}

	private int consume_character_hp_for_skill(Skill skill,
			SkillEffect effects[]) {
		int percent = SkillEffectHelper.get_effect_int(effects,
				"COST_HP", "cost_current_hp_percent");
		if ("S012".equals(skill.get_skill_id())) percent = Math.max(percent, 10);
		if ("S013".equals(skill.get_skill_id())) percent = Math.max(percent, 20);
		if (percent <= 0) return 0;
		Character character = battle_character.get_character();
		int cost = (int) Math.ceil(character.get_current_hp() * percent / 100.0);
		int max_cost = character.get_current_hp() - 1;
		if (max_cost < 0) max_cost = 0;
		cost = Math.min(cost, max_cost);
		character.set_current_hp(character.get_current_hp() - cost);
		update_display();
		return cost;
	}

	private int calculate_lost_hp_damage(int enemy_defense) {
		Character character = battle_character.get_character();
		int lost_hp = character.get_hp().get_actual_value()
				- character.get_current_hp();
		int raw_damage = 100 + (int) Math.ceil(lost_hp * 0.6)
				+ (int) Math.ceil(battle_character.get_actual_attack() * 0.3);
		int damage = raw_damage - enemy_defense;
		return Math.max(1, damage);
	}

	private void apply_s003_lost_hp_shield() {
		Character character = battle_character.get_character();
		int lost_hp = character.get_hp().get_actual_value()
				- character.get_current_hp();
		int shield = (int) Math.ceil(lost_hp * 0.1);
		if (shield <= 0) return;
		battle_character.add_dynamic_shield("S003_SHIELD",
				"重擊架勢", shield, 2);
		append_log("【護盾】重擊依已損失生命值獲得 "
				+ shield + " 點護盾，持續 2 回合。");
	}

	private boolean can_execute(int current_hp, int max_hp,
			int hp_percent_limit, int hp_value_limit) {
		if (hp_percent_limit > 0 && current_hp * 100 <= max_hp
				* hp_percent_limit) {
			return true;
		}
		return hp_value_limit > 0 && current_hp <= hp_value_limit;
	}

	private void apply_character_effect(Skill skill) {
		SkillBuff skill_buffs[] = buff_service.load_by_skill_id(
				skill.get_skill_id());
		for (int i = 0; i < skill_buffs.length; i++) {
			battle_character.apply_buff(skill_buffs[i]);
			battle_monster.apply_buff(skill_buffs[i]);
			append_log("【狀態】套用「"
					+ skill_buffs[i].get_buff().get_buff_name()
					+ "」，" + status_duration_text(
							skill_buffs[i].get_duration_turn()) + "。");
		}
		SkillEffect effects[] = skill_effect_service.load_by_skill_id(
				skill.get_skill_id());
		int action_percent = SkillEffectHelper.get_effect_int(effects, "GAIN_ACTION",
				"action_percent");
		if (action_percent > 0) {
			battle_character.add_pending_action(action_percent);
			append_log("【迅捷】本次行動結束後，行動值增加 "
					+ action_percent + "%。");
		}
	}

	private int calculate_total_character_hit_damage(int base_damage,
			SkillEffect effects[], int marked_damage_percent) {
		int hit_count = SkillEffectHelper.get_hit_count(effects);
		int total_damage = 0;
		for (int i = 0; i < hit_count; i++) {
			int percent = SkillEffectHelper.get_hit_percent(effects, i);
			int hit_damage = (int) Math.ceil(base_damage * percent / 100.0);
			if (marked_damage_percent > 0) {
				hit_damage = (int) Math.ceil(hit_damage
						* (1 + marked_damage_percent / 100.0));
			}
			int before_absorb = hit_damage;
			hit_damage = battle_monster.absorb_damage(hit_damage);
			int absorbed = before_absorb - hit_damage;
			if (absorbed > 0) {
				append_log("【護盾】第 " + (i + 1) + " 段攻擊被護盾吸收 "
						+ absorbed + " 點，剩餘護盾 "
						+ battle_monster.get_shield() + "。");
			}
			total_damage += hit_damage;
			if (hit_count > 1) {
				append_log("【連擊】第 " + (i + 1) + " 段造成 "
						+ hit_damage + " 點傷害。");
			}
		}
		return total_damage;
	}

	private void use_monster_skill() {
		if (battle_finished) {
			return;
		}

		final Skill skill = battle_service.choose_monster_skill(monster_skills, monster_skill_settings,
				battle_monster.get_current_mp());
		battle_monster.set_current_mp(battle_monster.get_current_mp() - skill.get_mp_cost());
		update_display();
		append_log("【技能】" + battle_monster.get_monster().get_monster_name()
				+ " 使用 " + skill.get_skill_name() + "。");

		run_after(300, new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				append_log("【效果】" + skill.get_description());
				run_after(250, new ActionListener() {
					@Override
					public void actionPerformed(ActionEvent e) {
						int damage = battle_service.calculate_damage(skill,
								battle_monster.get_actual_attack(),
								battle_monster.get_actual_magic(),
								defense_for_skill(skill, false));
						int marked_damage_percent = battle_monster
								.consume_next_attack_damage_percent();
						if (marked_damage_percent > 0) {
							damage = (int) Math.ceil(damage
									* (1 + marked_damage_percent / 100.0));
							append_log("【蓄勢】敵方本次傷害提升 "
									+ marked_damage_percent + "%。");
						}
						apply_monster_effect(skill);
						int buff_reflected_damage = battle_character
								.calculate_buff_reflected_damage(damage);
						int remaining_damage = battle_character.absorb_damage(damage);
						int absorbed = damage - remaining_damage;
						if (absorbed > 0) {
							append_log("【護盾】吸收 " + absorbed + " 點傷害，剩餘護盾 "
									+ battle_character.get_shield() + "。");
						}
						int actual_damage = Math.min(remaining_damage,
								battle_character.get_character().get_current_hp());
						apply_damage_reflection(actual_damage, buff_reflected_damage);
						int target_hp = battle_character.get_character().get_current_hp()
								- remaining_damage;
						if (target_hp < 0) {
							target_hp = 0;
						}
						animate_hp_change(false, target_hp,
								skill.get_skill_name() + " 造成 " + remaining_damage + " 點生命傷害。",
								false);
					}
				});
			}
		});
	}

	private void apply_monster_effect(Skill skill) {
		SkillBuff skill_buffs[] = buff_service.load_by_skill_id(
				skill.get_skill_id());
		for (int i = 0; i < skill_buffs.length; i++) {
			battle_monster.apply_self_buff(skill_buffs[i]);
			battle_character.apply_enemy_buff(skill_buffs[i]);
			append_log("【敵方狀態】套用「"
					+ skill_buffs[i].get_buff().get_buff_name()
					+ "」，" + status_duration_text(
							skill_buffs[i].get_duration_turn()) + "。");
		}
	}

	private String status_duration_text(int turns) {
		return turns < 0 ? "持續至成功觸發" : "持續 " + turns + " 回合";
	}

	// 每 30 毫秒改變少量 HP，直到血條抵達計算結果。
	private void animate_hp_change(boolean target_is_monster, int target_hp, String result_message,
			boolean character_is_actor) {
		if (target_is_monster) {
			monster_portrait.trigger_damage_flash();
		} else {
			character_portrait.trigger_damage_flash();
		}
		changing_monster_hp = target_is_monster;
		action_by_character = character_is_actor;
		pending_result_message = result_message;
		changing_hp_target = target_hp;
		changing_hp_bar = character_hp_bar;
		changing_hp_value = battle_character.get_character().get_current_hp();
		if (target_is_monster) {
			changing_hp_bar = monster_hp_bar;
			changing_hp_value = battle_monster.get_current_hp();
		}

		changing_hp_step = (int) Math.ceil(
				Math.abs(changing_hp_value - changing_hp_target) / 20.0);
		if (changing_hp_step < 1) {
			changing_hp_step = 1;
		}

		hp_animation_timer = new Timer(20, new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				move_hp_bar_one_step();
			}
		});
		hp_animation_timer.start();
	}

	private void move_hp_bar_one_step() {
		if (changing_hp_value < changing_hp_target) {
			changing_hp_value += changing_hp_step;
			if (changing_hp_value > changing_hp_target) {
				changing_hp_value = changing_hp_target;
			}
		} else {
			changing_hp_value -= changing_hp_step;
			if (changing_hp_value < changing_hp_target) {
				changing_hp_value = changing_hp_target;
			}
		}

		changing_hp_bar.setValue(changing_hp_value);
		changing_hp_bar.setString("HP " + changing_hp_value + " / " + changing_hp_bar.getMaximum());

		if (changing_hp_value == changing_hp_target) {
			hp_animation_timer.stop();
			if (changing_monster_hp) {
				battle_monster.set_current_hp(changing_hp_target);
			} else {
				battle_character.get_character().set_current_hp(changing_hp_target);
			}
			append_log("【結果】" + pending_result_message);
			append_log("");
			finish_current_action();
		}
	}

	private void finish_current_action() {
		if (action_by_character) {
			recover_turn_end_mp();
			battle_character.set_position(0);
			int action_percent = battle_character.finish_own_action();
			if (action_percent > 0) {
				battle_character.set_position(Math.min(FINISH_POSITION,
						FINISH_POSITION * action_percent / 100.0));
				append_log("【行動值】行動結束後恢復 " + action_percent + "% 行動值。");
			}
		} else {
			battle_monster.set_position(0);
			int action_percent = battle_monster.finish_own_action();
			if (action_percent > 0) {
				battle_monster.set_position(Math.min(FINISH_POSITION,
						FINISH_POSITION * action_percent / 100.0));
			}
		}
		update_display();

		if (check_battle_end()) {
			return;
		}
		run_after(450, new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				advance_to_next_turn();
			}
		});
	}

	private void apply_physical_lifesteal(int actual_damage) {
		int recovery = battle_character.calculate_physical_lifesteal(actual_damage);
		if (recovery <= 0) return;
		Character character = battle_character.get_character();
		int old_hp = character.get_current_hp();
		character.set_current_hp(Math.min(character.get_hp().get_actual_value(),
				character.get_current_hp() + recovery));
		int actual_recovery = character.get_current_hp() - old_hp;
		if (actual_recovery > 0) {
			append_log("【吸血】物理吸血恢復 " + actual_recovery + " 點 HP。");
			update_display();
		}
	}

	private void apply_damage_reflection(int actual_damage, int buff_reflected_damage) {
		int reflected = buff_reflected_damage
				+ battle_character.calculate_reflected_damage(actual_damage);
		if (reflected <= 0) return;
		reflected = Math.min(reflected, battle_monster.get_current_hp());
		battle_monster.set_current_hp(battle_monster.get_current_hp() - reflected);
		append_log("【反傷】反彈 " + reflected + " 點傷害。");
		update_display();
	}

	private void recover_turn_end_mp() {
		int recovered = battle_character.recover_mp_at_turn_end();
		if (recovered > 0) {
			append_log("【回魔】回合結束時恢復 " + recovered + " 點 MP。");
		}
	}

	private boolean check_battle_end() {
		if (!battle_monster.is_alive()) {
			battle_finished = true;
			close_battle_info_windows();
			set_skill_selection_enabled(false);
			Character character = battle_character.get_character();
			long base_experience = battle_monster.get_experience_reward();
			int base_gold = battle_monster.get_gold_reward();
			long experience = base_experience + (long) Math.ceil(
					base_experience * character
					.get_experience_reward_bonus_percent() / 100.0);
			int gold = base_gold + (int) Math.ceil(
					base_gold * character.get_gold_reward_bonus_percent()
					/ 100.0);
			character.set_gold(character.get_gold() + gold);
			int old_level = character.get_level();
			int level_up_count = level_service.add_experience(character, experience);
			append_log("════════ 戰鬥結束 ════════");
			append_log("【勝利】獲得 " + experience + " 點經驗值與 " + gold + " 金幣。");
			String drop_messages[] = item_service.roll_and_add_drops(character,
					battle_monster.get_monster().get_monster_id());
			String equipment_drop_messages[] = equipment_service.roll_and_add_drops(
					character,
					battle_monster.get_monster().get_monster_id());
			for (int i = 0; i < drop_messages.length; i++) {
				append_log("【掉落】" + drop_messages[i]);
			}
			for (int i = 0; i < equipment_drop_messages.length; i++) {
				append_log("【裝備掉落】" + equipment_drop_messages[i]);
			}
			if (level_up_count > 0) {
				append_log("【升級】Lv" + old_level + " → Lv" + character.get_level() + "。");
				append_log("【回復】升級後 HP、MP 已完全恢復。");
				learn_new_profession_skills(old_level, character.get_level());
			}
			int recovered_values[] = recover_after_battle(character);
			if (recovered_values[0] > 0 || recovered_values[1] > 0) {
				append_log("【遠征補給】戰鬥結束後恢復 "
						+ recovered_values[0] + " HP、"
						+ recovered_values[1] + " MP。");
			}
			append_log("【經驗】目前 EXP " + character.get_experience() + " / "
					+ level_service.get_next_level_exp(character.get_level()) + "。");
			if (current_stage != null) {
				boolean first_clear = !stage_progress_service.is_stage_cleared(
						character.get_character_id(), current_stage.get_stage_id());
				stage_progress_service.mark_stage_cleared(
						character.get_character_id(), current_stage.get_stage_id());
				if (first_clear) {
					append_log("【關卡】首次通關，下一關已解鎖。");
				} else {
					append_log("【關卡】已完成本次重複挑戰。");
				}
			}
			append_log("【結算】正在整理本次戰鬥獎勵。");
			battle_service.save_character_progress(character);
			update_display();
			update_battle_status();
			StringBuilder details = new StringBuilder();
			details.append("戰鬥獎勵\n\n");
			details.append("經驗值　+").append(experience).append("\n");
			details.append("金幣　　+").append(gold).append("\n");
			details.append("持有金幣　").append(character.get_gold()).append("\n");
			if (recovered_values[0] > 0 || recovered_values[1] > 0) {
				details.append("戰後恢復　HP +").append(recovered_values[0])
						.append("、MP +").append(recovered_values[1])
						.append("\n");
			}
			if (level_up_count > 0) {
				details.append("等級提升　Lv").append(old_level)
						.append(" → Lv").append(character.get_level()).append("\n");
			}
			details.append("\n戰利品\n");
			if (drop_messages.length == 0 && equipment_drop_messages.length == 0) {
				details.append("本次沒有額外掉落。\n");
			} else {
				for (int i = 0; i < drop_messages.length; i++) {
					details.append("・").append(drop_messages[i]).append("\n");
				}
				for (int i = 0; i < equipment_drop_messages.length; i++) {
					details.append("・").append(equipment_drop_messages[i]).append("\n");
				}
			}
			details.append("\n目前 EXP　").append(character.get_experience())
					.append(" / ").append(level_service
							.get_next_level_exp(character.get_level()));
			new BattleResultUi(this, true,
					battle_monster.get_monster().get_monster_name(),
					details.toString()).setVisible(true);
			return true;
		}

		if (!battle_character.is_alive()) {
			battle_finished = true;
			close_battle_info_windows();
			set_skill_selection_enabled(false);
			Character character = battle_character.get_character();
			long next_level_exp = level_service.get_next_level_exp(character.get_level());
			long experience_penalty = (long) Math.ceil(next_level_exp * 0.1);
			long actual_penalty = experience_penalty;
			if (actual_penalty > character.get_experience()) {
				actual_penalty = character.get_experience();
			}
			character.set_experience(character.get_experience() - actual_penalty);
			character.set_current_hp(character.get_hp().get_actual_value());
			character.set_current_mp(character.get_mp().get_actual_value());
			append_log("════════ 戰鬥結束 ════════");
			append_log("【失敗】" + character.get_character_name() + " 倒下。");
			append_log("【懲罰】失去 " + actual_penalty + " 點經驗值。");
			append_log("【回復】返回據點後 HP、MP 已完全恢復。");
			append_log("【經驗】目前 EXP " + character.get_experience() + " / " + next_level_exp + "。");
			append_log("【結算】正在整理本次戰鬥結果。");
			battle_service.save_character_progress(character);
			update_display();
			update_battle_status();
			String details = "戰鬥結果\n\n"
					+ "失去經驗值　-" + actual_penalty + "\n"
					+ "返回據點後 HP、MP 已完全恢復。\n\n"
					+ "目前 EXP　" + character.get_experience() + " / " + next_level_exp
					+ "\n\n重新整備後可以再次挑戰。";
			new BattleResultUi(this, false,
					battle_monster.get_monster().get_monster_name(),
					details).setVisible(true);
			return true;
		}
		return false;
	}

	private int[] recover_after_battle(Character character) {
		int percent = character.get_battle_end_recover_percent();
		if (percent <= 0) return new int[] {0, 0};
		int old_hp = character.get_current_hp();
		int old_mp = character.get_current_mp();
		int hp_recover = (int) Math.ceil(
				character.get_hp().get_actual_value() * percent / 100.0);
		int mp_recover = (int) Math.ceil(
				character.get_mp().get_actual_value() * percent / 100.0);
		character.set_current_hp(Math.min(
				character.get_hp().get_actual_value(), old_hp + hp_recover));
		character.set_current_mp(Math.min(
				character.get_mp().get_actual_value(), old_mp + mp_recover));
		return new int[] {
				character.get_current_hp() - old_hp,
				character.get_current_mp() - old_mp
		};
	}

	private void learn_new_profession_skills(int old_level, int new_level) {
		Character character = battle_character.get_character();
		ProfessionSkill profession_skills[] = battle_service
				.load_profession_skills(character.get_profession_id(), new_level);
		Skill learned_skills[] = battle_service
				.load_learned_character_skills(character.get_character_id());
		boolean equipped_changed = false;

		for (int i = 0; i < profession_skills.length; i++) {
			if (profession_skills[i].get_learn_level() > old_level) {
				Skill skill = battle_service.load_skill(profession_skills[i].get_skill_id());
				if (skill != null
						&& !contains_skill(learned_skills, learned_skills.length, skill.get_skill_id())
						&& battle_service.learn_character_skill(character.get_character_id(),
								skill.get_skill_id())) {
					append_log("【習得】學會技能「" + skill.get_skill_name() + "」。");
					if (character_skills.length < character.get_total_skill_slot_count()) {
						add_character_skill(skill);
						equipped_changed = true;
						append_log("【裝備】技能格尚有空位，已自動攜帶。");
					} else {
						append_log("【提示】技能格已滿，此技能已習得但尚未攜帶。");
					}
				}
			}
		}
		if (equipped_changed) {
			battle_service.save_equipped_character_skills(character.get_character_id(), character_skills);
		}
		refresh_character_skill_list();
	}

	private void add_character_skill(Skill skill) {
		Skill new_skills[] = new Skill[character_skills.length + 1];
		for (int i = 0; i < character_skills.length; i++) {
			new_skills[i] = character_skills[i];
		}
		new_skills[new_skills.length - 1] = skill;
		character_skills = new_skills;
	}

	private void run_after(int delay, ActionListener action) {
		if (delay_timer != null) {
			delay_timer.stop();
		}
		delay_timer = new Timer(delay, action);
		delay_timer.setRepeats(false);
		delay_timer.start();
	}

	private void stop_animation() {
		if (hp_animation_timer != null) {
			hp_animation_timer.stop();
		}
		if (item_status_animation_timer != null) {
			item_status_animation_timer.stop();
		}
		if (action_animation_timer != null) {
			action_animation_timer.stop();
		}
		if (delay_timer != null) {
			delay_timer.stop();
		}
	}

	private void set_skill_selection_enabled(boolean enabled) {
		// 技能清單始終保持可讀與彩色，只限制實際施放按鈕。
		skill_list.setEnabled(true);
		use_skill_button.setEnabled(enabled);
		use_item_button.setEnabled(enabled);
	}

	private void update_display() {
		if (battle_character == null) {
			return;
		}

		Character character = battle_character.get_character();
		character_portrait.setIcon(GameIconRegistry.profession(
				character.get_profession_id(), 126));
		character_name_label.setText(character.get_character_name() + "　等級 " + character.get_level());
		String shield_text = battle_character.get_shield() > 0
				? "　護盾 " + battle_character.get_shield() : "";
		character_value_label.setText("ATK " + battle_character.get_actual_attack() + "　AP "
				+ battle_character.get_actual_magic() + "　DEF "
				+ battle_character.get_actual_defense()
				+ "　MDEF " + battle_character.get_actual_mdef()
				+ "　SPEED " + battle_character.get_actual_speed() + shield_text);
		character_hp_bar.setMaximum(character.get_hp().get_actual_value());
		character_hp_bar.setValue(character.get_current_hp());
		character_hp_bar.setString("HP " + character.get_current_hp() + " / " + character.get_hp().get_actual_value());
		character_mp_bar.setMaximum(character.get_mp().get_actual_value());
		character_mp_bar.setValue(character.get_current_mp());
		character_mp_bar.setString("MP " + character.get_current_mp() + " / " + character.get_mp().get_actual_value());
		update_character_status_icons();

		if (battle_monster == null) {
			update_monster_status_icons();
			character_position_bar.setValue((int) battle_character.get_position());
			character_position_bar.setString("行動條 " + (int) battle_character.get_position() + " / 10000");
			content_pane.repaint();
			return;
		}

		monster_name_label.setText(battle_monster.get_monster().get_monster_name() + "　等級 "
				+ battle_monster.get_level());
		monster_portrait.setIcon(GameIconRegistry.monster(
				battle_monster.get_monster().get_monster_id(), 126));
		String monster_shield_text = battle_monster.get_shield() > 0
				? "　護盾 " + battle_monster.get_shield() : "";
		monster_value_label.setText("ATK " + battle_monster.get_actual_attack() + "　AP "
				+ battle_monster.get_actual_magic() + "　DEF "
				+ battle_monster.get_actual_defense() + "　MDEF "
				+ battle_monster.get_actual_mdef() + "　SPEED "
				+ battle_monster.get_actual_speed() + monster_shield_text);
		monster_hp_bar.setMaximum(battle_monster.get_hp().get_actual_value());
		monster_hp_bar.setValue(battle_monster.get_current_hp());
		monster_hp_bar.setString("HP " + battle_monster.get_current_hp() + " / "
				+ battle_monster.get_hp().get_actual_value());
		monster_mp_bar.setMaximum(battle_monster.get_mp().get_actual_value());
		monster_mp_bar.setValue(battle_monster.get_current_mp());
		monster_mp_bar.setString("MP " + battle_monster.get_current_mp() + " / "
				+ battle_monster.get_mp().get_actual_value());
		update_monster_status_icons();
		update_action_bar();
		content_pane.repaint();
	}

	private void update_character_status_icons() {
		BattleBuff buffs[] = battle_character.get_active_buffs();
		String signature = create_status_signature(buffs);
		if (signature.equals(character_status_signature)
				&& character_status_panel.getComponentCount() > 0) return;
		character_status_signature = signature;
		character_status_panel.removeAll();
		add_buff_icons(character_status_panel, buffs);
		refresh_status_panel(character_status_panel);
	}

	private void update_monster_status_icons() {
		BattleBuff buffs[] = battle_monster == null
				? new BattleBuff[0] : battle_monster.get_active_buffs();
		String signature = create_status_signature(buffs);
		if (signature.equals(monster_status_signature)
				&& monster_status_panel.getComponentCount() > 0) return;
		monster_status_signature = signature;
		monster_status_panel.removeAll();
		add_buff_icons(monster_status_panel, buffs);
		refresh_status_panel(monster_status_panel);
	}

	private String create_status_signature(BattleBuff buffs[]) {
		StringBuilder out = new StringBuilder();
		for (int i = 0; i < buffs.length; i++) {
			out.append(buffs[i].get_buff().get_buff_id()).append(":")
					.append(buffs[i].get_source_id()).append(":")
					.append(buffs[i].get_remaining_turns()).append(":")
					.append(buffs[i].get_stack_count()).append(";");
		}
		return out.toString();
	}

	private void add_buff_icons(JPanel panel, BattleBuff buffs[]) {
		for (int i = 0; i < buffs.length; i++) {
			JLabel icon = new JLabel(
					BattleStatusUiSupport.buff_icon(buffs[i], 28));
			icon.setToolTipText(
					BattleStatusUiSupport.buff_tooltip(buffs[i]));
			panel.add(icon);
		}
	}

	private void refresh_status_panel(JPanel panel) {
		panel.revalidate();
		panel.repaint();
	}

	private void update_action_bar() {
		character_position_bar.setValue((int) battle_character.get_position());
		character_position_bar.setString("行動條 " + (int) battle_character.get_position() + " / 10000");
		if (battle_monster != null) {
			monster_position_bar.setValue((int) battle_monster.get_position());
			monster_position_bar.setString("行動條 " + (int) battle_monster.get_position() + " / 10000");
		}
	}

	private class DamagePortrait extends JLabel {
		private static final long serialVersionUID = 1L;
		private int flash_step = -1;
		private Timer flash_timer;

		DamagePortrait() {
			setHorizontalAlignment(SwingConstants.CENTER);
			setBorder(new LineBorder(MedievalTheme.GOLD, 2));
		}

		void trigger_damage_flash() {
			if (flash_timer != null) flash_timer.stop();
			flash_step = 0;
			repaint();
			flash_timer = new Timer(65, new ActionListener() {
				@Override public void actionPerformed(ActionEvent e) {
					flash_step++;
					if (flash_step >= 8) {
						flash_timer.stop();
						flash_timer = null;
						flash_step = -1;
					}
					repaint();
				}
			});
			flash_timer.start();
		}

		@Override
		protected void paintComponent(Graphics graphics) {
			super.paintComponent(graphics);
			if (flash_step < 0) return;
			Graphics2D g2 = (Graphics2D) graphics.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
					RenderingHints.VALUE_ANTIALIAS_ON);
			float alpha = flash_step % 2 == 0 ? 0.58f : 0.25f;
			g2.setComposite(AlphaComposite.SrcOver.derive(alpha));
			g2.setColor(new Color(255, 25, 25));
			g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 18, 18);
			g2.setComposite(AlphaComposite.SrcOver);
			g2.setColor(new Color(255, 70, 55));
			g2.setStroke(new BasicStroke(5f));
			g2.drawRoundRect(3, 3, getWidth() - 7, getHeight() - 7, 18, 18);
			g2.dispose();
		}
	}

	private void update_battle_status() {
		if (battle_character == null) {
			return;
		}
		Character character = battle_character.get_character();
		long next_level_exp = level_service.get_next_level_exp(character.get_level());
		battle_status_label.setText("區域：" + current_region_name
				+ "　｜　Lv" + character.get_level()
				+ "　EXP " + character.get_experience() + " / " + next_level_exp
				+ "　｜　行動回合：" + turn_count
				+ "　｜　時間：" + String.format("%.2f", battle_time));
	}

	private void append_log(String message) {
		StyledDocument document = battle_log.getStyledDocument();
		SimpleAttributeSet style = create_log_style(message);
		try {
			document.insertString(document.getLength(), message + "\n", style);
			battle_log.setCaretPosition(document.getLength());
		} catch (BadLocationException e) {
			e.printStackTrace();
		}
	}

	private SimpleAttributeSet create_log_style(String message) {
		SimpleAttributeSet style = new SimpleAttributeSet();
		StyleConstants.setFontFamily(style, "Microsoft JhengHei");
		StyleConstants.setFontSize(style, 15);
		StyleConstants.setForeground(style, new Color(45, 52, 54));

		if (message.startsWith("────") || message.startsWith("════")) {
			StyleConstants.setForeground(style, new Color(65, 81, 95));
			StyleConstants.setBold(style, true);
		} else if (message.startsWith("【系統】")) {
			StyleConstants.setForeground(style, new Color(90, 103, 112));
		} else if (message.startsWith("【行動】")) {
			StyleConstants.setForeground(style, new Color(100, 66, 145));
			StyleConstants.setBold(style, true);
		} else if (message.startsWith("【操作】")) {
			StyleConstants.setForeground(style, new Color(47, 111, 79));
		} else if (message.startsWith("【區域】") || message.startsWith("【遭遇】")) {
			StyleConstants.setForeground(style, new Color(76, 103, 54));
			StyleConstants.setBold(style, true);
		} else if (message.startsWith("【技能】")) {
			StyleConstants.setForeground(style, new Color(40, 92, 150));
			StyleConstants.setBold(style, true);
		} else if (message.startsWith("【道具】")) {
			StyleConstants.setForeground(style, new Color(38, 128, 105));
			StyleConstants.setBold(style, true);
		} else if (message.startsWith("【效果】")) {
			StyleConstants.setForeground(style, new Color(174, 101, 32));
		} else if (message.startsWith("【結果】")) {
			StyleConstants.setForeground(style, new Color(177, 56, 56));
			if (message.contains("恢復")) {
				StyleConstants.setForeground(style, new Color(42, 128, 72));
			}
			StyleConstants.setBold(style, true);
		} else if (message.startsWith("【勝利】")) {
			StyleConstants.setForeground(style, new Color(34, 130, 70));
			StyleConstants.setBold(style, true);
		} else if (message.startsWith("【掉落】")) {
			StyleConstants.setForeground(style, new Color(157, 105, 24));
			StyleConstants.setBold(style, true);
		} else if (message.startsWith("【逃離】")) {
			StyleConstants.setForeground(style, new Color(154, 91, 35));
			StyleConstants.setBold(style, true);
		} else if (message.startsWith("【升級】") || message.startsWith("【習得】")
				|| message.startsWith("【裝備】") || message.startsWith("【回復】")) {
			StyleConstants.setForeground(style, new Color(34, 124, 142));
			StyleConstants.setBold(style, true);
		} else if (message.startsWith("【經驗】") || message.startsWith("【提示】")) {
			StyleConstants.setForeground(style, new Color(92, 92, 130));
		} else if (message.startsWith("【失敗】") || message.startsWith("【錯誤】")
				|| message.startsWith("【懲罰】")) {
			StyleConstants.setForeground(style, new Color(180, 45, 45));
			StyleConstants.setBold(style, true);
		}
		return style;
	}

	private class BattleSkillIconRenderer extends DefaultListCellRenderer {
		private static final long serialVersionUID = 1L;
		@Override
		public Component getListCellRendererComponent(JList<?> list, Object value,
				int index, boolean is_selected, boolean cell_has_focus) {
			JLabel label = (JLabel) super.getListCellRendererComponent(
					list, value, index, is_selected, cell_has_focus);
			if (index >= 0 && index < character_skills.length) {
				SkillUiSupport.configure_skill_label(label, character_skills[index],
						index, true, 42);
				label.setFont(MedievalTheme.font(Font.PLAIN, 15));
			}
			return label;
		}
	}
}
