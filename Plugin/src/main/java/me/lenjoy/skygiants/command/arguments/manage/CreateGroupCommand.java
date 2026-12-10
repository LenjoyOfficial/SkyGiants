package me.lenjoy.skygiants.command.arguments.manage;

import me.lenjoy.skygiants.command.ArenaSubCommand;
import me.lenjoy.skygiants.menu.GroupEditorMenu;
import me.lenjoy.skygiants.menu.GroupsMenu;
import me.lenjoy.skygiants.model.ArenaRegistry;
import me.lenjoy.skygiants.model.arena.ArenaGroup;
import me.lenjoy.skygiants.settings.Messages;
import org.mineacademy.fo.model.Replacer;

public final class CreateGroupCommand extends ArenaSubCommand {
	public CreateGroupCommand() {
		super("createGroup|cg", "skygiants.admin", "Creates a new arena group.", "<name>");

		setMinArguments(1);
	}

	@Override
	protected void onCommand() {
		checkNotInArena();
		checkGroupNotLoaded(0);

		final ArenaGroup group = ArenaRegistry.createAndRegisterGroup(args[0]);

		new GroupEditorMenu(new GroupsMenu(null, GroupsMenu.ViewMode.BROWSING), group).displayTo(getPlayer());

		tellSuccess(Replacer.replaceArray(Messages.Commands.GROUP_CREATED,
				"arena", group.getName()));
	}
}
