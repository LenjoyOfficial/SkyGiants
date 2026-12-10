package me.lenjoy.skygiants.model;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaGroup;
import org.bukkit.Location;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.FileUtil;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.collection.StrictMap;
import org.mineacademy.fo.debug.LagCatcher;
import org.mineacademy.fo.settings.ConfigItems;
import org.mineacademy.fo.settings.YamlConfig;

import lombok.experimental.UtilityClass;

@UtilityClass
public class ArenaRegistry {

	private final ConfigItems<ArenaGroup> groups = ConfigItems.fromFolder("arenagroups", ArenaGroup.class);

	private final StrictMap<String, Arena> arenas = new StrictMap<>();
	private final StrictMap<UUID, Arena> arenasByWorld = new StrictMap<>();

	// --------------------------------------------------------------------------
	// Accessing groups and arenas
	// --------------------------------------------------------------------------

	/**
	 * Tries to find the arena group with the given name
	 *
	 * @param name
	 * @return the arena group, or null if nothing found
	 */
	public ArenaGroup findGroup(final String name) {
		return groups.findItem(name);
	}

	/**
	 * Tries to get the arena with the given name
	 *
	 * @param name
	 * @return the arena, or null if nothing found
	 */
	public Arena findArena(final String name) {
		return arenas.get(name);
	}

	/**
	 * Returns this location's arena, or null if no arena is there
	 *
	 * @param location
	 * @return
	 */
	public Arena findArena(final Location location) {
		return arenasByWorld.get(location.getWorld().getUID());
	}

	/**
	 * @return A copied list of the registered groups
	 */
	public Collection<ArenaGroup> getGroups() {
		return groups.getItems();
	}

	/**
	 * @return A new list of the registered arenas
	 */
	public List<Arena> getArenas() {
		final List<Arena> arenas = new ArrayList<>();

		for (final ArenaGroup group : getGroups())
			arenas.addAll(group.getRegisteredArenas());

		return arenas;
	}

	// --------------------------------------------------------------------------
	// Registering groups
	// --------------------------------------------------------------------------

	/**
	 * Registers a new group with the given name
	 *
	 * @param name
	 * @return the created group
	 */
	public ArenaGroup createAndRegisterGroup(final String name) {
		Valid.checkBoolean(!groups.isItemLoaded(name), "Group with name " + name + " already exists");

		return groups.loadOrCreateItem(name);
	}

	/**
	 * Registers a new arena with the given name and group
	 *
	 * @param name
	 * @param group
	 * @return the created arena
	 */
	public Arena createAndRegisterArena(final String name, final ArenaGroup group) {
		Valid.checkBoolean(!arenas.containsKey(name), "Arena with name " + name + " already exists");

		final Arena arena = new Arena(name, group);
		arenas.put(name, arena);

		if (arena.getWorld() != null)
			arenasByWorld.put(arena.getWorld().getUID(), arena);

		return arena;
	}

	/**
	 * Updates the arena world in the registry, removing the old world and adding the new one
	 *
	 * @param arena
	 * @param oldWorldUuid
	 * @return
	 */
	public Arena updateArenaWorld(final Arena arena, UUID oldWorldUuid) {
		arenasByWorld.remove(oldWorldUuid);
		arenasByWorld.put(arena.getWorld().getUID(), arena);
		return arena;
	}

	/**
	 * Unregisters the given group, removing its arenas too - their config file
	 * will also be deleted
	 *
	 * @param group
	 */
	public void unregisterGroup(final ArenaGroup group) {
		groups.removeItem(group);
	}

	/**
	 * Registers the arena groups and their arenas from arenagroups/ folder
	 */
	public void registerGroups() {
		LagCatcher.start("groups");

		arenas.clear();
		arenasByWorld.clear();
		groups.loadItems();

		for (final File file : FileUtil.getFiles("arenas", "yml")) {
			final String name = FileUtil.getFileName(file);

			final YamlConfig config = YamlConfig.fromFile(file);
			final ArenaGroup group = findGroup(config.getString("Group"));

			try {
				final Arena arena = new Arena(name, group);
				arenas.put(name, arena);
				arenasByWorld.put(arena.getWorld().getUID(), arena);

			} catch (final ArenaWorldNotFoundException e) {
				Common.warning("Couldn't find the world " + e.getWorldName() + " for arena " + name + ", arena will not be loaded");

			} catch (Throwable t) {
				Common.error(t, "Failed to load arena " + name + " from file " + file.getAbsolutePath());
			}
		}

		LagCatcher.end("groups", 0, "Registered " + Common.plural(groups.getItems().size(), "group") +
				" (" + Common.plural(getArenas().size(), "arena") + ") in {time}ms!");
	}
}
