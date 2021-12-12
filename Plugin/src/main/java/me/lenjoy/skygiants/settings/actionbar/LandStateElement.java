package me.lenjoy.skygiants.settings.actionbar;

import me.lenjoy.skygiants.model.Arena;
import me.lenjoy.skygiants.model.ArenaTeam;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.collection.SerializedMap;
import org.mineacademy.fo.model.Replacer;

public class LandStateElement extends ActionbarElement {

	private final String destructibleLand;
	private final String protectedLand;

	LandStateElement(final SerializedMap map) {
		super(map);

		destructibleLand = Common.colorize(map.getString("Destructible_Land"));
		protectedLand = Common.colorize(map.getString("Protected_Land"));
	}

	@Override
	protected String replaceVariables(final String element, final Player player, final Arena arena) {
		// Check if player is standing on destructible or protected block
		final Location location = player.getLocation();
		boolean isProtected = arena.getSettings().getCenterRegion().isWithin(location);

		for (final ArenaTeam otherTeam : arena.getAliveTeams())
			if (arena.getGiantRegion(otherTeam).isWithin(location) || arena.getShopRegion(otherTeam).isWithin(location)) {
				isProtected = true;

				break;
			}

		return Replacer.replaceArray(element,
				"landState", isProtected ? protectedLand : destructibleLand
		);
	}
}
