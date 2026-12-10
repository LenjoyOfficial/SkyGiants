package me.lenjoy.skygiants.model.arena.countdown;

import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.settings.Messages;
import me.lenjoy.skygiants.settings.Settings;
import org.mineacademy.fo.model.Countdown;

/**
 * A timer in the lobby which counts down until the game starts, and
 * will be cancelled if too many players leave before
 */
public final class ArenaStartCountdown extends Countdown {
	private final Arena arena;

	public ArenaStartCountdown(final Arena arena, final boolean fullLobby) {
		super(fullLobby ? Settings.Lobby.FULL_LOBBY_COUNTDOWN : Settings.Lobby.COUNTDOWN_SECONDS);

		this.arena = arena;
	}

	/**
	 * Start counting down immediately
	 *
	 * @see org.mineacademy.fo.model.Countdown#onStart()
	 */
	@Override
	protected void onStart() {
		onTick();
	}

	/**
	 * @see org.mineacademy.fo.model.Countdown#onTick()
	 */
	@Override
	protected void onTick() {
		if (Messages.Lobby.TIMELEFT_RANGES.hasColor(getTimeLeft()))
			arena.broadcastCountdown();

		if (arena.isWaiting()) {
			arena.getScoreboard().updateRows(Arena.ArenaState.WAITING);
			arena.getScoreboard().updateScoreboards();

			cancel();
		}

		arena.getScoreboard().updateAllScoreboards();
	}

	/**
	 * @see org.mineacademy.fo.model.Countdown#onEnd()
	 */
	@Override
	protected void onEnd() {
		arena.startGame();
	}
}
