package me.lenjoy.skygiants.settings.actionbar;

import me.lenjoy.skygiants.model.Arena;
import org.bukkit.entity.Player;
import org.mineacademy.fo.collection.SerializedMap;

public abstract class ActionbarElement {

	private final String format;

	protected ActionbarElement(final SerializedMap map) {
		format = map.getString("Format");
	}

	public String getForPlayer(final Player player, final Arena arena) {
		return replaceVariables(format, player, arena);
	}

	protected abstract String replaceVariables(String element, Player player, final Arena arena);

	// -----------------------------------------------------------------------------------
	// Static
	// -----------------------------------------------------------------------------------

	public static ActionbarElement getElement(final String identifier, final SerializedMap map) {
		if ("Player_Gold".equals(identifier))
			return new PlayerGoldElement(map);
		
		else if ("Land_State".equals(identifier))
			return new LandStateElement(map);

		return null;
	}
}
