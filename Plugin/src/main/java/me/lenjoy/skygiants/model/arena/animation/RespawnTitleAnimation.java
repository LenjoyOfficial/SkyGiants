package me.lenjoy.skygiants.model.arena.animation;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.ArenaAnimation;
import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.settings.Messages;
import org.bukkit.entity.Player;

/**
 * A title animation that plays when a player respawns in a game
 */
public final class RespawnTitleAnimation extends ArenaAnimation {

	public RespawnTitleAnimation(final Player player) {
		super(player, SkyGiantsPlugin.getNamed() + "_Respawn", Messages.Ingame.Death.RESPAWN_ANIMATION, true, 0);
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
