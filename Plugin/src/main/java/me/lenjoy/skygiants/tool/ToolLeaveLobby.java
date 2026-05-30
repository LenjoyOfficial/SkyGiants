package me.lenjoy.skygiants.tool;

import me.lenjoy.skygiants.model.Arena;
import me.lenjoy.skygiants.model.ArenaPlayer;
import me.lenjoy.skygiants.settings.Settings;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.menu.Menu;
import org.mineacademy.fo.menu.button.Button;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.remain.CompMaterial;

import lombok.Getter;

/**
 * A tool that leaves the player from an arena lobby
 */
public final class ToolLeaveLobby extends ArenaTool {

	@Getter
	private static final ToolLeaveLobby instance = new ToolLeaveLobby();

	private ToolLeaveLobby() {
		super(Settings.Lobby.WAITING_TOOL);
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
			new LeaveConfirmMenu(arena).displayTo(player);

		} else
			arena.leavePlayer(player);
	}

	private static class LeaveConfirmMenu extends Menu {

		private final Button confirmLeave;
		private final Button cancelLeave;

		private LeaveConfirmMenu(final Arena arena) {
			setTitle("Do you want to leave?");

			confirmLeave = Button.makeSimple(ItemCreator.of(CompMaterial.GREEN_WOOL, "&aConfirm Leave"), arena::leavePlayer);
			cancelLeave = Button.makeSimple(ItemCreator.of(CompMaterial.RED_WOOL, "&cStay in Lobby"), Player::closeInventory);
		}

		@Override
		public ItemStack getItemAt(final int slot) {
			if (slot == 9 + 3)
				return confirmLeave.getItem();

			if (slot == 9 + 5)
				return cancelLeave.getItem();

			return NO_ITEM;
		}
	}
}
