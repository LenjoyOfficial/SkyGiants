package me.lenjoy.skygiants.model;

import java.util.List;
import java.util.Map;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.util.Constants;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.MinecraftVersion;
import org.mineacademy.fo.ReflectionUtil;
import org.mineacademy.fo.remain.Remain;

/**
 * An interface for managing arena worlds
 */
public abstract class WorldManager {

	// The implementation class for the current server version
	private static final Class<? extends WorldManager> WORLD_MANAGER_CLASS;

	static {
		Class<? extends WorldManager> clazz;

		if (Bukkit.getPluginManager().getPlugin("SlimeWorldPlugin") != null || Bukkit.getPluginManager().getPlugin("SlimeWorldManager") != null)
			try {
				String nmsPackage = Remain.getNmsVersion();
				if (MinecraftVersion.atLeast(MinecraftVersion.V.v1_21))
					for (final Map.Entry<List<String>, String> entry : Constants.CompVersions.NMS_VERSION_TO_PACKAGE.entrySet()) {
						if (entry.getKey().contains(MinecraftVersion.getFullVersion())) {
							nmsPackage = entry.getValue();
							break;
						}
					}

				clazz = ReflectionUtil.lookupClass("me.lenjoy.skygiants.comp." + nmsPackage + "." + "SlimeWorldManagerImpl");

			} catch (final Exception e) {
				Common.error(e, "This server version (" + Bukkit.getVersion() + ") won't be compatible with some of the features!");
				Bukkit.getPluginManager().disablePlugin(SkyGiantsPlugin.getInstance());

				clazz = null;
			}
		else
			clazz = BukkitWorldManager.class;

		WORLD_MANAGER_CLASS = clazz;
	}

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

	/**
	 * Return an instance of the implementation class, called on plugin start
	 *
	 * @deprecated internal use only, use {@link SkyGiantsPlugin#getWorldManager()}
	 */
	public static WorldManager getImplementation() {
		return ReflectionUtil.instantiate(WORLD_MANAGER_CLASS);
	}
}
