package me.lenjoy.skygiants;

import java.util.Arrays;
import java.util.List;

import me.lenjoy.skygiants.beast.Beast;
import me.lenjoy.skygiants.command.ArenaCommandGroup;
import me.lenjoy.skygiants.command.RecallCommand;
import me.lenjoy.skygiants.comp.Compatibility;
import me.lenjoy.skygiants.model.Arena;
import me.lenjoy.skygiants.model.ArenaListener;
import me.lenjoy.skygiants.model.ArenaPlayer;
import me.lenjoy.skygiants.model.ArenaRegistry;
import me.lenjoy.skygiants.model.ArenaTeam;
import me.lenjoy.skygiants.model.BukkitWorldManager;
import me.lenjoy.skygiants.model.SlimeWorldManager;
import me.lenjoy.skygiants.model.WorldManager;
import me.lenjoy.skygiants.ore.Ore;
import me.lenjoy.skygiants.settings.Menus;
import me.lenjoy.skygiants.settings.Messages;
import me.lenjoy.skygiants.settings.Settings;
import me.lenjoy.skygiants.settings.Sounds;
import me.lenjoy.skygiants.shop.ShopManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.MinecraftVersion;
import org.mineacademy.fo.command.SimpleCommand;
import org.mineacademy.fo.command.SimpleCommandGroup;
import org.mineacademy.fo.model.Variables;
import org.mineacademy.fo.plugin.SimplePlugin;
import org.mineacademy.fo.settings.YamlStaticConfig;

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
	 * Automatically registers the main command group
	 */
	@Getter
	private final SimpleCommandGroup mainCommand = new ArenaCommandGroup();

	/**
	 * Automatically perform loading ONCE before the plugin starts.
	 */
	@Override
	protected void onPluginLoad() {
		Common.ADD_TELL_PREFIX = true;
		Common.setLogPrefix("[" + SimplePlugin.getNamed() + "]");
		SimpleCommand.USE_MESSENGER = true;

		if (Bukkit.getPluginManager().getPlugin("SlimeWorldManager") != null)
			worldManager = new SlimeWorldManager();
		else
			worldManager = new BukkitWorldManager();

		compatibility = Compatibility.getImplementation();

		// Register teams and shop categories before loading the configurations
		onPluginPreReload();
	}

	/**
	 * Automatically perform login ONCE when the plugin starts.
	 */
	@Override
	protected void onPluginStart() {
		//
		// Add your own plugin parts to load automatically here
		//
		compatibility.registerCustomEntities();

		// Register variables - PlaceholderAPI compatible
		Variables.addVariable("playerGold", player -> ArenaPlayer.getCache((Player) player).getIngameStats().getGold() + "");

		Variables.addVariable("kills", player -> ArenaPlayer.getCache((Player) player).getIngameStats().getKills() + "");
		Variables.addVariable("finalKills", player -> ArenaPlayer.getCache((Player) player).getIngameStats().getFinalKills() + "");
		Variables.addVariable("giantKills", player -> ArenaPlayer.getCache((Player) player).getIngameStats().getGiantKills() + "");

		//
		// Add your own commands here
		//
		registerCommand(new RecallCommand());

		//
		// Add your own events ere
		//
		registerEvents(new ArenaListener());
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
			if ((arena.isWaiting() || arena.isBeingEdited()) && arena.isCompleted())
				arena.restoreWorld();

		Ore.reloadOres();
		Beast.reloadBeasts();
	}

	/**
	 * Automatically perform login when the plugin starts and each time it is reloaded.
	 */
	@Override
	protected void onReloadablesStart() {
		ArenaRegistry.registerGroups();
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
		return MinecraftVersion.V.v1_17;
	}

	/**
	 * @see SimplePlugin#getFoundedYear()
	 */
	@Override
	public int getFoundedYear() {
		return 2021;
	}

	/**
	 * @see SimplePlugin#enforeNewLine()
	 */
	@Override
	public boolean enforeNewLine() {
		return false;
	}

	/**
	 * @see SimplePlugin#getSettings()
	 */
	@Override
	public List<Class<? extends YamlStaticConfig>> getSettings() {
		return Arrays.asList(Settings.class, Messages.class, Menus.class, Sounds.class);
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
