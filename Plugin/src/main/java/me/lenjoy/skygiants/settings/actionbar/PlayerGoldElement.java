package me.lenjoy.skygiants.settings.actionbar;

import me.lenjoy.skygiants.model.arena.Arena;
import org.bukkit.entity.Player;
import org.mineacademy.fo.model.Variables;

public class PlayerGoldElement extends ActionBarElement {

	PlayerGoldElement() {
		super("Player_Gold");
	}

	@Override
	public String formatForPlayer(final Player player, final Arena arena) {
		return Variables.replace(format, player);
	}
}
