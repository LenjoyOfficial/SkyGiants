package me.lenjoy.skygiants.model.animation;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.Arena;
import me.lenjoy.skygiants.model.ArenaAnimation;
import me.lenjoy.skygiants.model.ArenaPlayer;
import me.lenjoy.skygiants.settings.Messages;
import org.bukkit.entity.Player;
import org.mineacademy.fo.model.Replacer;
import org.mineacademy.fo.remain.Remain;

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

		final Arena arena = ArenaPlayer.getArena(viewer);

		return arena == null || arena.isEnding();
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
