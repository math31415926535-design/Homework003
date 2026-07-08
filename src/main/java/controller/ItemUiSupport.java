package controller;

import model.item.Item;
import model.item.ItemEffect;
import model.item.ItemEffectParameter;
import service.impl.ItemServiceImpl;

/**
 * 各道具頁面共用的效果說明格式。
 */
public final class ItemUiSupport {
	private ItemUiSupport() {
	}

	public static String create_effect_text(Item item, ItemServiceImpl item_service) {
		ItemEffect effects[] = item_service.load_effects(item.get_item_id());
		if (effects.length == 0) {
			return "";
		}
		StringBuilder out = new StringBuilder("道具效果：\n");
		for (int i = 0; i < effects.length; i++) {
			ItemEffectParameter parameters[] = item_service
					.load_parameters(effects[i].get_item_effect_id());
			out.append(format_effect(effects[i].get_effect_type(), parameters));
		}
		return out.toString();
	}

	private static String format_effect(String effect_type,
			ItemEffectParameter parameters[]) {
		int flat_value = 0;
		double percent_value = 0;
		for (int i = 0; i < parameters.length; i++) {
			if ("flat_value".equals(parameters[i].get_parameter_name())) {
				flat_value = Integer.parseInt(parameters[i].get_parameter_value());
			} else if ("percent_value".equals(parameters[i].get_parameter_name())) {
				percent_value = Double.parseDouble(parameters[i].get_parameter_value());
			}
		}

		String resource = "RECOVER_MP".equals(effect_type) ? "MP" : "HP";
		if ("RECOVER_HP".equals(effect_type) || "RECOVER_MP".equals(effect_type)) {
			StringBuilder out = new StringBuilder("・恢復");
			if (flat_value > 0) {
				out.append(flat_value).append(resource);
			}
			if (percent_value > 0) {
				if (flat_value > 0) {
					out.append("+");
				}
				out.append(format_number(percent_value))
						.append("%最大").append(resource);
			}
			return out.append("\n").toString();
		}
		return "・" + effect_type + "\n";
	}

	private static String format_number(double value) {
		if (value == Math.floor(value)) {
			return String.valueOf((int) value);
		}
		return String.valueOf(value);
	}
}
