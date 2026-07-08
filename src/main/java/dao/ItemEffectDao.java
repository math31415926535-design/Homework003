package dao;

import model.item.ItemEffect;
import model.item.ItemEffectParameter;

public interface ItemEffectDao {

	ItemEffect[] select_by_item_id(String item_id);

	ItemEffectParameter[] select_parameters(String item_effect_id);
}
