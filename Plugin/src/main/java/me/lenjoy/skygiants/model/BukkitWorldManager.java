package me.lenjoy.skygiants.model;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.arena.Arena;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.FileUtil;
import org.mineacademy.fo.Valid;

public final class BukkitWorldManager extends WorldManager {

	/**
	 * @see me.lenjoy.skygiants.model.WorldManager#loadWorld(Arena, String)
	 */
	@Override
	public World loadWorld(final Arena arena, final String worldName) {
		checkState(arena);

		World world = Bukkit.getWorld(worldName);

		// Try to back up and load the world
		if (world == null) {
			world = Bukkit.createWorld(new WorldCreator(worldName));
		}

		// Couldn't find the world
		if (world == null)
			throw new ArenaWorldNotFoundException(worldName);

		if (!new File(SkyGiantsPlugin.getData(), "backup/" + arena.getName()).exists())
			backupWorld(arena, world);

		return world;
	}

	/**
	 * @see WorldManager#backupWorld(Arena, org.bukkit.World)
	 */
	@Override
	public void backupWorld(final Arena arena, final World world) {
		checkState(arena);

		final File destFolder = new File(SkyGiantsPlugin.getData(), "backup/" + arena.getName());

		try {
			world.save(true);
		} catch (final NoSuchMethodError e) {
			world.save();
		}

		final Path worldFolder = world.getWorldFolder().toPath();
		final Path destFolderPath = destFolder.toPath();

		try {
			FileUtil.deleteRecursivelly(destFolder);
			copyDirectory(worldFolder, destFolderPath);

		} catch (final IOException ex) {
			FileUtil.deleteRecursivelly(destFolder);
			Common.throwError(ex);
		}
	}

	/**
	 * @see me.lenjoy.skygiants.model.WorldManager#restoreWorld(Arena)
	 */
	@Override
	public World restoreWorld(final Arena arena) {
		checkState(arena);
		Valid.checkBoolean(arena.getAllPlayers().isEmpty(), "Arena " + arena.getName() + " has players in it");

		final World world = arena.getWorld();
		final String worldName = world.getName();

		final Path worldFolder = world.getWorldFolder().toPath();
		final Path destFolder = new File(SkyGiantsPlugin.getData(), "backup/" + arena.getName()).toPath();
		Valid.checkBoolean(Files.isDirectory(destFolder), "Backup for arena " + arena.getName() + " does not exist");

		// Don't save the world
		final boolean unloaded = Bukkit.unloadWorld(world, false);
		Valid.checkBoolean(unloaded, "Failed to unload world " + worldName);

		try {
			FileUtil.deleteRecursivelly(world.getWorldFolder());
			copyDirectory(destFolder, worldFolder);

		} catch (final IOException ex) {
			Common.throwError(ex);
		}

		return Bukkit.createWorld(new WorldCreator(worldName));
	}

	private void copyDirectory(final Path source, final Path target) throws IOException {
		Files.walkFileTree(source, new SimpleFileVisitor<Path>() {
			@Override
			public FileVisitResult preVisitDirectory(final Path dir, final BasicFileAttributes attrs) throws IOException {
				Files.createDirectories(target.resolve(source.relativize(dir)));
				return FileVisitResult.CONTINUE;
			}

			@Override
			public FileVisitResult visitFile(final Path file, final BasicFileAttributes attrs) throws IOException {
				if (file.getFileName().toString().equals("session.lock"))
					return FileVisitResult.CONTINUE;

				Files.copy(file, target.resolve(source.relativize(file)), StandardCopyOption.REPLACE_EXISTING);
				return FileVisitResult.CONTINUE;
			}
		});
	}

	/*
	 * Checks if the arena is being edited, is waiting or ending
	 */
	private void checkState(final Arena arena) {
		Valid.checkBoolean(arena.isBeingEdited() || arena.isWaiting() || arena.isStarting() || arena.isEnding(), "Arena " + arena.getName() + " must be in WAITING or ENDING state, got: " + arena.getState());
	}
}
