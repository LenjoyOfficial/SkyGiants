package me.lenjoy.skygiants.model;

import me.lenjoy.skygiants.model.arena.Arena;
import org.apache.commons.lang3.StringUtils;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * The type of an arena location
 */
@Getter
@AllArgsConstructor
public enum ArenaLocationType {
	/**
	 * The waiting lobby location where players spawn after entering a game
	 */
	WAITING("Waiting_Spawn", "&e&l{name}\n&7Waiting Lobby"),

	/**
	 * The spawn location for players who have been eliminated
	 */
	SPECTATOR("Spectator_Spawn", "&e&l{name}\n&2Spectator Spawn"),

	/**
	 * The location where the beast will spawn periodically
	 */
	BEAST("Beast_Spawn", "&e&l{name}\n&cBeast Spawn");

	private final String path;
	private final String lore;

	/**
	 * Returns the hologram lore with {name} replaced with the arena's name
	 *
	 * @param arena
	 * @return
	 */
	public final String[] getLoreForArena(final Arena arena) {
		return StringUtils.splitPreserveAllTokens(lore.replace("{name}", arena.getName()), '\n');
	}
}
