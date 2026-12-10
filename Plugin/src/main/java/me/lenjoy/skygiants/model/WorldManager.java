package me.lenjoy.skygiants.model;

import me.lenjoy.skygiants.model.arena.Arena;
import org.bukkit.World;

/**
 * An interface for managing arena worlds
 */
public abstract class WorldManager {

	/**
	 * Loads and backs up the world for the given arena with the given world name.
	 * If a world with the given name already exists, it will be returned.
	 * The arena must be in EDITING, WAITING or ENDING state.
	 *
	 * @param arena
	 * @param worldName
	 * @return the loaded world
	 * @throws org.mineacademy.fo.exception.FoException              if the arena isn't in EDITING, WAITING or ENDING state
	 * @throws me.lenjoy.skygiants.model.ArenaWorldNotFoundException if there wasn't any world found with the given name
	 */
	public abstract World loadWorld(Arena arena, String worldName);

	/**
	 * Saves a copy of the given arena's world into the plugin's "backup" folder.
	 * The arena must be in EDITING, WAITING or ENDING state.
	 *
	 * @param arena
	 * @param world
	 * @throws org.mineacademy.fo.exception.FoException if the arena isn't in EDITING, WAITING or ENDING state
	 */
	public abstract void backupWorld(Arena arena, World world);

	/**
	 * Restores the world for the given arena, including blocks and entities.
	 * The arena must be in EDITING, WAITING or ENDING state, and mustn't have players in it.
	 *
	 * @param arena
	 * @return the restored world, may or may not be the same one as the {@code world} parameter
	 * @throws org.mineacademy.fo.exception.FoException if the arena isn't in EDITING, WAITING or ENDING state,
	 *                                                  or if there are players in it
	 */
	public abstract World restoreWorld(Arena arena);
}
