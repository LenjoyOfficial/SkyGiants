package me.lenjoy.skygiants.tool;

import me.lenjoy.skygiants.model.ArenaJoinMode;
import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.model.arena.Arena;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.mineacademy.fo.menu.model.ItemCreator;

public abstract class SpectatorTool extends ArenaTool {

	protected SpectatorTool(final ItemCreator item) {
		super(item);
	}

	/**
	 * Checks if the player is spectating an arena
	 *
	 * @param event
	 */
	@Override
	protected final void onBlockClick(final PlayerInteractEvent event) {
		final Player player = event.getPlayer();
		final Arena arena = SGPlayer.getArena(player);

		if (arena == null || arena.getIngameData(player).getMode() != ArenaJoinMode.SPECTATING || !(event.getAction() == Action.RIGHT_CLICK_BLOCK || event.getAction() == Action.RIGHT_CLICK_AIR))
			return;

		execute(player, event);
	}

	/**
	 * Called only if the player is spectating an arena
	 *
	 * @param player same as event.getPlayer()
	 * @param event
	 */
	protected abstract void execute(Player player, PlayerInteractEvent event);
}
