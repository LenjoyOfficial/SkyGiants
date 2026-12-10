package me.lenjoy.skygiants.model.arena.countdown;

import me.lenjoy.skygiants.model.arena.Arena;
import org.mineacademy.fo.model.Countdown;

/**
 * A timer in warmup state which counts down until the fight begins
 */
public final class ArenaWarmupCountdown extends Countdown {
	private final Arena arena;

	public ArenaWarmupCountdown(final Arena arena) {
		super(arena.getGroup().getWarmupLength());

		this.arena = arena;
	}

	/**
	 * Tick the arena when the countdown starts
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
		arena.beginFight();
	}
}
