package me.lenjoy.skygiants;

import java.util.List;
import java.util.Map;

import me.lenjoy.skygiants.beast.Beast;
import me.lenjoy.skygiants.comp.Compatibility;
import me.lenjoy.skygiants.model.ArenaRegistry;
import me.lenjoy.skygiants.model.BukkitWorldManager;
import me.lenjoy.skygiants.model.SGTeam;
import me.lenjoy.skygiants.model.WorldManager;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.ore.Ore;
import me.lenjoy.skygiants.shop.ShopManager;
import me.lenjoy.skygiants.util.Constants;
import org.bukkit.Bukkit;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.MinecraftVersion;
import org.mineacademy.fo.ReflectionUtil;
import org.mineacademy.fo.model.Variable;
import org.mineacademy.fo.plugin.SimplePlugin;
import org.mineacademy.fo.remain.Remain;

import lombok.Getter;

public final class SkyGiantsPlugin extends SimplePlugin {

	/**
	 * The world manager for arenas
	 */
	@Getter
	private static WorldManager worldManager;

	/**
	 * A class for retaining compatibility between all the supported versions
	 */
	@Getter
	private static Compatibility compatibility;

	/**
	 * The NMS version of the server, used for the compatibility classes
	 */
	private static String NMS_VERSION;

	/**
	 * Automatically perform loading ONCE before the plugin starts.
	 */
	@Override
	protected void onPluginLoad() {
		Common.setLogPrefix("[" + SimplePlugin.getNamed() + "]");

		// Find NMS package version
		NMS_VERSION = Remain.getNmsVersion();

		if (MinecraftVersion.atLeast(MinecraftVersion.V.v1_21))
			for (final Map.Entry<List<String>, String> entry : Constants.CompVersions.NMS_VERSION_TO_PACKAGE.entrySet()) {
				if (entry.getKey().contains(Bukkit.getMinecraftVersion())) {
					NMS_VERSION = entry.getValue();
					break;
				}
			}

		try {
			// Compatibility class
			compatibility = ReflectionUtil.instantiate("me.lenjoy.skygiants.comp." + NMS_VERSION + "." + NMS_VERSION + "_Compatible");

			// World manager class
			for (final String name : Common.toList("SlimeWorldPlugin", "SlimeWorldManager", "ASPaperPlugin")) {
				if (Bukkit.getPluginManager().getPlugin(name) != null) {
					worldManager = ReflectionUtil.instantiate("me.lenjoy.skygiants.comp." + NMS_VERSION + "." + "SlimeWorldManagerImpl");
					break;
				}
			}

			if (worldManager == null)
				worldManager = new BukkitWorldManager();

		} catch (final Throwable t) {
			Common.error(t, "This server version (" + Bukkit.getVersion() + ") won't be compatible with some of the features!");
			Bukkit.getPluginManager().disablePlugin(SkyGiantsPlugin.getInstance());

			compatibility = null;
			worldManager = null;
		}

		// Register teams and shop categories before loading the configurations
		onPluginPreReload();
	}

	/**
	 * Automatically perform login ONCE when the plugin starts.
	 */
	@Override
	protected void onPluginStart() {
	}

	/**
	 * Automatically perform login each time before it is reloaded.
	 */
	@Override
	protected void onPluginPreReload() {
		// Reload teams and shop categories before loading the configurations
		SGTeam.registerTeams();
		ShopManager.registerCategories();
	}

	/**
	 * Automatically perform login each time the plugin is reloaded.
	 */
	@Override
	protected void onPluginReload() {
		for (final Arena arena : ArenaRegistry.getArenas())
			if (arena.isCompleted())
				arena.stopArena(true);

		Ore.reloadOres();
		Beast.reloadBeasts();
	}

	/**
	 * Automatically perform login when the plugin starts and each time it is reloaded.
	 */
	@Override
	protected void onReloadablesStart() {
		//
		// Add your own plugin parts to load automatically here
		//
		compatibility.registerCustomEntities();
		ArenaRegistry.registerGroups();

		// Register variables - PlaceholderAPI compatible
		Variable.loadVariables();
	}

	/**
	 * Automatically perform logout when the plugin stops.
	 */
	@Override
	protected void onPluginStop() {
		for (final Arena arena : ArenaRegistry.getArenas()) {
			arena.stopArena(true);
			arena.getScoreboard().unregisterTeams();
		}
	}

	/**
	 * @see SimplePlugin#getMinimumVersion()
	 */
	@Override
	public MinecraftVersion.V getMinimumVersion() {
		return MinecraftVersion.V.v1_8;
	}

	/**
	 * @see SimplePlugin#getMaximumVersion()
	 */
	@Override
	public MinecraftVersion.V getMaximumVersion() {
		return MinecraftVersion.V.v26_3;
	}

	/**
	 * @see SimplePlugin#getFoundedYear()
	 */
	@Override
	public int getFoundedYear() {
		return 2022;
	}

	public static String getNmsVersion() {
		return NMS_VERSION;
	}

	// -------------------------------------------------------------------------------
	// Static
	// -------------------------------------------------------------------------------

	/**
	 * Return the instance of this plugin, which simply refers to a static
	 * field already created for you in SimplePlugin but casts it to your
	 * specific plugin instance for your convenience.
	 *
	 * @return
	 */
	public static SkyGiantsPlugin getInstance() {
		return (SkyGiantsPlugin) SimplePlugin.getInstance();
	}
}
