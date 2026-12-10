package me.lenjoy.skygiants.command.arguments.game;

import java.util.ArrayList;
import java.util.List;

import me.lenjoy.skygiants.command.ArenaSubCommand;
import me.lenjoy.skygiants.model.ArenaJoinMode;
import me.lenjoy.skygiants.model.ArenaRegistry;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaGroup;
import org.bukkit.entity.Player;

public final class JoinCommand extends ArenaSubCommand {
	public JoinCommand() {
		super("join|j", "skygiants.play", "Joins to an existing arena.", "<arenaName>");

		setMinArguments(1);
	}

	@Override
	protected void onCommand() {
		checkNotInArena();

		final Player player = getPlayer();
		final Arena arena = findArena(0);

		arena.joinPlayer(player, ArenaJoinMode.PLAYING);
	}

	@Override
	protected List<String> tabComplete() {
		final List<String> completions = new ArrayList<>();

		if (args.length == 1) {
			for (final ArenaGroup group : ArenaRegistry.getGroups()) {
				completions.add(group.getName());

				for (final Arena arena : group.getAvailableArenas())
					completions.add(arena.getName());
			}
		}

		return completeLastWord(completions);
	}
}
