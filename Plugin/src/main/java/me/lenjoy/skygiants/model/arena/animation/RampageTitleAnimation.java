package me.lenjoy.skygiants.model.arena.animation;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.ArenaAnimation;
import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.settings.Messages;
import org.bukkit.entity.Player;

public final class RampageTitleAnimation extends ArenaAnimation {
	/**
	 * Creates a new animation that will play when the player becomes wanted
	 *
	 * @param player
	 */
	public RampageTitleAnimation(final Player player) {
		super(player, SkyGiantsPlugin.getNamed() + "_Rampage", Messages.Ingame.Players.RAMPAGE_ANIMATION, true, 0);
	}

	/**
	 * @see org.mineacademy.fo.settings.model.SimpleAnimation#canCancel()
	 */
	@Override
	public boolean canCancel() {
		final Player viewer = getViewer();

		return !viewer.isOnline() || SGPlayer.getArena(viewer) == null;
	}

	/**
	 * @see org.mineacademy.fo.settings.model.SimpleAnimation#onNextFrame()
	 */
	@Override
	public void onNextFrame() {
		sendCurrentFrameTitle(getViewer());
	}
}
