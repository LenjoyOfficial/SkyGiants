package me.lenjoy.skygiants.model;

import java.util.List;

import org.bukkit.entity.Player;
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
}
