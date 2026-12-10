package me.lenjoy.skygiants.model.arena.hologram;

import me.lenjoy.skygiants.settings.Messages;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.mineacademy.fo.model.SimpleHologram;

/**
 * The hologram above a wanted player in a game
 */
public final class WantedHologram extends SimpleHologram {

	/**
	 * The wanted player
	 */
	private final Player player;

	/**
	 * Create a new hologram for a player that has just become wanted
	 *
	 * @param player
	 */
	public WantedHologram(final Player player) {
		super(player.getLocation().add(0, 0.5, 0));

		this.player = player;

		setLore(Messages.Ingame.Players.WANTED_HOLOGRAM_LORE.toArray(new String[0]));

		// Make this hologram follow the player
		/*new BukkitRunnable() {
			@Override
			public void run() {
				if (!isSpawned()) {
					cancel();

					return;
				}

				teleport(player.getLocation().add(0, 0.5, 0));
			}

		}.runTaskTimer(SkyGiantsPlugin.getInstance(), 2, 1);*/
	}

	/**
	 * @see org.mineacademy.fo.model.SimpleHologram#createEntity()
	 */
	@Override
	protected Entity createEntity() {
		final ArmorStand stand = player.getWorld().spawn(getLastTeleportLocation(), ArmorStand.class);

		stand.setVisible(false);
		stand.setGravity(false);
		stand.setMarker(true);

		return stand;
	}
}
