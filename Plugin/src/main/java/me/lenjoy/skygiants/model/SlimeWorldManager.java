package me.lenjoy.skygiants.model;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import com.grinderwolf.swm.api.SlimePlugin;
import com.grinderwolf.swm.api.loaders.SlimeLoader;
import com.grinderwolf.swm.api.world.SlimeWorld;
import com.grinderwolf.swm.api.world.properties.SlimeProperties;
import com.grinderwolf.swm.api.world.properties.SlimePropertyMap;
import me.lenjoy.skygiants.SkyGiantsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.Valid;

public final class SlimeWorldManager implements WorldManager {

	private final SlimePlugin plugin = (SlimePlugin) Bukkit.getPluginManager().getPlugin("SlimeWorldManager");

	/**
	 * @see me.lenjoy.skygiants.model.WorldManager#loadWorld(Arena, String)
	 */
	@Override
	public World loadWorld(final Arena arena, final String worldName) {
		checkState(arena);

		final World world = Bukkit.getWorld(worldName);

		if (world != null)
			return world;

		final SlimeLoader loader = plugin.getLoader("file");
		final SlimeWorld slimeWorld;

		// Import the world
		if (!new File(Bukkit.getWorldContainer(), "slime_worlds/" + worldName + ".slime").exists())
			try {
				plugin.importWorld(new File(Bukkit.getWorldContainer(), worldName), worldName, loader);

			} catch (final Throwable t) {
				Common.error(t, "Error while converting world " + worldName + " into a SlimeWorld");

				throw new ArenaWorldNotFoundException(worldName);
			}

		// Load the world into SlimeWorldManager
		try {
			final SlimePropertyMap properties = new SlimePropertyMap();

			properties.setBoolean(SlimeProperties.ALLOW_ANIMALS, true);
			properties.setBoolean(SlimeProperties.ALLOW_MONSTERS, true);
			properties.setString(SlimeProperties.DIFFICULTY, "hard");
			slimeWorld = plugin.loadWorld(loader, "Evergreen", true, properties);

		} catch (final Throwable t) {
			Common.error(t, "Error while loading world " + worldName + " for arena " + arena.getName());

			throw new ArenaWorldNotFoundException(worldName);
		}

		World newWorld = Bukkit.getWorld(worldName);

		if (newWorld == null) {
			// Load the world into Bukkit
			plugin.generateWorld(slimeWorld);

			newWorld = Bukkit.getWorld(worldName);
		}

		// Backup the slime world file
		backupWorld(arena, newWorld);

		return newWorld;
	}

	/**
	 * @see me.lenjoy.skygiants.model.WorldManager#backupWorld(Arena, org.bukkit.World)
	 */
	@Override
	public void backupWorld(final Arena arena, final World world) {
		checkState(arena);

		final String worldName = world.getName();
		final File worldFile = new File(Bukkit.getWorldContainer(), "slime_worlds/" + worldName + ".slime");
		final File backupFile = new File(SkyGiantsPlugin.getData(), "backup/" + worldName + ".slime");

		backupFile.getParentFile().mkdirs();

		try {
			Files.copy(worldFile.toPath(), backupFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

		} catch (final IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * @see me.lenjoy.skygiants.model.WorldManager#restoreWorld(Arena)
	 */
	@Override
	public World restoreWorld(final Arena arena) {
		checkState(arena);
		Valid.checkBoolean(arena.getAllPlayers().size() == 0, "Arena " + arena.getName() + " has players in it");

		final World world = arena.getWorld();
		final String worldName = world.getName();

		final SlimeLoader loader = plugin.getLoader("file");

		// Don't save the world
		Bukkit.unloadWorld(world, false);

		// Copy the backed up world back
		final File worldFile = new File(Bukkit.getWorldContainer(), "slime_worlds/" + worldName + ".slime");
		final File backupFile = new File(SkyGiantsPlugin.getData(), "backup/" + worldName + ".slime");

		try {
			Files.copy(backupFile.toPath(), worldFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

		} catch (final Throwable t) {
			Common.error(t, "Error while restoring backed up world " + worldName);
		}

		// Load the world into SlimeWorldManager
		final SlimeWorld newWorld;

		try {
			final SlimePropertyMap properties = new SlimePropertyMap();

			properties.setBoolean(SlimeProperties.ALLOW_ANIMALS, true);
			properties.setBoolean(SlimeProperties.ALLOW_MONSTERS, true);
			properties.setString(SlimeProperties.DIFFICULTY, "hard");
			newWorld = plugin.loadWorld(loader, worldName, true, properties);

		} catch (final Throwable t) {
			Common.error(t, "Error while reloading world " + worldName);

			return null;
		}

		// Load the world into Bukkit
		plugin.generateWorld(newWorld);

		return Bukkit.getWorld(worldName);
	}

	/*
	 * Checks if the arena is being edited, is waiting or ending
	 */
	private void checkState(final Arena arena) {
		Valid.checkBoolean(arena.isBeingEdited() || arena.isWaiting() || arena.isEnding(), "Arena " + arena.getName() + " must be in WAITING or ENDING state, got: " + arena.getState());
	}
}
