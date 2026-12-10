package me.lenjoy.skygiants.model.arena.animation;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.ArenaAnimation;
import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.settings.Messages;
import org.bukkit.entity.Player;
import org.mineacademy.fo.model.PacketScoreboard;

/**
 * The animation for the scoreboard title
 */
public final class ScoreboardTitleAnimation extends ArenaAnimation {
	private final PacketScoreboard board;

	/**
	 * Creates a new animation for the given scoreboard
	 *
	 * @param board
	 * @param player
	 */
	public ScoreboardTitleAnimation(final PacketScoreboard board, final Player player) {
		super(player, SkyGiantsPlugin.getNamed() + "_Scoreboard", Messages.Scoreboard.TITLE_ANIMATION, false, 20);

		this.board = board;
	}

	/**
	 * @see org.mineacademy.fo.settings.model.SimpleAnimation#canCancel()
	 */
	@Override
	public boolean canCancel() {
		final Player viewer = getViewer();
		final Arena arena = SGPlayer.getArena(viewer);

		if (!viewer.isOnline() || arena == null) {
			return true;
		}

		return arena.hasStarted();
	}

	/**
	 * @see org.mineacademy.fo.settings.model.SimpleAnimation#onNextFrame()
	 */
	@Override
	public void onNextFrame() {
		board.setTitleFor(getViewer(), currentFrame.getValue());
	}
}
