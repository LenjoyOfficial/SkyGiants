package me.lenjoy.skygiants.tool;

import me.lenjoy.skygiants.menu.SpectateMenu;
import me.lenjoy.skygiants.model.ArenaPlayer;
import me.lenjoy.skygiants.settings.Settings;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.mineacademy.fo.menu.model.ItemCreator;

import lombok.Getter;

/**
 * A tool that opens the player menu to an arena spectator
 */
public final class SpectatorToolPlayerMenu extends SpectatorTool {

	@Getter
	private static final SpectatorToolPlayerMenu instance = new SpectatorToolPlayerMenu(Settings.Spectator.PLAYER_VIEWER);

	private SpectatorToolPlayerMenu(final ItemCreator item) {
		super(item);
	}

	/**
	 * @see me.lenjoy.skygiants.tool.SpectatorTool#execute(org.bukkit.entity.Player, org.bukkit.event.player.PlayerInteractEvent)
	 */
	@Override
	protected void execute(final Player player, final PlayerInteractEvent event) {
		new SpectateMenu(ArenaPlayer.getArena(player)).displayTo(player);
	}
}
