package controller;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.LineBorder;

import model.account.Member;
import model.character.Character;
import model.character.Profession;
import model.region.AdventureStage;
import model.region.Region;
import model.skill.Skill;
import service.impl.BattleServiceImpl;
import service.impl.LevelServiceImpl;
import service.impl.MemberServiceImpl;
import service.impl.RegionServiceImpl;
import service.impl.StageProgressServiceImpl;

public class MapAdventureLobbyUi extends JFrame implements GameHomeParent {
	private static final long serialVersionUID = 1L;

	private Member member;
	private Character characters[];
	private Character selected_character;
	private Region regions[];
	private Region selected_region;
	private AdventureStage stages[] = new AdventureStage[0];
	private AdventureStage selected_stage;
	private JLabel character_summary;
	private JLabel character_name_label;
	private JLabel character_profession_label;
	private JProgressBar character_hp_bar;
	private JProgressBar character_mp_bar;
	private JProgressBar character_exp_bar;
	private WorldMapPanel map_panel;
	private JPanel stage_panel;
	private JLabel region_title;
	private JTextArea region_description;
	private JTextArea stage_description;
	private MapHotspotButton region_buttons[];
	private JButton stage_buttons[] = new JButton[0];
	private BattleServiceImpl battle_service = new BattleServiceImpl();
	private LevelServiceImpl level_service = new LevelServiceImpl();
	private MemberServiceImpl member_service = new MemberServiceImpl();
	private RegionServiceImpl region_service = new RegionServiceImpl();
	private StageProgressServiceImpl stage_progress_service =
			new StageProgressServiceImpl();

	public MapAdventureLobbyUi(Member member) {
		this(member, null);
	}

	public MapAdventureLobbyUi(Member member, Character character) {
		this(member, character, null);
	}

	public MapAdventureLobbyUi(Member member, Character character,
			String preferred_region_id) {
		this.member = member;
		characters = member_service.load_characters(member.get_id());
		regions = region_service.load_regions();
		selected_character = character == null && characters.length > 0 ? characters[0] : character;
		create_ui();
		update_character_summary();
		if (regions.length > 0) select_region(find_region_index(preferred_region_id));
	}

	private int find_region_index(String region_id) {
		if (region_id != null) {
			for (int i = 0; i < regions.length; i++) {
				if (region_id.equals(regions[i].get_region_id())) return i;
			}
		}
		return 0;
	}

