package me.lenjoy.skygiants.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public enum ArenaDeathCause {
	/**
	 * When the player is killed by another player in a fight
	 */
	KILL_BY_PLAYER("Kill_By_Player"),

	/**
	 * When the player falls into the void without being hit before
	 */
	VOID("Void"),

	/**
	 * When another player knocks the player into the void
	 */
	VOID_BY_PLAYER("Void_By_Player"),

	/**
	 * When the player dies from fall damage
	 */
	FALL("Fall"),

	/**
	 * When another player knocks the player off and dies from fall damage
	 */
	FALL_BY_PLAYER("Fall_By_Player"),

	/**
	 * When the player burns to death
	 */
	FIRE("Fire"),

	/**
	 * When another player shots the player with a bow or fireball
	 */
	SHOT_BY_PLAYER("Shot_By_Player"),

	/**
	 * When the player dies from a nearby explosion
	 */
	EXPLOSION("Explosion"),

	/**
	 * When the player dies from ticking poison damage
	 */
	POISON("Poison"),

	/**
	 * When the player dies from the attack of a beast
	 */
	BEAST("Beast"),

	/**
	 * When a player dies in another way we couldn't detect
	 */
	UNKNOWN("Unknown");

	@Getter
	private final String path;
}
