package me.lenjoy.skygiants.model;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.mineacademy.fo.Valid;

public final class BukkitWorldManager implements WorldManager {

	/**
	 * @see me.lenjoy.skygiants.model.WorldManager#loadWorld(Arena, String)
	 */
	@Override
	public World loadWorld(final Arena arena, final String worldName) {
		Valid.checkBoolean(arena.isEnding() || arena.isWaiting(), "Arena " + arena.getName() + " must be in WAITING or ENDING state, got: " + arena.getState());

		World world = Bukkit.getWorld(worldName);

		// Try to load the world
		if (world == null)
			world = Bukkit.createWorld(new WorldCreator(worldName));

		// Couldn't find the world
		if (world == null)
			throw new ArenaWorldNotFoundException(worldName);

		backupWorld(arena, world);

		return world;
	}

	/**
	 * @see WorldManager#backupWorld(Arena, org.bukkit.World)
	 */
	@Override
	public void backupWorld(final Arena arena, final World world) {
		Valid.checkBoolean(arena.isEnding() || arena.isWaiting(), "Arena " + arena.getName() + " must be in WAITING or ENDING state, got: " + arena.getState());

		final String worldName = world.getName();
		final File destFolder = new File(SkyGiantsPlugin.getData(), "backup/" + worldName);

		destFolder.mkdirs();

		final Path worldFolder = new File(Bukkit.getWorldContainer(), worldName).toPath();
		final Path destFolderPath = destFolder.toPath();

		try {
			Files.walk(worldFolder).forEach(path -> {
				final Path destPath = destFolderPath.resolve(worldFolder.relativize(path));

				try {
					Files.copy(path, destPath, StandardCopyOption.REPLACE_EXISTING);

				} catch (final IOException e) {
					e.printStackTrace();
				}
			});

		} catch (final Throwable t) {
			t.printStackTrace();
		}
	}

	/**
	 * @see me.lenjoy.skygiants.model.WorldManager#restoreWorld(Arena)
	 */
	@Override
	public World restoreWorld(final Arena arena) {
		Valid.checkBoolean(arena.isEnding() || arena.isWaiting(), "Arena " + arena.getName() + " must be in WAITING or ENDING state, got: " + arena.getState());
		Valid.checkBoolean(arena.getAllPlayers().size() == 0, "Arena " + arena.getName() + " has players in it");

		final World world = arena.getWorld();
		final String worldName = world.getName();

		// Don't save the world
		Bukkit.unloadWorld(world, false);

		final Path worldFolder = new File(Bukkit.getWorldContainer(), worldName).toPath();
		final Path destFolder = new File(SkyGiantsPlugin.getData(), "backup/" + worldName).toPath();

		try {
			Files.walk(destFolder).forEach(path -> {
				final Path worldPath = worldFolder.resolve(destFolder.relativize(path));

				try {
					Files.copy(path, worldPath, StandardCopyOption.REPLACE_EXISTING);

				} catch (final IOException e) {
					e.printStackTrace();
				}
			});

		} catch (final Throwable t) {
			t.printStackTrace();
		}

		return Bukkit.createWorld(new WorldCreator(worldName));
	}
}
