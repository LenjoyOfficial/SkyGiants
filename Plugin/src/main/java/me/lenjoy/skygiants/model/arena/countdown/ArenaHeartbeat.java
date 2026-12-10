package me.lenjoy.skygiants.model.arena.countdown;

import me.lenjoy.skygiants.model.arena.Arena;
import org.mineacademy.fo.model.Countdown;

/**
 * A game's main heartbeat, that ticks the game and stops it when the time's run out
 */
public final class ArenaHeartbeat extends Countdown {
	private final Arena arena;

	public ArenaHeartbeat(final Arena arena) {
		super(arena.getGroup().getGameLength());

		this.arena = arena;
	}

	/**
	 * Tick the arena when the heartbeat starts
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
		arena.tickArena();
	}

	/**
	 * @see org.mineacademy.fo.model.Countdown#onEnd()
	 */
	@Override
	protected void onEnd() {
		arena.endGame(false);
	}
}
