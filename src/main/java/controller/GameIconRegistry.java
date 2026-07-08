package controller;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

import util.DbConnection;

public final class GameIconRegistry {

	private static BufferedImage profession_atlas;
	private static BufferedImage item_atlas;
	private static BufferedImage item_atlas_02;
	private static BufferedImage equipment_atlas;
	private static BufferedImage equipment_atlas_02;
	private static BufferedImage monster_atlas;
	private static BufferedImage skill_atlas_01;
	private static BufferedImage skill_atlas_02;
	private static BufferedImage skill_atlas_03;
	private static BufferedImage buff_atlas;
	private static BufferedImage killing_intent_icon;
	private static BufferedImage effect_atlas;
	private static HashMap<String, ImageIcon> cache = new HashMap<String, ImageIcon>();
	private static final String ITEM_IDS[] = {
			"I001", "I002", "I003", "I004",
			"I005", "I006", "I101", "I102",
			"I103", "I104", "I105", "I106",
			"I201", "I202", "I203", "I204"
	};

	private GameIconRegistry() {
	}

	public static ImageIcon profession(String profession_id, int size) {
		int index = parse_number(profession_id) - 1;
		return icon("profession:" + profession_id, load_profession(), 3, 2, index, size);
	}

	public static ImageIcon skill(String skill_id, int size) {
		int number = parse_number(skill_id);
		if (number >= 40 && number <= 44) {
			return icon("skill:" + skill_id,
					load_skill_03(), 4, 4, number - 40, size);
		}
		if (number <= 16) {
			return icon("skill:" + skill_id, load_skill_01(), 4, 4, number - 1, size);
		}
		if (number > 44) {
			ImageIcon custom_icon = custom_skill_icon(skill_id, size);
			if (custom_icon != null && custom_icon.getIconWidth() > 0) {
				return custom_icon;
			}
			return effect(1, size);
		}
		return icon("skill:" + skill_id, load_skill_02(), 4, 4, number - 17, size);
	}

	private static ImageIcon custom_skill_icon(String skill_id, int size) {
		String cache_key = "custom_skill:" + skill_id + ":" + size;
		if (cache.containsKey(cache_key)) {
			return cache.get(cache_key);
		}
		ImageIcon icon = find_skill_effect_icon(skill_id, size);
		if (icon == null || icon.getIconWidth() <= 0) {
			icon = find_skill_buff_icon(skill_id, size);
		}
		if (icon != null && icon.getIconWidth() > 0) {
			cache.put(cache_key, icon);
		}
		return icon;
	}

