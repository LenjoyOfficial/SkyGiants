package me.lenjoy.skygiants.settings.actionbar;

import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaTeam;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.mineacademy.fo.model.Replacer;

public final class LandStateElement extends ActionBarElement {

	private String destructibleLand;
	private String protectedLand;

	LandStateElement() {
		super("Land_State");
	}

	@Override
	public String formatForPlayer(final Player player, final Arena arena) {
		// Check if player is standing on destructible or protected block
		final Location location = player.getLocation();
		boolean isProtected = arena.getSettings().getCenterRegion().isWithin(location);

		for (final ArenaTeam otherTeam : arena.getAliveTeams()) {
			if (otherTeam.getGiantRegion().isWithin(location) || otherTeam.getShopRegion().isWithin(location)) {
				isProtected = true;

				break;
			}
		}

		return Replacer.replaceArray(format,
				"landState", isProtected ? protectedLand : destructibleLand
		);
	}

	@Override
	protected void onLoadElement() {
		destructibleLand = getString("Destructible_Land");
		protectedLand = getString("Protected_Land");
	}
}
