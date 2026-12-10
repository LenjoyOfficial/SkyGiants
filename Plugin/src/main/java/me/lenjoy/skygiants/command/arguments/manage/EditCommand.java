package me.lenjoy.skygiants.command.arguments.manage;

import java.util.ArrayList;
import java.util.List;

import me.lenjoy.skygiants.command.ArenaSubCommand;
import me.lenjoy.skygiants.menu.GroupEditorMenu;
import me.lenjoy.skygiants.model.ArenaJoinMode;
import me.lenjoy.skygiants.model.ArenaRegistry;
import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaGroup;
import me.lenjoy.skygiants.settings.Messages;
import org.bukkit.entity.Player;

public final class EditCommand extends ArenaSubCommand {
	public EditCommand() {
		super("edit", "skygiants.admin", "Starts editing an arena.", "[name]");
	}

	@Override
	protected void onCommand() {
		checkConsole();

		final Player player = getPlayer();
		final SGPlayer cache = SGPlayer.getCache(player);
		Arena arena = cache.getArena();

		checkBoolean(args.length > 0 || (arena != null && arena.getState() == Arena.ArenaState.EDITING), Messages.Commands.Errors.NOT_EDITING);

		if (args.length > 0) {
			arena = ArenaRegistry.findArena(args[0]);

			if (arena == null) {
				final ArenaGroup group = findGroup(0);

				new GroupEditorMenu(null, group).displayTo(player);
				return;
			}

			// Setup player for editing
			arena.joinPlayer(player, ArenaJoinMode.EDITING);

		} else
			// Player is already editing the arena
			arena.openEditorMenu(player);
	}

	@Override
	protected List<String> tabComplete() {
		final List<String> completions = new ArrayList<>();

		ArenaRegistry.getArenas().forEach(arena -> completions.add(arena.getName()));

		return completeLastWord(completions);
	}
}