	private static ImageIcon find_skill_effect_icon(String skill_id, int size) {
		Connection conn = DbConnection.get_db();
		if (conn == null) return null;
		String sql = "select e.icon_index from skill_effect se "
				+ "join effect e on se.effect_id=e.effect_id "
				+ "where se.skill_id=? order by se.effect_order limit 1";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, skill_id);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return effect(rs.getInt(1), size);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	private static ImageIcon find_skill_buff_icon(String skill_id, int size) {
		Connection conn = DbConnection.get_db();
		if (conn == null) return null;
		String sql = "select buff_id from skill_buff where skill_id=? order by id limit 1";
		try {
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, skill_id);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return buff(rs.getString(1), size);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	public static ImageIcon buff(String buff_id, int size) {
		if ("B012".equals(buff_id)) {
			return icon("buff:" + buff_id, load_buff(), 4, 3, 10, size);
		}
		if ("B013".equals(buff_id)) {
			return icon("buff:" + buff_id, load_buff(), 4, 3, 4, size);
		}
		if ("B015".equals(buff_id)) {
			return single_icon("buff:" + buff_id, load_killing_intent_icon(), size);
		}
		int index = parse_number(buff_id) - 1;
		return icon("buff:" + buff_id, load_buff(), 4, 3, index, size);
	}

	public static ImageIcon effect(int icon_index, int size) {
		return icon("effect:" + icon_index, load_effect(),
				6, 3, icon_index - 1, size);
	}

	public static ImageIcon item(String item_id, int size) {
		int second_index = map_item_02_index(item_id);
		if (second_index >= 0) {
			return icon("item:" + item_id, load_item_02(),
					4, 4, second_index, size);
		}
		int index = 0;
		for (int i = 0; i < ITEM_IDS.length; i++) {
			if (ITEM_IDS[i].equals(item_id)) {
				index = i;
				break;
			}
		}
		return icon("item:" + item_id, load_item(), 4, 4, index, size);
	}

	private static int map_item_02_index(String item_id) {
		if ("I107".equals(item_id)) return 0;
		if ("I108".equals(item_id)) return 1;
		if ("I109".equals(item_id)) return 2;
		if ("I110".equals(item_id)) return 3;
		if ("I111".equals(item_id)) return 4;
		if ("I301".equals(item_id)) return 5;
		if ("I302".equals(item_id)) return 6;
		if ("I303".equals(item_id)) return 7;
		if ("I304".equals(item_id)) return 8;
		if ("I305".equals(item_id)) return 9;
		return -1;
	}

	public static ImageIcon equipment(String equipment_id, int size) {
		int number = parse_equipment_number(equipment_id);
		if (number >= 24 && number <= 71) {
			int mapped_index = map_equipment_02_index(equipment_id, number);
			return icon("equipment:" + equipment_id,
					load_equipment_02(), 8, 6, mapped_index, size);
		}
		int index = number - 1;
		return icon("equipment:" + equipment_id,
				load_equipment(), 5, 5, index, size);
	}

	private static int map_equipment_02_index(String equipment_id, int number) {
		// 少數資料後來改名或換部位，不能再單純用 EQ 編號推圖示。
		if ("EQ048".equals(equipment_id)) return 41;
		if ("EQ054".equals(equipment_id)) return 31;
		if ("EQ055".equals(equipment_id)) return 32;
		if ("EQ056".equals(equipment_id)) return 43;
		if ("EQ061".equals(equipment_id)) return 38;
		if ("EQ062".equals(equipment_id)) return 39;
		if ("EQ063".equals(equipment_id)) return 40;
		if ("EQ064".equals(equipment_id)) return 39;
		if ("EQ065".equals(equipment_id)) return 40;
		if ("EQ066".equals(equipment_id)) return 42;
		if ("EQ067".equals(equipment_id)) return 43;
		if ("EQ068".equals(equipment_id)) return 44;
		if ("EQ069".equals(equipment_id)) return 45;
		if ("EQ070".equals(equipment_id)) return 46;
		if ("EQ071".equals(equipment_id)) return 47;
		return number - 24;
	}

	public static ImageIcon monster(String monster_id, int size) {
		int index = parse_number(monster_id) - 1;
		return icon("monster:" + monster_id, load_monster(), 4, 4, index, size);
	}

	private static ImageIcon icon(String key, BufferedImage atlas,
			int columns, int rows, int index, int size) {
		String cache_key = key + ":" + size;
		if (cache.containsKey(cache_key)) {
			return cache.get(cache_key);
		}
		if (atlas == null || index < 0 || index >= columns * rows) {
			return new ImageIcon();
		}
		int column = index % columns;
		int row = index / columns;
		int x1 = (int) Math.round(column * atlas.getWidth() / (double) columns);
		int x2 = (int) Math.round((column + 1) * atlas.getWidth() / (double) columns);
		int y1 = (int) Math.round(row * atlas.getHeight() / (double) rows);
		int y2 = (int) Math.round((row + 1) * atlas.getHeight() / (double) rows);
		int inset = crop_inset(key);
		if (x2 - x1 > inset * 2 + 20 && y2 - y1 > inset * 2 + 20) {
			x1 += inset;
			x2 -= inset;
			y1 += inset;
			y2 -= inset;
		}
		BufferedImage cell = atlas.getSubimage(x1, y1, x2 - x1, y2 - y1);
		BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = scaled.createGraphics();
		graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
				RenderingHints.VALUE_INTERPOLATION_BICUBIC);
		graphics.setRenderingHint(RenderingHints.KEY_RENDERING,
				RenderingHints.VALUE_RENDER_QUALITY);
		graphics.drawImage(cell.getScaledInstance(size, size, Image.SCALE_SMOOTH),
				0, 0, size, size, null);
		graphics.dispose();
		ImageIcon result = new ImageIcon(scaled);
		cache.put(cache_key, result);
		return result;
	}

