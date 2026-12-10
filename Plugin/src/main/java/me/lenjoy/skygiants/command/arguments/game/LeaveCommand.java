package me.lenjoy.skygiants.command.arguments.game;

import java.util.ArrayList;
import java.util.List;

import me.lenjoy.skygiants.command.ArenaSubCommand;
import me.lenjoy.skygiants.model.ArenaJoinMode;
import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaPlayer;
import me.lenjoy.skygiants.settings.Messages;
import org.bukkit.entity.Player;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.model.Replacer;
import org.mineacademy.fo.remain.Remain;

public final class LeaveCommand extends ArenaSubCommand {
	public LeaveCommand() {
		super("leave|l", "skygiants.play", "Leaves the currently playing/editing arena.", null);
	}

	@Override
	protected void onCommand() {
		checkInArena();

		final Player player = getPlayer();
		final Player target = hasPerm("skygiants.admin") && args.length > 0 ? findPlayer(args[0]) : player;

		final Arena arena = SGPlayer.getArena(player);
		if (arena == null)
			return;

		final ArenaPlayer ingameData = arena.getIngameData(player);
		final ArenaJoinMode mode = ingameData.getMode();

		// Don't kick other players out of their game
		if (player.getName().equals(target.getName()) || (mode != ArenaJoinMode.EDITING && !arena.hasStarted())) {
			arena.leavePlayer(target, false);

			if (player.getName().equals(target.getName()) && mode == ArenaJoinMode.EDITING)
				tell(Replacer.replaceArray(Messages.Commands.LEFT_EDITING,
						"arena", arena.getName()));
		}
	}

	@Override
	protected List<String> tabComplete() {
		final List<String> completions = new ArrayList<>();

		if (Valid.isInRange(args.length, 0, 1) && hasPerm("skygiants.admin"))
			for (final Player player : Remain.getOnlinePlayers()) {
				final Arena arena = SGPlayer.getArena(player);

				if (arena != null && (arena.isWaiting() || arena.isStarting()))
					completions.add(player.getName());
			}

		return completeLastWord(completions);
	}
}
