package me.lenjoy.skygiants;

import me.lenjoy.skygiants.beast.Beast;
import me.lenjoy.skygiants.comp.Compatibility;
import me.lenjoy.skygiants.model.Arena;
import me.lenjoy.skygiants.model.ArenaRegistry;
import me.lenjoy.skygiants.model.ArenaTeam;
import me.lenjoy.skygiants.model.WorldManager;
import me.lenjoy.skygiants.model.ore.Ore;
import me.lenjoy.skygiants.shop.ShopManager;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.MinecraftVersion;
import org.mineacademy.fo.model.Variable;
import org.mineacademy.fo.plugin.SimplePlugin;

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
	 * Automatically perform loading ONCE before the plugin starts.
	 */
	@Override
	protected void onPluginLoad() {
		Common.setLogPrefix("[" + SimplePlugin.getNamed() + "]");

		worldManager = WorldManager.getImplementation();
		compatibility = Compatibility.getImplementation();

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
		ArenaTeam.registerTeams();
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
		return MinecraftVersion.V.v26_2;
	}

	/**
	 * @see SimplePlugin#getFoundedYear()
	 */
	@Override
	public int getFoundedYear() {
		return 2022;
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