	private static ImageIcon single_icon(String key, BufferedImage image, int size) {
		String cache_key = key + ":" + size;
		if (cache.containsKey(cache_key)) {
			return cache.get(cache_key);
		}
		if (image == null) {
			return new ImageIcon();
		}
		BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = scaled.createGraphics();
		graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
				RenderingHints.VALUE_INTERPOLATION_BICUBIC);
		graphics.setRenderingHint(RenderingHints.KEY_RENDERING,
				RenderingHints.VALUE_RENDER_QUALITY);
		graphics.drawImage(image.getScaledInstance(size, size, Image.SCALE_SMOOTH),
				0, 0, size, size, null);
		graphics.dispose();
		ImageIcon result = new ImageIcon(scaled);
		cache.put(cache_key, result);
		return result;
	}

	private static int crop_inset(String key) {
		if (key == null) return 0;
		if (key.startsWith("profession:")) return 0;
		if (key.startsWith("effect:") || key.startsWith("buff:")) return 2;
		return 4;
	}

	private static BufferedImage load_profession() {
		if (profession_atlas == null) profession_atlas = load("profession-icons.png");
		return profession_atlas;
	}

	private static BufferedImage load_item() {
		if (item_atlas == null) item_atlas = load("item-icons.png");
		return item_atlas;
	}

	private static BufferedImage load_item_02() {
		if (item_atlas_02 == null) item_atlas_02 = load("item-icons-02.png");
		return item_atlas_02;
	}

	private static BufferedImage load_equipment() {
		if (equipment_atlas == null) {
			equipment_atlas = load("equipment-icons.png");
		}
		return equipment_atlas;
	}

	private static BufferedImage load_equipment_02() {
		if (equipment_atlas_02 == null) {
			equipment_atlas_02 = load("equipment-icons-02.png");
		}
		return equipment_atlas_02;
	}

	private static BufferedImage load_monster() {
		if (monster_atlas == null) monster_atlas = load("monster-icons.png");
		return monster_atlas;
	}

	private static BufferedImage load_skill_01() {
		if (skill_atlas_01 == null) skill_atlas_01 = load("skill-icons-01.png");
		return skill_atlas_01;
	}

	private static BufferedImage load_skill_02() {
		if (skill_atlas_02 == null) skill_atlas_02 = load("skill-icons-02.png");
		return skill_atlas_02;
	}

	private static BufferedImage load_skill_03() {
		if (skill_atlas_03 == null) skill_atlas_03 = load("skill-icons-03.png");
		return skill_atlas_03;
	}

	private static BufferedImage load_buff() {
		if (buff_atlas == null) buff_atlas = load("buff-icons.png");
		return buff_atlas;
	}

	private static BufferedImage load_killing_intent_icon() {
		if (killing_intent_icon == null) {
			killing_intent_icon = load("buff-killing-intent.png");
		}
		return killing_intent_icon;
	}

	private static BufferedImage load_effect() {
		if (effect_atlas == null) effect_atlas = load("effect-icons.png");
		return effect_atlas;
	}

	private static BufferedImage load(String file_name) {
		File file = new File("picture/icons/" + file_name);
		try {
			if (file.isFile()) {
				return ImageIO.read(file);
			}
			java.net.URL resource = GameIconRegistry.class
					.getResource("/picture/icons/" + file_name);
			return resource == null ? null : ImageIO.read(resource);
		} catch (IOException e) {
			e.printStackTrace();
			return null;
		}
	}

	private static int parse_number(String id) {
		if (id == null || id.length() < 2) return 1;
		try {
			return Integer.parseInt(id.substring(1));
		} catch (NumberFormatException e) {
			return 1;
		}
	}

	private static int parse_equipment_number(String id) {
		if (id == null || id.length() < 3) return 1;
		try {
			return Integer.parseInt(id.substring(2));
		} catch (NumberFormatException e) {
			return 1;
		}
	}
}
