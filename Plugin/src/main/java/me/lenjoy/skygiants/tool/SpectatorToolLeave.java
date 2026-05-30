package me.lenjoy.skygiants.tool;

import me.lenjoy.skygiants.model.ArenaPlayer;
import me.lenjoy.skygiants.settings.Settings;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;

import lombok.Getter;

/**
 * A spectator tool that leaves the player from the spectated arena
 */
public final class SpectatorToolLeave extends SpectatorTool {

	@Getter
	private static final SpectatorToolLeave instance = new SpectatorToolLeave();

	private SpectatorToolLeave() {
		super(Settings.Spectator.LEAVE_GAME);
	}

	/**
	 * @see me.lenjoy.skygiants.tool.SpectatorTool#execute(org.bukkit.entity.Player, org.bukkit.event.player.PlayerInteractEvent)
	 */
	@Override
	protected void execute(final Player player, final PlayerInteractEvent event) {
		ArenaPlayer.getArena(player).leavePlayer(player);
	}
}
