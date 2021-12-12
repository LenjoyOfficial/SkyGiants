package me.lenjoy.skygiants.settings.template;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import me.lenjoy.skygiants.model.Arena;
import me.lenjoy.skygiants.model.ArenaPlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.collection.SerializedMap;
import org.mineacademy.fo.menu.model.InventoryDrawer;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.model.MenuTemplate;
import org.mineacademy.fo.model.Replacer;
import org.mineacademy.fo.remain.Remain;

/**
 * The template for menus that list the alive players of a game for the spectators
 */
public final class SpectatorPlayersTemplate extends MenuTemplate {
	private final ItemCreator previousPageItem;
	private final ItemCreator nextPageItem;

	private final ItemCreator playerItem;

	public SpectatorPlayersTemplate(final SerializedMap map) {
		super(map);

		previousPageItem = map.getItemCreator("PreviousPageItem");
		nextPageItem = map.getItemCreator("NextPageItem");

		playerItem = map.getItemCreator("PlayerItem");
	}

	/**
	 * Gets the player's current game and fills the drawer with its alive players,
	 * and adds the page turn buttons
	 *
	 * @param drawer
	 * @param player
	 * @param currentPage the page the player is currently viewing, starting from 1
	 * @param playerPages
	 */
	public void fillItems(final InventoryDrawer drawer, final Player player, final int currentPage, final Map<Integer, List<Player>> playerPages) {
		final ArenaPlayer cache = ArenaPlayer.getCache(player);
		final Arena arena = cache.getArena();
		final List<ItemStack> converted = new ArrayList<>();

		// Make the items for the players
		for (final Player alivePlayer : playerPages.get(currentPage - 1))
			converted.add(playerItem.copy()
					.skullOwner(alivePlayer.getName())
					.replaceVariables(
							line -> arena.getBroadcaster().replaceVariables(alivePlayer,
									Replacer.replaceArray(line,
											"health", Remain.getHealth(alivePlayer),
											"food", alivePlayer.getFoodLevel())))
					.makeMenuTool());

		fillInventory(drawer, 'I', converted);

		// Put in the page turn buttons if the player can go in their associated direction
		if (currentPage > 1)
			fillInventory(drawer, 'P', Collections.singletonList(previousPageItem
					.replaceVariables(
							line -> Replacer.replaceArray(line,
									"page", currentPage - 1))
					.makeMenuTool()));

		if (playerPages.size() > 0 && currentPage < playerPages.size())
			fillInventory(drawer, 'N', Collections.singletonList(nextPageItem
					.replaceVariables(
							line -> Replacer.replaceArray(line,
									"page", currentPage + 1))
					.makeMenuTool()));
	}
}
