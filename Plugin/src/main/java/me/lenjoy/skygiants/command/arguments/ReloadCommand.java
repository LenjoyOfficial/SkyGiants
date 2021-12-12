package me.lenjoy.skygiants.command.arguments;

import java.util.Arrays;
import java.util.List;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.ArenaRegistry;
import me.lenjoy.skygiants.model.ArenaTeam;
import me.lenjoy.skygiants.settings.Settings;
import me.lenjoy.skygiants.shop.ShopManager;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.FileUtil;
import org.mineacademy.fo.command.SimpleSubCommand;
import org.mineacademy.fo.settings.SimpleLocalization;
import org.mineacademy.fo.settings.SimpleSettings;
import org.mineacademy.fo.settings.YamlConfig;
import org.mineacademy.fo.settings.YamlStaticConfig;

public final class ReloadCommand extends SimpleSubCommand {

	public ReloadCommand() {
		super("reload|rl");

		setPermission("skygiants.admin");
		setDescription("Reloads the configuration.");
		setUsage("[type]");
	}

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
					YamlConfig.unregisterLoadedFile(FileUtil.getFile("settings.yml"));
					YamlConfig.unregisterLoadedFile(FileUtil.getFile("localization/messages_" + Settings.LOCALE_PREFIX + ".yml"));
					YamlConfig.unregisterLoadedFile(FileUtil.getFile("menus.yml"));

					SimpleSettings.resetSettingsCall();
					SimpleLocalization.resetLocalizationCall();

					YamlStaticConfig.load(SkyGiantsPlugin.getInstance().getSettings());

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

	@Override
	protected List<String> tabComplete() {
		return completeLastWord(Arrays.asList("all", "config", "configuration", "arenas", "teams", "shopCategories"));
	}
}
