package me.lenjoy.skygiants.comp.v26_3;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Objects;

import com.infernalsuite.asp.api.AdvancedSlimePaperAPI;
import com.infernalsuite.asp.api.loaders.SlimeLoader;
import com.infernalsuite.asp.api.world.SlimeWorld;
import com.infernalsuite.asp.api.world.SlimeWorldInstance;
import com.infernalsuite.asp.api.world.properties.SlimeProperties;
import com.infernalsuite.asp.api.world.properties.SlimePropertyMap;
import com.infernalsuite.asp.loaders.file.FileLoader;
import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.ArenaWorldNotFoundException;
import me.lenjoy.skygiants.model.WorldManager;
import me.lenjoy.skygiants.model.arena.Arena;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.Valid;

public final class SlimeWorldManagerImpl extends WorldManager {

	private final AdvancedSlimePaperAPI api = AdvancedSlimePaperAPI.instance();

	/**
	 * @see WorldManager#loadWorld(Arena, String)
	 */
	@Override
	public World loadWorld(final Arena arena, final String worldName) {
		checkState(arena);

		final World world = Bukkit.getWorld(worldName);

		if (world != null)
			return world;

		final SlimeLoader loader = new FileLoader(new File("slime_worlds"));
		SlimeWorld slimeWorld = null;

		// Import the world
		if (!new File(Bukkit.getWorldContainer(), "slime_worlds/" + worldName + ".slime").exists())
			try {
				api.readVanillaWorld(resolveVanillaWorldDir(worldName), worldName, loader);

			} catch (final Throwable t) {
				Common.throwError(t, "Error while converting world " + worldName + " into a SlimeWorld");
			}

		// Load the world into SlimeWorldManager
		try {
			final SlimePropertyMap properties = new SlimePropertyMap();

			properties.setValue(SlimeProperties.ALLOW_ANIMALS, true);
			properties.setValue(SlimeProperties.ALLOW_MONSTERS, true);
			properties.setValue(SlimeProperties.DIFFICULTY, "hard");
			slimeWorld = api.readWorld(loader, worldName, false, properties);
			api.saveWorld(slimeWorld);

		} catch (final Throwable t) {
			Common.throwError(new ArenaWorldNotFoundException(worldName), "Error while loading world " + worldName + " for arena " + arena.getName());
		}

		World newWorld = Bukkit.getWorld(worldName);

		if (newWorld == null) {
			// Load the world into Bukkit
			try {
				final SlimeWorldInstance instance = api.loadWorld(slimeWorld, true);

				newWorld = instance.getBukkitWorld();

			} catch (final Throwable t) {
				Common.throwError(t, "Error while loading world " + worldName + " for arena " + arena.getName());
			}
		}

		// Backup the slime world file
		backupWorld(arena, newWorld);

		return newWorld;
	}

	/**
	 * @see WorldManager#backupWorld(Arena, World)
	 */
	@Override
	public void backupWorld(final Arena arena, final World world) {
		checkState(arena);

		final File worldFile = new File(Bukkit.getWorldContainer(), "slime_worlds/" + world.getName() + ".slime");
		final File backupFile = new File(SkyGiantsPlugin.getData(), "backup/" + world.getName() + ".slime");

		backupFile.getParentFile().mkdirs();

		try {
			api.saveWorld(api.getLoadedWorld(world.getName()));
			Files.copy(worldFile.toPath(), backupFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

		} catch (final IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * @see WorldManager#restoreWorld(Arena)
	 */
	@Override
	public World restoreWorld(final Arena arena) {
		checkState(arena);
		Valid.checkBoolean(arena.getAllPlayers().isEmpty(), "Arena " + arena.getName() + " has players in it");

		final World world = arena.getWorld();
		final String worldName = world.getName();

		final SlimeLoader loader = new FileLoader(new File("slime_worlds"));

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

			properties.setValue(SlimeProperties.ALLOW_ANIMALS, true);
			properties.setValue(SlimeProperties.ALLOW_MONSTERS, true);
			properties.setValue(SlimeProperties.DIFFICULTY, "hard");
			newWorld = api.readWorld(loader, worldName, false, properties);

		} catch (final Throwable t) {
			Common.error(t, "Error while reloading world " + worldName);

			return null;
		}

		// Load the world into Bukkit
		try {
			api.loadWorld(newWorld, true);

		} catch (final Throwable t) {
			Common.throwError(t, "Error while loading world " + worldName + " for arena " + arena.getName());
		}

		return Bukkit.getWorld(worldName);
	}

	/*
	 * Checks if the arena is being edited, is waiting or ending
	 */
	private void checkState(final Arena arena) {
		Valid.checkBoolean(arena.isBeingEdited() || arena.isWaiting() || arena.isEnding(), "Arena " + arena.getName() + " must be in WAITING or ENDING state, got: " + arena.getState());
	}

	private File resolveVanillaWorldDir(final String worldName) {
		final File worldFolder = new File(Bukkit.getWorldContainer(), worldName);
		if (worldFolder.exists() && worldFolder.isDirectory() && Arrays.asList(worldFolder.list()).contains("level.dat"))
			return worldFolder;

		final NamespacedKey key = worldName.contains(":") ? Objects.requireNonNull(NamespacedKey.fromString(worldName)) : new WorldCreator(worldName).key();
		final Path levelDir = Bukkit.getServer().getLevelDirectory();
		final Path dimDir = levelDir.resolve("dimensions").resolve(key.namespace()).resolve(key.getKey());
		if (Files.isDirectory(dimDir.resolve("region")))
			return dimDir.toFile();

		return Bukkit.getWorldContainer();
	}
}
