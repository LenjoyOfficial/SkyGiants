package me.lenjoy.skygiants.tool;

import me.lenjoy.skygiants.settings.Settings;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;

import lombok.Getter;

public final class SpectatorToolOptions extends SpectatorTool {

	@Getter
	private static final SpectatorToolOptions instance = new SpectatorToolOptions();

	private SpectatorToolOptions() {
		super(Settings.Spectator.OPTIONS);
	}

	/**
	 * @see me.lenjoy.skygiants.tool.SpectatorTool#execute(org.bukkit.entity.Player, org.bukkit.event.player.PlayerInteractEvent)
	 */
	@Override
	protected void execute(final Player player, final PlayerInteractEvent event) {
	}
}