	private void create_ui() {
		setTitle("維爾薩王國・世界地圖");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(30, 5, 1220, 900);
		setResizable(false);

		MedievalTheme.MedievalBackgroundPanel root =
				new MedievalTheme.MedievalBackgroundPanel(205);
		setContentPane(root);

		JLabel title = label("維爾薩王國・冒險地圖", Font.BOLD, 30, 360, 8, 500, 42);
		root.add(title);
		JLabel welcome = label(member.get_name() + "，請選擇地圖上的冒險地區",
				Font.PLAIN, 14, 360, 48, 500, 24);
		root.add(welcome);

		JPanel character_panel = panel(40, 78, 1130, 160);
		root.add(character_panel);
		character_panel.add(label("出征角色", Font.BOLD, 16, 25, 16, 90, 34));

		JLabel portrait = new JLabel();
		portrait.setBounds(125, 18, 48, 48);
		if (selected_character != null) {
			portrait.setIcon(GameIconRegistry.profession(
					selected_character.get_profession_id(), 48));
		}
		character_panel.add(portrait);

		character_name_label = label("尚未選擇角色", Font.BOLD, 18, 185, 12, 180, 30);
		character_panel.add(character_name_label);
		character_profession_label = label("", Font.PLAIN, 14, 185, 42, 180, 24);
		character_panel.add(character_profession_label);

		character_hp_bar = status_bar("HP", MedievalTheme.BLOOD);
		character_hp_bar.setBounds(390, 18, 215, 24);
		character_panel.add(character_hp_bar);
		character_mp_bar = status_bar("MP", MedievalTheme.MANA);
		character_mp_bar.setBounds(625, 18, 215, 24);
		character_panel.add(character_mp_bar);
		character_exp_bar = status_bar("EXP", MedievalTheme.GOLD);
		character_exp_bar.setBounds(860, 18, 215, 24);
		character_panel.add(character_exp_bar);

		character_summary = label("", Font.PLAIN, 13, 390, 48, 685, 24);
		character_panel.add(character_summary);
		if (is_admin()) {
			JButton test_tool_button = button("測試工具", 960, 48, 130, 32);
			test_tool_button.addActionListener(new ActionListener() {
				@Override public void actionPerformed(ActionEvent e) {
					if (!has_character()) return;
					setEnabled(false);
					new AdminTestToolUi(MapAdventureLobbyUi.this,
							member, selected_character).setVisible(true);
				}
			});
			character_panel.add(test_tool_button);
		}
/*
		JLabel selected_name = label(selected_character == null ? "尚未選擇角色"
				: selected_character.get_character_name(),
				Font.BOLD, 17, 120, 17, 300, 40);
		if (selected_character != null) {
			selected_name.setIcon(GameIconRegistry.profession(
					selected_character.get_profession_id(), 36));
			selected_name.setIconTextGap(10);
		}
		character_panel.add(selected_name);
		character_summary = label("", Font.PLAIN, 14, 450, 17, 650, 40);
		character_panel.add(character_summary);
*/

		int action_width = 160;
		add_action(character_panel, "角色資訊", 25,
				action_width, new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				if (has_character()) new CharacterInfoUi(selected_character).setVisible(true);
			}
		});
		add_action(character_panel, "攜帶技能", 205,
				action_width, new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				if (!has_character()) return;
				Skill skills[] = battle_service.load_character_skills(
						selected_character.get_character_id());
				setEnabled(false);
				new SkillEquipUi(MapAdventureLobbyUi.this, selected_character, skills).setVisible(true);
			}
		});
		add_action(character_panel, "道具背包", 385,
				action_width, new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				if (!has_character()) return;
				setEnabled(false);
				new ItemTestUi(MapAdventureLobbyUi.this, selected_character).setVisible(true);
			}
		});
		add_action(character_panel, "裝備管理", 565,
				action_width, new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				if (!has_character()) return;
				setEnabled(false);
				new EquipmentUi(MapAdventureLobbyUi.this, selected_character).setVisible(true);
			}
		});
		add_action(character_panel, "冒險者商店", 745,
				action_width, new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				if (!has_character()) return;
				setEnabled(false);
				new ShopUi(MapAdventureLobbyUi.this,
						selected_character).setVisible(true);
			}
		});
		JButton logout_small = button("返回角色名冊",
				925, 96, 175, 42);
		logout_small.addActionListener(new ActionListener() {
			@Override public void actionPerformed(ActionEvent e) {
				new CharacterSelectUi(member, selected_character).setVisible(true);
				dispose();
			}
		});
		character_panel.add(logout_small);

		map_panel = new WorldMapPanel();
		map_panel.setBounds(40, 255, 720, 480);
		root.add(map_panel);
		create_hotspots();

		stage_panel = panel(780, 255, 390, 540);
		root.add(stage_panel);
		region_title = label("選擇地區", Font.BOLD, 22, 35, 18, 320, 35);
		stage_panel.add(region_title);
		region_description = text_area(35, 62, 320, 82);
		JScrollPane region_scroll = new JScrollPane(region_description);
		region_scroll.setBounds(35, 62, 320, 82);
		stage_panel.add(region_scroll);
		stage_description = text_area(35, 382, 320, 70);
		JScrollPane stage_scroll = new JScrollPane(stage_description);
		stage_scroll.setBounds(35, 382, 320, 70);
		stage_panel.add(stage_scroll);
		JLabel stage_tip = label("點選關卡查看完整情報", Font.PLAIN, 14, 75, 470, 240, 48);
		stage_panel.add(stage_tip);

		JLabel tip = label("點擊地圖地標選擇地區", Font.PLAIN, 14, 210, 745, 380, 25);
		root.add(tip);
		MedievalTheme.finish(this);
		for (int i = 0; i < region_buttons.length; i++) region_buttons[i].restore_map_style();
	}

	private void create_hotspots() {
		int positions[][] = {
			{30, 25, 270, 175},
			{460, 25, 225, 155},
			{25, 275, 285, 175},
			{275, 145, 245, 185},
			{440, 285, 255, 165}
		};
		region_buttons = new MapHotspotButton[regions.length];
		for (int i = 0; i < regions.length; i++) {
			final int index = i;
			MapHotspotButton hotspot = new MapHotspotButton(
					regions[i].get_region_name(), "Lv" + regions[i].get_min_level()
							+ "～" + regions[i].get_max_level());
			int p[] = positions[Math.min(i, positions.length - 1)];
			hotspot.setBounds(p[0], p[1], p[2], p[3]);
			hotspot.addActionListener(new ActionListener() {
				@Override public void actionPerformed(ActionEvent e) { select_region(index); }
			});
			region_buttons[i] = hotspot;
			map_panel.add(hotspot);
		}
	}

	private void select_region(int index) {
		selected_region = regions[index];
		for (int i = 0; i < region_buttons.length; i++) {
			region_buttons[i].set_selected(i == index);
		}
		region_title.setText(selected_region.get_region_name());
		region_description.setText(selected_region.get_description()
				+ "\n建議等級：Lv" + selected_region.get_min_level()
				+ "～" + selected_region.get_max_level());
		stages = region_service.load_stages(selected_region.get_region_id());
		rebuild_stage_list();
	}

	private void rebuild_stage_list() {
		for (int i = 0; i < stage_buttons.length; i++) stage_panel.remove(stage_buttons[i]);
		stage_buttons = new JButton[stages.length];
		selected_stage = null;
		for (int i = 0; i < stages.length; i++) {
			final int index = i;
			boolean cleared = stage_progress_service.is_stage_cleared(
					selected_character == null ? null : selected_character.get_character_id(),
					stages[i].get_stage_id());
			boolean unlocked = stage_progress_service.is_stage_unlocked(
					selected_character == null ? null : selected_character.get_character_id(),
					stages[i].get_stage_id());
			String stage_status = cleared ? "已通關" : unlocked ? "可挑戰" : "未解鎖";
			JButton stage = button("<html><div style='text-align:left'>"
					+ stages[i].get_stage_name() + "　" + stage_status
					+ "<br><small>建議 Lv"
					+ stages[i].get_recommended_level() + "</small></div></html>",
					35, 158 + i * 72, 320, 60);
			MedievalTheme.style_button(stage);
			stage.setEnabled(unlocked);
			stage.addActionListener(new ActionListener() {
				@Override public void actionPerformed(ActionEvent e) { open_stage_detail(index); }
			});
			stage_buttons[i] = stage;
			stage_panel.add(stage);
		}
		stage_description.setText(stages.length == 0
				? "這個地區目前沒有可進入的關卡。"
				: "點選上方關卡後，將顯示敵人、掉落物與已攜帶技能。");
		stage_panel.revalidate();
		stage_panel.repaint();
	}

	private void select_stage(int index) {
		selected_stage = stages[index];
		for (int i = 0; i < stage_buttons.length; i++) {
			stage_buttons[i].setBorder(new LineBorder(
					i == index ? MedievalTheme.GOLD_LIGHT : MedievalTheme.GOLD,
					i == index ? 4 : 2));
		}
		stage_description.setText(selected_stage.get_description());
	}

	private void open_stage_detail(int index) {
		if (!has_character() || selected_region == null
				|| index < 0 || index >= stages.length) return;
		selected_stage = stages[index];
		if (!stage_progress_service.is_stage_unlocked(
				selected_character.get_character_id(),
				selected_stage.get_stage_id())) {
			MedievalDialog.show_message(this, "尚未解鎖此關卡，請先通關前一關。");
			return;
		}
		new StageDetailUi(member, selected_character, selected_region, selected_stage)
				.setVisible(true);
		dispose();
	}

	private void update_character_summary() {
		if (character_summary == null || selected_character == null) return;
		character_name_label.setText(selected_character.get_character_name());
		character_profession_label.setText(profession_name(selected_character.get_profession_id())
				+ "　Lv" + selected_character.get_level());
		set_bar(character_hp_bar, "HP", selected_character.get_current_hp(),
				selected_character.get_hp().get_actual_value());
		set_bar(character_mp_bar, "MP", selected_character.get_current_mp(),
				selected_character.get_mp().get_actual_value());
		int next_exp = safe_int(level_service.get_next_level_exp(
				selected_character.get_level()));
		set_bar(character_exp_bar, "EXP", safe_int(selected_character.get_experience()),
				next_exp);
		character_hp_bar.setForeground(MedievalTheme.BLOOD);
		character_mp_bar.setForeground(MedievalTheme.MANA);
		character_exp_bar.setForeground(MedievalTheme.GOLD);
		character_summary.setText("ATK " + selected_character.get_atk().get_actual_value()
				+ "　AP " + selected_character.get_ap().get_actual_value()
				+ "　DEF " + selected_character.get_def().get_actual_value()
				+ "　SPEED " + selected_character.get_speed().get_actual_value());
	}

	private String profession_name(String id) {
		Profession professions[] = member_service.load_professions();
		for (int i = 0; i < professions.length; i++) {
			if (professions[i].get_profession_id().equals(id)) {
				return professions[i].get_profession_name();
			}
		}
		return id;
	}

	private boolean has_character() {
		if (selected_character != null) return true;
		MedievalDialog.show_message(this, "目前沒有可使用的角色。");
		return false;
	}

	private JPanel panel(int x, int y, int width, int height) {
		JPanel panel = new JPanel();
		panel.setLayout(null);
		panel.setBounds(x, y, width, height);
		panel.setOpaque(true);
		panel.setBackground(new Color(48, 37, 28));
		panel.setBorder(new LineBorder(MedievalTheme.GOLD, 1));
		return panel;
	}

	private JLabel label(String text, int style, int size, int x, int y, int w, int h) {
		JLabel label = new JLabel(text);
		label.setFont(MedievalTheme.font(style, size));
		label.setHorizontalAlignment(SwingConstants.CENTER);
		label.setBounds(x, y, w, h);
		return label;
	}

	private JButton button(String text, int x, int y, int w, int h) {
		JButton button = new JButton(text);
		button.setBounds(x, y, w, h);
		return button;
	}

	private JProgressBar status_bar(String name, Color color) {
		JProgressBar bar = new JProgressBar();
		bar.setStringPainted(true);
		bar.setForeground(color);
		bar.setBackground(MedievalTheme.NIGHT);
		bar.setBorder(new LineBorder(MedievalTheme.GOLD, 1));
		return bar;
	}

	private void set_bar(JProgressBar bar, String name, int value, int max) {
		int safe_max = Math.max(1, max);
		bar.setMaximum(safe_max);
		bar.setValue(Math.max(0, Math.min(value, safe_max)));
		bar.setString(name + "　" + value + " / " + safe_max);
	}

	private int safe_int(long value) {
		return value > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) value;
	}

	private JTextArea text_area(int x, int y, int w, int h) {
		JTextArea area = new JTextArea();
		area.setEditable(false);
		area.setLineWrap(true);
		area.setWrapStyleWord(true);
		area.setBounds(x, y, w, h);
		return area;
	}

	private void add_action(JPanel panel, String text, int x, int width,
			ActionListener listener) {
		JButton button = button(text, x, 96, width, 42);
		button.addActionListener(listener);
		panel.add(button);
	}

	@Override public void apply_character_parameter(Character character) {
		selected_character = character;
		MedievalTheme.restore_window(this);
		update_character_summary();
	}
	@Override public void apply_equipped_skills(Skill equipped_skills[]) {
		MedievalTheme.restore_window(this);
	}
	@Override public void close_child_window() {
		MedievalTheme.restore_window(this);
		update_character_summary();
	}
	@Override public void apply_bag_character(Character character) {
		if (character != null) selected_character = character;
		close_child_window();
	}
	@Override public boolean is_admin() { return member != null && member.is_admin(); }

	private static class WorldMapPanel extends JPanel {
		private static final long serialVersionUID = 1L;
		private Image image;
		WorldMapPanel() {
			setLayout(null);
			File file = new File("picture/valthera-world-map.png");
			if (file.isFile()) image = new ImageIcon(file.getAbsolutePath()).getImage();
			else {
				java.net.URL url = MapAdventureLobbyUi.class.getResource("/picture/valthera-world-map.png");
				if (url != null) image = new ImageIcon(url).getImage();
			}
		}
		@Override protected void paintComponent(Graphics graphics) {
			super.paintComponent(graphics);
			if (image == null) return;
			Graphics2D g2 = (Graphics2D) graphics.create();
			g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
					RenderingHints.VALUE_INTERPOLATION_BICUBIC);
			g2.drawImage(image, 0, 0, getWidth(), getHeight(), null);
			g2.setColor(MedievalTheme.GOLD);
			g2.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
			g2.dispose();
		}
	}

	private static class MapHotspotButton extends JButton {
		private static final long serialVersionUID = 1L;
		private String name;
		private String level;
		private boolean selected;
		private boolean hovered;
		MapHotspotButton(String name, String level) {
			this.name = name;
			this.level = level;
			setText("<html><center>" + name + "<br><small>" + level + "</small></center></html>");
			addMouseListener(new MouseAdapter() {
				@Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
				@Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
			});
			restore_map_style();
		}
		void set_selected(boolean value) { selected = value; repaint(); }
		void restore_map_style() {
			setFont(MedievalTheme.font(Font.BOLD, 16));
			setForeground(Color.WHITE);
			setContentAreaFilled(false);
			setOpaque(false);
			setFocusPainted(false);
			setBorder(null);
		}
		@Override protected void paintComponent(Graphics graphics) {
			Graphics2D g2 = (Graphics2D) graphics.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
					RenderingHints.VALUE_ANTIALIAS_ON);
			if (hovered || selected) {
				g2.setComposite(AlphaComposite.SrcOver.derive(selected ? 0.30f : 0.18f));
				g2.setColor(Color.BLACK);
				g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 20, 20);
			}
			g2.setComposite(AlphaComposite.SrcOver);
			g2.setColor(selected ? MedievalTheme.GOLD_LIGHT : new Color(255, 255, 255, 150));
			g2.setStroke(new java.awt.BasicStroke(selected ? 4f : 1.5f));
			g2.drawRoundRect(3, 3, getWidth() - 7, getHeight() - 7, 20, 20);
			g2.dispose();
			super.paintComponent(graphics);
		}
	}
}
