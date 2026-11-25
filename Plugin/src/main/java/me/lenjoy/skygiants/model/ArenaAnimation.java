package me.lenjoy.skygiants.model;

import java.util.List;

import org.bukkit.entity.Player;
import org.mineacademy.fo.model.Replacer;
import org.mineacademy.fo.remain.Remain;
import org.mineacademy.fo.settings.model.SimpleAnimation;

/**
 * An animation for players in an arena
 */
public abstract class ArenaAnimation extends SimpleAnimation {

	/**
	 * The player who is viewing this animation
	 */
	private final Player viewer;

	protected ArenaAnimation(final Player viewer, final String name, final List<String> frames, final boolean runOnce, final int startDelay) {
		super(name, frames, runOnce, startDelay);

		this.viewer = viewer;
	}

	/**
	 * Returns the viewer of this animation
	 *
	 * @return
	 */
	protected final Player getViewer() {
		return viewer;
	}

	/**
	 * Sends the current frame as title and subtitle to the specified player.
	 *
	 * @param player the player to send the title to
	 */
	protected final void sendCurrentFrameTitle(final Player player) {
		final String[] split = Replacer.replaceArray(currentFrame.getValue(),
				"player", viewer.getName()).split("\\|");

		final String title = split[0];
		final String subtitle = split.length > 1 ? split[1] : "";

		Remain.sendTitle(player, 0, 20, 20, title, subtitle);
	}
}
