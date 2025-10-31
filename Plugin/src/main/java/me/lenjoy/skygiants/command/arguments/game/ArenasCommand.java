package me.lenjoy.skygiants.command.arguments.game;

import me.lenjoy.skygiants.command.ArenaSubCommand;
import me.lenjoy.skygiants.menu.GroupsMenu;

public final class ArenasCommand extends ArenaSubCommand {
	public ArenasCommand() {
		super("arenas|as", "skygiants.play", "Shows the available arenas to play.", "[type]");
	}

	@Override
	protected void onCommand() {
		checkNotInArena();

		if (args.length == 0)
			new GroupsMenu(null, GroupsMenu.ViewMode.BROWSING).displayTo(getPlayer());
	}
}