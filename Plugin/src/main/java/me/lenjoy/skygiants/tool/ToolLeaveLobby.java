package me.lenjoy.skygiants.tool;

import me.lenjoy.skygiants.model.Arena;
import me.lenjoy.skygiants.model.ArenaPlayer;
import me.lenjoy.skygiants.settings.Messages;
import me.lenjoy.skygiants.settings.Settings;
import me.lenjoy.skygiants.util.Constants;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.remain.CompMetadata;

import lombok.Getter;

/**
 * A tool that leaves the player from an arena lobby
 */
public final class ToolLeaveLobby extends ArenaTool {

	@Getter
	private static final ToolLeaveLobby instance = new ToolLeaveLobby(Settings.Lobby.WAITING_TOOL);

	private ToolLeaveLobby(final ItemCreator item) {
		super(item);
	}

	/**
	 * @see org.mineacademy.fo.menu.tool.Tool#onBlockClick(org.bukkit.event.player.PlayerInteractEvent)
	 */
	@Override
	protected void onBlockClick(final PlayerInteractEvent event) {
		final Player player = event.getPlayer();
		final ArenaPlayer cache = ArenaPlayer.getCache(player);
		final Arena arena = cache.getArena();

		if (arena == null || !(arena.isWaiting() || arena.isStarting()))
			return;

		if (!Settings.Lobby.INSTANT_LEAVE_WITH_ITEM) {
			if (!CompMetadata.hasTempMetadata(player, Constants.Metadata.ARENA_LEAVING_TAG)) {
				CompMetadata.setTempMetadata(player, Constants.Metadata.ARENA_LEAVING_TAG, true);
				Common.tell(player, Messages.Lobby.LEAVE_WAITING);

				Common.runLater(20 * 3, () -> {
					if (CompMetadata.hasTempMetadata(player, Constants.Metadata.ARENA_LEAVING_TAG) && arena.equals(cache.getArena())) {
						CompMetadata.removeTempMetadata(player, Constants.Metadata.ARENA_LEAVING_TAG);

						arena.leavePlayer(player);
					}
				});

				return;
			}

			CompMetadata.removeTempMetadata(player, Constants.Metadata.ARENA_LEAVING_TAG);
			Common.tell(player, Messages.Lobby.CANCEL_WAITING);

		} else
			arena.leavePlayer(player);
	}
}
