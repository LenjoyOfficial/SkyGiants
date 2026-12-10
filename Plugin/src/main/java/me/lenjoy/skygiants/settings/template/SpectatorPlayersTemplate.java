package me.lenjoy.skygiants.settings.template;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaPlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.annotation.AutoRegister;
import org.mineacademy.fo.menu.model.InventoryDrawer;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.model.MenuTemplate;
import org.mineacademy.fo.model.Replacer;
import org.mineacademy.fo.remain.Remain;

import lombok.Getter;

/**
 * The template for menus that list the alive players of a game for the spectators
 */
@AutoRegister
public final class SpectatorPlayersTemplate extends MenuTemplate {

	@Getter
	private static final SpectatorPlayersTemplate instance = new SpectatorPlayersTemplate();

	private ItemCreator previousPageItem;
	private ItemCreator nextPageItem;

	private ItemCreator playerItem;

	private SpectatorPlayersTemplate() {
		super("menus.yml", "Spectator.Players.Template");
	}

	@Override
	protected void onLoadTemplate() {
		previousPageItem = getItemCreator("Previous_Page_Item");
		nextPageItem = getItemCreator("Next_Page_Item");

		playerItem = getItemCreator("Player_Item");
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
	public void fillItems(final InventoryDrawer drawer, final Player player, final int currentPage, final Map<Integer, List<ArenaPlayer>> playerPages) {
		final SGPlayer cache = SGPlayer.getCache(player);
		final Arena arena = cache.getArena();
		final List<ItemStack> converted = new ArrayList<>();

		// Make the items for the players
		for (final ArenaPlayer alivePlayer : playerPages.get(currentPage - 1)) {
			final Player other = alivePlayer.getPlayer().getPlayer();
			converted.add(playerItem
					.replaceVariables(
							line -> arena.getBroadcaster().replaceVariables(other,
									Replacer.replaceArray(line,
											"health", Remain.getHealth(other),
											"food", other.getFoodLevel())))
					.skullOwner(other.getName())
					.makeMenuTool());
		}

		fillInventory(drawer, 'I', converted);

		// Put in the page turn buttons if the player can go in their associated direction
		if (currentPage > 1)
			fillInventory(drawer, 'P', Collections.singletonList(previousPageItem
					.replaceVariables(
							line -> Replacer.replaceArray(line,
									"page", currentPage - 1))
					.makeMenuTool()));

		if (!playerPages.isEmpty() && currentPage < playerPages.size())
			fillInventory(drawer, 'N', Collections.singletonList(nextPageItem
					.replaceVariables(
							line -> Replacer.replaceArray(line,
									"page", currentPage + 1))
					.makeMenuTool()));
	}
}
