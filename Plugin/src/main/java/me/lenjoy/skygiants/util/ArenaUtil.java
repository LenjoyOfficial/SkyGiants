package me.lenjoy.skygiants.util;

import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.model.arena.ArenaPlayer;
import me.lenjoy.skygiants.model.arena.hologram.WantedHologram;
import me.lenjoy.skygiants.settings.Settings;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import lombok.NonNull;
import lombok.experimental.UtilityClass;

@UtilityClass
public class ArenaUtil {

	/**
	 * Clones and centers the given location's x, y, z, yaw and pitch values.
	 *
	 * @param location
	 * @return the centered location
	 */
	public Location centerLocation(final Location location) {
		if (location == null)
			return null;

		final Location newLocation = location.clone();

		newLocation.setX(newLocation.getBlockX() + 0.5);
		newLocation.setY(newLocation.getBlockY());
		newLocation.setZ(newLocation.getBlockZ() + 0.5);

		newLocation.setYaw(Math.round(newLocation.getYaw() / 45F) * 45F);
		newLocation.setPitch(Math.round(newLocation.getPitch() / 45F) * 45F);

		return newLocation;
	}

	/**
	 * Adds a 1 second blindness potion effect to the player.
	 *
	 * @param player
	 */
	public void addBlindnessEffect(final Player player) {
		if (Settings.Ingame.BLINDNESS_EFFECT)
			player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 20, 1, false, false));
	}

	/**
	 * Updates the visibility of the wanted player's hologram to the given player
	 *
	 * @param player  the player to show to/hide from
	 * @param updated the player whose hologram to update
	 * @param show    true if show the hologram, false if hide
	 */
	public void updateWantedHologram(final @NonNull Player player, final @NonNull Player updated, final boolean show) {
		final ArenaPlayer ingameData = SGPlayer.getIngameData(updated);
		if (ingameData == null)
			return;

		final WantedHologram hologram = ingameData.getWantedHologram();

		if (hologram != null) {
			if (show)
				hologram.showTo(player);
			else
				hologram.hideFrom(player);
		}
	}
}
