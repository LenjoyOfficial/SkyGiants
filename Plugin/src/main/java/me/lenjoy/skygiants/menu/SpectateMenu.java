package me.lenjoy.skygiants.menu;

import java.util.List;
import java.util.Map;

import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaPlayer;
import me.lenjoy.skygiants.settings.Menus;
import me.lenjoy.skygiants.settings.Settings;
import me.lenjoy.skygiants.settings.template.SpectatorPlayersTemplate;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.menu.Menu;
import org.mineacademy.fo.menu.model.InventoryDrawer;
import org.mineacademy.fo.remain.CompMaterial;

public final class SpectateMenu extends Menu {
	private final SpectatorPlayersTemplate template;
	private final Map<Integer, List<ArenaPlayer>> playerPages;

	private int currentPage = 0;

	public SpectateMenu(final Arena arena) {
		this.template = SpectatorPlayersTemplate.getInstance();

		setSize(template.getInventorySize());
		setTitle(Menus.Spectator.Players.INVENTORY_TITLE);

		this.playerPages = Common.fillPages(template.getSlots('I').size(), Common.convert(arena.getAlivePlayers(), arena::getIngameData));
	}

	@Override
	protected void onPreDisplay(final InventoryDrawer drawer) {
		template.fillItems(drawer, getViewer(), currentPage + 1, playerPages);
	}

	/**
	 * Teleports or makes the player start following the clicked player and
	 */
	@Override
	protected void onMenuClick(final Player player, final int slot, final InventoryAction action, final ClickType click, final ItemStack cursor, final ItemStack clicked, final boolean cancelled) {
		if (clicked == null || CompMaterial.isAir(clicked.getType()))
			return;

		final ArenaPlayer ingameData = SGPlayer.getIngameData(player);
		if (ingameData == null)
			return;

		// Changing between pages
		if (currentPage > 0 && isPreviousPageButtonSlot(slot)) {
			currentPage--;

			restartMenu();

		} else if (currentPage < playerPages.size() - 1 && isNextPageButtonSlot(slot)) {
			currentPage++;

			restartMenu();
		}

		// Handle player skull clicking
		final List<Integer> playerSlots = template.getSlots('I');

		// TODO real time player list updating
		if (playerSlots.contains(slot) && !playerPages.isEmpty()) {
			final ArenaPlayer clickedPlayer = playerPages.get(currentPage).get(playerSlots.indexOf(slot));
			if (clickedPlayer == null || clickedPlayer.isDead())
				return;

			if (click.isLeftClick()) {
				player.teleport(clickedPlayer.getPlayer().getPlayer());

			} else if (click.isRightClick() && Settings.Spectator.SPECTATOR_MODE_ENABLED)
				ingameData.spectatePlayer(clickedPlayer.getPlayer().getPlayer());

			player.closeInventory();
		}
	}

	/*
	 * Check if the given slot is the slot of the next page button
	 */
	private boolean isNextPageButtonSlot(final int slot) {
		final List<Integer> slots = template.getSlots('N');

		return !slots.isEmpty() && slots.get(0) == slot;
	}

	/*
	 * Check if the given slot is the slot of the previous page button
	 */
	private boolean isPreviousPageButtonSlot(final int slot) {
		final List<Integer> slots = template.getSlots('P');

		return !slots.isEmpty() && slots.get(0) == slot;
	}
}
