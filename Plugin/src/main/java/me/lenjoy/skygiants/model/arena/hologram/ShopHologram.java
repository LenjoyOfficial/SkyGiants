package me.lenjoy.skygiants.model.arena.hologram;

import me.lenjoy.skygiants.model.TeamLocationType;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaTeam;
import me.lenjoy.skygiants.settings.Messages;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.entity.Entity;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.model.SimpleHologram;

/**
 * A hologram above the shop entity in a game
 */
public class ShopHologram extends SimpleHologram {

	private final Arena arena;
	private final ArenaTeam team;

	/**
	 * Create a hologram for the shop of the given team
	 *
	 * @param arena
	 * @param team
	 */
	public ShopHologram(final Arena arena, final ArenaTeam team) {
		super(arena.getSettings().getTeamLocation(team.getTeam(), TeamLocationType.SHOP));

		this.arena = arena;
		this.team = team;

		setLore(StringUtils.splitByWholeSeparator(arena.getBroadcaster().replaceVariables(team, null, Common.join(Messages.Shop.HOLOGRAM_LORE, "\n")), "\n"));
		spawn();
	}

	/**
	 * @see org.mineacademy.fo.model.SimpleHologram#createEntity()
	 */
	@Override
	protected Entity createEntity() {
		return team.getShopVillager();
	}
}
