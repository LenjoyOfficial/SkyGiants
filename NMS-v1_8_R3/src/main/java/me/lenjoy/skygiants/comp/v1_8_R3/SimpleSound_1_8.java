package me.lenjoy.skygiants.comp.v1_8_R3;

import org.apache.commons.lang.StringUtils;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.Valid;

public final class SimpleSound_1_8 {

	private Sound_1_8 sound;

	/**
	 * The volume value
	 */
	private float volume = 1.0F;

	/**
	 * The pitch value
	 */
	private float pitch = 1.0F;

	/**
	 * Create a new sound from the raw line,
	 * we accept the plain SOUND name or the following syntax: SOUND VOLUME PITCH
	 * for example: ENTITY_PLAYER_HURT 1.0F 1.0F
	 *
	 * @param line
	 */
	public SimpleSound_1_8(final String line) {
		final String[] values = line.contains(", ") ? StringUtils.splitByWholeSeparator(line, ", ") : StringUtils.split(line, " ");

		try {
			sound = Sound_1_8.convert(values[0]);

		} catch (final IllegalArgumentException ex) {
			Common.throwError(ex, "Sound '" + values[0] + "' doesn't have a compatible name in Sound_1_8, try converting with SimpleSound instead");
		}

		if (values.length == 1)
			return;

		Valid.checkBoolean(values.length == 3, "Malformed sound type, use format: 'sound' OR 'sound volume pitch'. Got: " + line);
		Valid.checkNotNull(sound, "Unable to parse sound from: " + line);

		volume = Float.parseFloat(values[1]);
		pitch = Float.parseFloat(values[2]);
	}

	/**
	 * Play the sound to the given players
	 *
	 * @param players
	 */
	public void play(final Iterable<Player> players) {
		for (final Player player : players)
			play(player);
	}

	/**
	 * Play the sound to the given player
	 *
	 * @param player
	 */
	public void play(final Player player) {
		player.playSound(player.getLocation(), sound.getMinecraftName(), volume, pitch);
	}

	/**
	 * Play the sound at the given location
	 *
	 * @param location
	 */
	public void play(final Location location) {
		if (location.getWorld() == null)
			return;

		for (final Player player : location.getWorld().getPlayers())
			player.playSound(location, sound.getMinecraftName(), volume, pitch);
	}
}
