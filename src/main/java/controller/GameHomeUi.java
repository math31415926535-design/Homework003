package controller;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import model.character.Character;
import model.region.Region;
import model.skill.Skill;
import service.impl.BattleServiceImpl;
import service.impl.RegionServiceImpl;

public class GameHomeUi extends JFrame implements GameHomeParent {
	private static final long serialVersionUID = 1L;

	private JPanel content_pane;
	private JComboBox<String> character_selector;
	private JComboBox<String> region_selector;
	private JComboBox<String> stage_selector;
	private JLabel character_summary;
	private Character characters[] = new Character[0];
	private Character selected_character;
	private Region regions[] = new Region[0];
	private BattleServiceImpl battle_service = new BattleServiceImpl();
	private RegionServiceImpl region_service = new RegionServiceImpl();

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				GameHomeUi frame = new GameHomeUi();
				frame.setVisible(true);
			}
		});
	}

	public GameHomeUi() {
		this(null);
	}

	public GameHomeUi(Character current_character) {
		characters = battle_service.load_all_characters();
		regions = region_service.load_regions();
		selected_character = current_character;
		if (selected_character == null && characters.length > 0) {
			selected_character = characters[0];
		}
		create_ui();
		update_character_summary();
	}

	private void create_ui() {
		setTitle("RPG 遊戲主頁");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(220, 80, 820, 650);

		content_pane = new JPanel();
		content_pane.setBackground(new Color(228, 237, 222));
		content_pane.setBorder(new EmptyBorder(10, 10, 10, 10));
		content_pane.setLayout(null);
		setContentPane(content_pane);

		JLabel title = new JLabel("冒險準備大廳");
		title.setFont(new Font("Microsoft JhengHei", Font.BOLD, 30));
		title.setHorizontalAlignment(SwingConstants.CENTER);
		title.setBounds(225, 20, 350, 45);
		content_pane.add(title);

		JPanel character_panel = create_panel();
		character_panel.setBounds(30, 85, 740, 200);
		content_pane.add(character_panel);

		JLabel character_title = new JLabel("角色準備");
		character_title.setFont(new Font("Microsoft JhengHei", Font.BOLD, 21));
		character_title.setHorizontalAlignment(SwingConstants.CENTER);
		character_title.setBounds(270, 10, 200, 30);
		character_panel.add(character_title);

		JLabel character_label = new JLabel("目前角色");
		character_label.setFont(new Font("Microsoft JhengHei", Font.BOLD, 15));
		character_label.setBounds(35, 55, 80, 30);
		character_panel.add(character_label);

		String character_names[] = new String[characters.length];
		int selected_character_index = 0;
		for (int i = 0; i < characters.length; i++) {
			character_names[i] = characters[i].get_character_id() + "｜"
					+ characters[i].get_character_name();
			if (selected_character != null && characters[i].get_character_id()
					.equals(selected_character.get_character_id())) {
				selected_character_index = i;
			}
		}
		character_selector = new JComboBox<String>(character_names);
		character_selector.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 15));
		character_selector.setBounds(115, 55, 230, 30);
		if (characters.length > 0) {
			character_selector.setSelectedIndex(selected_character_index);
		}
		character_selector.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int index = character_selector.getSelectedIndex();
				if (index >= 0 && index < characters.length) {
					selected_character = battle_service
							.load_character(characters[index].get_character_id());
					update_character_summary();
				}
			}
		});
		character_panel.add(character_selector);

		character_summary = new JLabel();
		character_summary.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 15));
		character_summary.setBounds(370, 50, 335, 40);
		character_panel.add(character_summary);

		JButton character_info_button = create_button(character_panel, "角色資訊", 35, 115, 150);
		character_info_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				new CharacterInfoUi(selected_character).setVisible(true);
			}
		});

		JButton parameter_button = create_button(character_panel, "調整角色參數", 205, 115, 150);
		parameter_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				setEnabled(false);
				new CharacterParameterUi(GameHomeUi.this, selected_character).setVisible(true);
			}
		});

		JButton skill_button = create_button(character_panel, "調整攜帶技能", 375, 115, 150);
		skill_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				Skill equipped_skills[] = battle_service
						.load_character_skills(selected_character.get_character_id());
				setEnabled(false);
				new SkillEquipUi(GameHomeUi.this, selected_character, equipped_skills).setVisible(true);
			}
		});

		JButton bag_button = create_button(character_panel, "開啟背包", 545, 115, 150);
		bag_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				setEnabled(false);
				new ItemTestUi(GameHomeUi.this, selected_character).setVisible(true);
			}
		});

		JPanel stage_panel = create_panel();
		stage_panel.setBounds(30, 305, 740, 200);
		content_pane.add(stage_panel);

		JLabel stage_title = new JLabel("選擇冒險關卡");
		stage_title.setFont(new Font("Microsoft JhengHei", Font.BOLD, 21));
		stage_title.setHorizontalAlignment(SwingConstants.CENTER);
		stage_title.setBounds(270, 10, 200, 30);
		stage_panel.add(stage_title);

		JLabel region_label = new JLabel("區域");
		region_label.setFont(new Font("Microsoft JhengHei", Font.BOLD, 15));
		region_label.setBounds(60, 60, 60, 30);
		stage_panel.add(region_label);

		String region_names[] = new String[regions.length];
		for (int i = 0; i < regions.length; i++) {
			region_names[i] = regions[i].get_region_name() + "　Lv"
					+ regions[i].get_min_level() + "～" + regions[i].get_max_level();
		}
		region_selector = new JComboBox<String>(region_names);
		region_selector.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 15));
		region_selector.setBounds(120, 60, 250, 30);
		stage_panel.add(region_selector);

		JLabel stage_label = new JLabel("關卡");
		stage_label.setFont(new Font("Microsoft JhengHei", Font.BOLD, 15));
		stage_label.setBounds(400, 60, 60, 30);
		stage_panel.add(stage_label);

		stage_selector = new JComboBox<String>(new String[] {"普通怪", "菁英怪", "首領怪"});
		stage_selector.setFont(new Font("Microsoft JhengHei", Font.PLAIN, 15));
		stage_selector.setBounds(460, 60, 210, 30);
		stage_panel.add(stage_selector);

		JButton enter_button = create_button(stage_panel, "進入選擇的關卡", 250, 120, 240);
		enter_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				enter_stage();
			}
		});

		JButton system_home_button = new JButton("返回系統主頁");
		system_home_button.setFont(new Font("Microsoft JhengHei", Font.BOLD, 16));
		system_home_button.setBounds(420, 535, 200, 45);
		system_home_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				new HomeUi().setVisible(true);
				dispose();
			}
		});
		content_pane.add(system_home_button);

		JButton shop_button = new JButton("前往冒險者商店");
		shop_button.setFont(new Font("Microsoft JhengHei", Font.BOLD, 16));
		shop_button.setBounds(180, 535, 200, 45);
		shop_button.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				if (selected_character == null) {
					MedievalDialog.show_message(
							GameHomeUi.this, "角色資料尚未載入。");
					return;
				}
				setEnabled(false);
				new ShopUi(GameHomeUi.this, selected_character).setVisible(true);
			}
		});
		content_pane.add(shop_button);
	}

	private JPanel create_panel() {
		JPanel panel = new JPanel();
		panel.setBackground(new Color(243, 247, 239));
		panel.setBorder(new LineBorder(new Color(77, 106, 74), 2));
		panel.setLayout(null);
		return panel;
	}

	private JButton create_button(JPanel panel, String text, int x, int y, int width) {
		JButton button = new JButton(text);
		button.setFont(new Font("Microsoft JhengHei", Font.BOLD, 15));
		button.setBounds(x, y, width, 42);
		panel.add(button);
		return button;
	}

	private void update_character_summary() {
		if (selected_character == null || character_summary == null) {
			return;
		}
		character_summary.setText("Lv" + selected_character.get_level()
				+ "　HP " + selected_character.get_current_hp() + "/"
				+ selected_character.get_hp().get_actual_value()
				+ "　MP " + selected_character.get_current_mp() + "/"
				+ selected_character.get_mp().get_actual_value());
	}

	private void enter_stage() {
		if (selected_character == null || region_selector.getSelectedIndex() < 0) {
			MedievalDialog.show_message(this, "角色或區域資料尚未載入。");
			return;
		}
		String rank_ids[] = {"K001", "K002", "K003"};
		Region region = regions[region_selector.getSelectedIndex()];
		String rank_id = rank_ids[stage_selector.getSelectedIndex()];
		BattleTestUi battle_ui = new BattleTestUi(selected_character, region, rank_id);
		battle_ui.setVisible(true);
		dispose();
	}

	@Override
	public void apply_character_parameter(Character character) {
		selected_character = character;
		setEnabled(true);
		update_character_summary();
	}

	@Override
	public void apply_equipped_skills(Skill equipped_skills[]) {
		setEnabled(true);
	}

	@Override
	public void close_child_window() {
		setEnabled(true);
		update_character_summary();
	}

	@Override
	public void apply_bag_character(Character character) {
		selected_character = character;
		setEnabled(true);
		update_character_summary();
	}

	@Override
	public boolean is_admin() {
		return false;
	}
}
