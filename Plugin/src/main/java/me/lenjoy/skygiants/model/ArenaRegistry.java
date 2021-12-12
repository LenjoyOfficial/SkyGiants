package me.lenjoy.skygiants.model;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.bukkit.Location;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.FileUtil;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.debug.LagCatcher;
import org.mineacademy.fo.model.ConfigItems;
import org.mineacademy.fo.region.Region;
import org.mineacademy.fo.settings.SimpleYaml;

import lombok.experimental.UtilityClass;

@UtilityClass
public class ArenaRegistry {
	/**
	 * The registered arena groups
	 */
	private final ConfigItems<ArenaGroup> groups = ConfigItems.fromFolder("arena", "arenagroups", ArenaGroup.class);

	// --------------------------------------------------------------------------
	// Accessing groups and arenas
	// --------------------------------------------------------------------------

	/**
	 * Tries to find the arena group with the given name
	 *
	 * @param name
	 *
	 * @return the arena group, or null if nothing found
	 */
	public ArenaGroup findGroup(final String name) {
		return groups.findItem(name);
	}

	/**
	 * Tries to get the arena with the given name
	 *
	 * @param name
	 *
	 * @return the arena, or null if nothing found
	 */
	public Arena findArena(final String name) {
		for (final ArenaGroup group : getGroups())
			for (final Arena arena : group.getRegisteredArenas())
				if (arena.getName().equals(name))
					return arena;

		return null;
	}

	/**
	 * Returns this location's arena, or null if no arena is there
	 *
	 * @param location
	 *
	 * @return
	 */
	public Arena findArena(final Location location) {
		for (final Arena arena : ArenaRegistry.getArenas()) {
			final Region region = arena.getSettings().getArenaRegion();

			if (region != null && region.isWhole() && region.isWithin(location))
				return arena;
		}

		return null;
	}

	/**
	 * @return A copied list of the registered groups
	 */
	public List<ArenaGroup> getGroups() {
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
	 *
	 * @return the created group
	 */
	public ArenaGroup createAndRegisterGroup(final String name) {
		Valid.checkBoolean(!groups.isItemLoaded(name), "Group with name " + name + " already exists");

		return groups.loadOrCreateItem(name);
	}

	/**
	 * Unregisters the given group, removing its arenas too (only from memory,
	 * their config file won't be deleted)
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

		groups.loadItems();

		for (final File file : FileUtil.getFiles("arenas/", "yml")) {
			final String name = FileUtil.getFileName(file);

			final SimpleYaml config = FileUtil.loadConfigurationStrict(file);
			final ArenaGroup group = findGroup(config.getString("Group"));

			try {
				new Arena(name, group);

			} catch (final ArenaWorldNotFoundException e) {
				Common.warning("Couldn't find the world " + e.getWorldName() + " for arena " + name + ", arena will not be loaded");
			}
		}

		LagCatcher.end("groups", 0, "Registered " + Common.plural(groups.getItems().size(), "group") +
				" (" + Common.plural(getArenas().size(), "arena") + ") in {time}ms!");
	}
}
