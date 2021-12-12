package me.lenjoy.skygiants.model.hologram;

import java.lang.ref.Reference;
import java.lang.ref.WeakReference;

import me.lenjoy.skygiants.model.Arena;
import me.lenjoy.skygiants.model.ArenaTeam;
import me.lenjoy.skygiants.model.TeamLocationType;
import me.lenjoy.skygiants.settings.Messages;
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

		setLore(Common.convert(Messages.Shop.HOLOGRAM_LORE, line -> this.arena.get().getBroadcaster().replaceVariables(team, null, line)).toArray(new String[0]));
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
