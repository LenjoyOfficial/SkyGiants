package me.lenjoy.skygiants.settings.actionbar;

import me.lenjoy.skygiants.model.Arena;
import org.bukkit.entity.Player;
import org.mineacademy.fo.collection.SerializedMap;
import org.mineacademy.fo.model.Variables;

public class PlayerGoldElement extends ActionbarElement {

	PlayerGoldElement(final SerializedMap map) {
		super(map);
	}

	@Override
	protected String replaceVariables(final String element, final Player player, final Arena arena) {
		return Variables.replace(element, player);
	}
}
