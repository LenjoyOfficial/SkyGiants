package me.lenjoy.skygiants.command.arguments.game;

import java.util.ArrayList;
import java.util.List;

import me.lenjoy.skygiants.command.ArenaSubCommand;
import me.lenjoy.skygiants.model.ArenaJoinMode;
import me.lenjoy.skygiants.model.ArenaRegistry;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.settings.Messages;
import org.bukkit.entity.Player;
import org.mineacademy.fo.model.Replacer;

public final class SpectateCommand extends ArenaSubCommand {
	public SpectateCommand() {
		super("spectate|sp", "skygiants.spectate", "Spectates a running game.", "<name>");

		setMinArguments(1);
	}

	@Override
	protected void onCommand() {
		checkNotInArena();

		final Player player = getPlayer();
		final Arena arena = findArena(0);

		tell(Replacer.replaceArray(Messages.Commands.SPECTATING_ARENA,
				"arena", arena.getName()));

		arena.joinPlayer(player, ArenaJoinMode.SPECTATING);
	}

	@Override
	protected List<String> tabComplete() {
		final List<String> completions = new ArrayList<>();

		if (args.length == 1) {
			for (final Arena arena : ArenaRegistry.getArenas())
				if (arena.hasStarted())
					completions.add(arena.getName());
		}

		return completeLastWord(completions);
	}
}
