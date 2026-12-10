package me.lenjoy.skygiants.command.arguments.manage;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import me.lenjoy.skygiants.command.ArenaSubCommand;
import me.lenjoy.skygiants.model.ArenaJoinMode;
import me.lenjoy.skygiants.model.ArenaRegistry;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaGroup;
import me.lenjoy.skygiants.settings.Messages;
import org.bukkit.entity.Player;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.model.Replacer;

public final class CreateArenaCommand extends ArenaSubCommand {
	public CreateArenaCommand() {
		super("createArena|ca", "skygiants.admin", "Creates a new arena for a group.", "<name> <group>");

		setMinArguments(2);
		setCooldown(1, TimeUnit.MINUTES);
		setCooldownMessage("&cWait {duration} seconds before creating another arena!");
	}

	@Override
	protected void onCommand() {
		checkNotInArena();
		checkArenaNotLoaded(0);

		final Player player = getPlayer();
		final ArenaGroup group = findGroup(1);
		final Arena arena = new Arena(args[0], group);

		arena.joinPlayer(player, ArenaJoinMode.EDITING);

		tellSuccess(Replacer.replaceArray(Messages.Commands.ARENA_CREATED,
				"arena", arena.getName()));
	}

	@Override
	protected List<String> tabComplete() {
		final List<String> completions = new ArrayList<>();

		if (args.length > 1)
			completions.addAll(Common.convert(ArenaRegistry.getGroups(), ArenaGroup::getName));

		return completeLastWord(completions);
	}
}
