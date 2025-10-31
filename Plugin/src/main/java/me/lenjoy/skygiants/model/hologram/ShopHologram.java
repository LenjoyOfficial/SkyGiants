package me.lenjoy.skygiants.model.hologram;

import java.lang.ref.Reference;
import java.lang.ref.WeakReference;

import me.lenjoy.skygiants.model.Arena;
import me.lenjoy.skygiants.model.ArenaTeam;
import me.lenjoy.skygiants.model.TeamLocationType;
import me.lenjoy.skygiants.settings.Messages;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.entity.Entity;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.model.SimpleHologram;

/**
 * A hologram above the shop entity in a game
 */
public class ShopHologram extends SimpleHologram {

	private final Reference<Arena> arena;
	private final ArenaTeam team;

	/**
	 * Create a hologram for the shop of the given team
	 *
	 * @param arena
	 * @param team
	 */
	public ShopHologram(final Arena arena, final ArenaTeam team) {
		super(arena.getSettings().getTeamLocation(team, TeamLocationType.SHOP));

		this.arena = new WeakReference<>(arena);
		this.team = team;

		setLore(StringUtils.splitByWholeSeparator(arena.getBroadcaster().replaceVariables(team, null, Common.join(Messages.Shop.HOLOGRAM_LORE, "\n")), "\n"));
		spawn();
	}

	/**
	 * @see org.mineacademy.fo.model.SimpleHologram#createEntity()
	 */
	@Override
	protected Entity createEntity() {
		return arena.get().getTeamTag(team, "ShopVillager", Entity.class);
	}
}
