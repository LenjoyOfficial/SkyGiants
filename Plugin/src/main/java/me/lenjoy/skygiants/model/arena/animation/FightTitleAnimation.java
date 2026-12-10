package me.lenjoy.skygiants.model.arena.animation;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.ArenaAnimation;
import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.settings.Messages;
import org.bukkit.entity.Player;

public final class FightTitleAnimation extends ArenaAnimation {

	/**
	 * Creates a new animation which will play to the given player the fight animation
	 * when the warmup ends in a game.
	 *
	 * @param player
	 */
	public FightTitleAnimation(final Player player) {
		super(player, SkyGiantsPlugin.getNamed() + "_Fight", Messages.Ingame.Players.FIGHT_ANIMATION, true, 0);
	}

	/**
	 * @see org.mineacademy.fo.settings.model.SimpleAnimation#canCancel()
	 */
	@Override
	public boolean canCancel() {
		final Player viewer = getViewer();

		if (!viewer.isOnline())
			return true;

		final Arena arena = SGPlayer.getArena(viewer);

		return arena == null || arena.isEnding();
	}

	/**
	 * @see org.mineacademy.fo.settings.model.SimpleAnimation#onNextFrame()
	 */
	@Override
	public void onNextFrame() {
		sendCurrentFrameTitle(getViewer());
	}
}
