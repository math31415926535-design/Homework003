package controller;

import java.awt.Color;

import javax.swing.JTextPane;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

/**
 * 技能與道具說明共用的語意配色。
 */
public final class EffectTextStyle {
	private static final Color PHYSICAL = new Color(154, 54, 39);
	private static final Color MAGIC = new Color(47, 79, 142);
	private static final Color HEAL = new Color(43, 119, 67);
	private static final Color BUFF = new Color(155, 96, 22);
	private static final Color ACTION = new Color(33, 108, 118);
	private static final Color MUTED = new Color(102, 82, 65);

	private EffectTextStyle() {
	}

	public static void set_skill_text(JTextPane pane, String text) {
		set_text(pane, text, true);
	}

	public static void set_item_text(JTextPane pane, String text) {
		set_text(pane, text, false);
	}

	private static void set_text(JTextPane pane, String text, boolean skill_text) {
		StyledDocument document = pane.getStyledDocument();
		try {
			document.remove(0, document.getLength());
			String lines[] = text.split("\n", -1);
			for (int i = 0; i < lines.length; i++) {
				append_line(document, lines[i], skill_text);
				if (i < lines.length - 1) {
					document.insertString(document.getLength(), "\n", normal());
				}
			}
			pane.setCaretPosition(0);
		} catch (BadLocationException e) {
			pane.setText(text);
		}
	}

	private static void append_line(StyledDocument document, String line,
			boolean skill_text) throws BadLocationException {
		if (line.startsWith("【")) {
			document.insertString(document.getLength(), line, style(BUFF, true));
		} else if (line.startsWith("技能效果：")) {
			append_label(document, line, effect_color(line));
		} else if (line.startsWith("技能威力：")) {
			append_label(document, line, BUFF);
		} else if (line.startsWith("預估傷害：")) {
			append_label(document, line, PHYSICAL);
		} else if (line.startsWith("恢復量：")) {
			append_label(document, line, HEAL);
		} else if (line.startsWith("附加效果：")
				|| line.startsWith("道具效果：")) {
			document.insertString(document.getLength(), line, style(BUFF, true));
		} else if (line.startsWith("・")) {
			document.insertString(document.getLength(), line,
					style(effect_color(line), true));
		} else if (line.startsWith("定位：")) {
			append_label(document, line, MUTED);
		} else if (line.startsWith("說明：") || line.startsWith("道具描述：")) {
			append_label(document, line, MedievalTheme.INK);
		} else if (!skill_text && line.indexOf("：") >= 0) {
			append_label(document, line, MedievalTheme.INK);
		} else {
			document.insertString(document.getLength(), line, normal());
		}
	}

	private static void append_label(StyledDocument document, String line,
			Color value_color) throws BadLocationException {
		int split = line.indexOf('：');
		if (split < 0) {
			document.insertString(document.getLength(), line, style(value_color, false));
			return;
		}
		document.insertString(document.getLength(), line.substring(0, split + 1),
				style(MedievalTheme.INK, true));
		document.insertString(document.getLength(), line.substring(split + 1),
				style(value_color, true));
	}

	private static Color effect_color(String line) {
		if (line.contains("MP")) {
			return MAGIC;
		}
		if (line.contains("恢復") || line.contains("HP")) {
			return HEAL;
		}
		if (line.contains("魔法") || line.contains("AP")) {
			return MAGIC;
		}
		if (line.contains("速度") || line.contains("行動")) {
			return ACTION;
		}
		if (line.contains("護盾") || line.contains("DEF")) {
			return BUFF;
		}
		if (line.contains("物理") || line.contains("ATK") || line.contains("傷害")) {
			return PHYSICAL;
		}
		return BUFF;
	}

	private static SimpleAttributeSet normal() {
		return style(MedievalTheme.INK, false);
	}

	private static SimpleAttributeSet style(Color color, boolean bold) {
		SimpleAttributeSet style = new SimpleAttributeSet();
		StyleConstants.setForeground(style, color);
		StyleConstants.setBold(style, bold);
		StyleConstants.setFontFamily(style, "Microsoft JhengHei");
		StyleConstants.setFontSize(style, 15);
		return style;
	}
}
