package me.lenjoy.skygiants.model.animation;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.ArenaAnimation;
import me.lenjoy.skygiants.model.ArenaPlayer;
import me.lenjoy.skygiants.settings.Messages;
import org.bukkit.entity.Player;
import org.mineacademy.fo.model.Replacer;
import org.mineacademy.fo.remain.Remain;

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

		return !viewer.isOnline() || ArenaPlayer.getArena(viewer) == null;
	}

	/**
	 * @see org.mineacademy.fo.settings.model.SimpleAnimation#onNextFrame()
	 */
	@Override
	public void onNextFrame() {
		final Player viewer = getViewer();

		final String[] split = Replacer.replaceArray(currentFrame.getValue(),
				"player", viewer.getName()).split("\\|");

		final String title = split[0];
		final String subtitle = split.length > 1 ? split[1] : "";

		Remain.sendTitle(viewer, 0, 20, 20, title, subtitle);
	}
}
