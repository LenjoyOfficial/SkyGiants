package me.lenjoy.skygiants.command.arguments;

import java.util.Arrays;
import java.util.List;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.beast.Beast;
import me.lenjoy.skygiants.model.ArenaRegistry;
import me.lenjoy.skygiants.model.ArenaTeam;
import me.lenjoy.skygiants.model.ore.Ore;
import me.lenjoy.skygiants.settings.ActionBar;
import me.lenjoy.skygiants.settings.Defaults;
import me.lenjoy.skygiants.settings.Menus;
import me.lenjoy.skygiants.settings.Messages;
import me.lenjoy.skygiants.settings.Settings;
import me.lenjoy.skygiants.settings.Sounds;
import me.lenjoy.skygiants.shop.ShopManager;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.command.SimpleSubCommand;
import org.mineacademy.fo.settings.SimpleLocalization;
import org.mineacademy.fo.settings.SimpleSettings;
import org.mineacademy.fo.settings.YamlStaticConfig;

public final class ReloadCommand extends SimpleSubCommand {

	public ReloadCommand() {
		super("reload|rl");

		setPermission("skygiants.admin");
		setDescription("Reloads the configuration.");
		setUsage("[type]");
	}

	/**
	 * @see org.mineacademy.fo.command.SimpleCommand#onCommand()
	 */
	@Override
	protected void onCommand() {
		final String reloadType = args.length > 0 ? args[0].toLowerCase() : "all";

		tellInfo("&aReloading...");

		try {
			switch (reloadType) {
				case "all":
					SkyGiantsPlugin.getInstance().reload();

					tellSuccess(SimpleLocalization.Commands.RELOAD_SUCCESS);
					break;

				case "configuration":
				case "config":
					Settings.resetSettingsCall();
					SimpleSettings.resetSettingsCall();
					SimpleLocalization.resetLocalizationCall();

					YamlStaticConfig.load(Settings.class);
					YamlStaticConfig.load(Messages.class);
					YamlStaticConfig.load(Menus.class);
					YamlStaticConfig.load(Sounds.class);

					Defaults.getInstance().reload();
					ActionBar.getInstance().reload();

					Ore.reloadOres();
					Beast.reloadBeasts();

					tellSuccess("&aSuccessfully reloaded the configurations!");

					break;

				case "arenas":
					ArenaRegistry.registerGroups();

					tellSuccess("&aSuccessfully reloaded the arenas!");
					break;

				case "teams":
					ArenaTeam.registerTeams();

					tellSuccess("&aSuccessfully reloaded the arena teams!");
					break;

				case "shopcategories":
					ShopManager.registerCategories();

					tellSuccess("&aSuccessfully reloaded the shop categories!");
					break;
			}

		} catch (final Throwable t) {
			tell(SimpleLocalization.Commands.RELOAD_FAIL.replace("{error}", Common.getOrDefault(t.getMessage(), "Unknown")));

			Common.error(t, "Error occured while trying to reload SkyGiants");
		}
	}

	/**
	 * @see org.mineacademy.fo.command.SimpleCommand#tabComplete()
	 */
	@Override
	protected List<String> tabComplete() {
		return completeLastWord(Arrays.asList("all", "config", "configuration", "arenas", "teams", "shopCategories"));
	}
}
