package me.lenjoy.skygiants.model.arena.countdown;

import me.lenjoy.skygiants.model.arena.Arena;
import org.mineacademy.fo.model.Countdown;

/**
 * A timer which counts down until the next beast spawning
 */
public final class ArenaBeastCountdown extends Countdown {
	private final Arena arena;

	public ArenaBeastCountdown(final Arena arena) {
		super(arena.getGroup().getTimeBetweenBeasts());

		this.arena = arena;
	}

	/**
	 * @see org.mineacademy.fo.model.Countdown#onTick()
	 */
	@Override
	protected void onTick() {
	}

	/**
	 * @see org.mineacademy.fo.model.Countdown#onEnd()
	 */
	@Override
	protected void onEnd() {
		arena.spawnBeast();
	}
}
