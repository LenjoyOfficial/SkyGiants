package me.lenjoy.skygiants.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * An exception thrown when an arena can't find its world and therefore can't be loaded
 */
@RequiredArgsConstructor
public final class ArenaWorldNotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	/**
	 * The name of the missing world
	 */
	@Getter
	private final String worldName;
}
