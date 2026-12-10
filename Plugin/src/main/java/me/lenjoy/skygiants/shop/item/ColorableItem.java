package me.lenjoy.skygiants.shop.item;

import me.lenjoy.skygiants.model.SGTeam;
import me.lenjoy.skygiants.model.arena.ArenaPlayer;
import me.lenjoy.skygiants.model.arena.ArenaTeam;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.collection.StrictMap;
import org.mineacademy.fo.menu.model.ItemCreator;

import lombok.NonNull;

/**
 * A colorable item (such as wool), that is displayed in the player's team color in the shop
 */
public class ColorableItem extends ShopItem {

	private final StrictMap<String, ItemStack> teamItems = new StrictMap<>();

	/**
	 * Creates a new colorable item and tries to cache the colored materials for each team
	 *
	 * @param name
	 * @param item if the item's type is not colorable, it will be cached for each team
	 * @param cost
	 */
	public ColorableItem(final String name, final ItemStack item, final int cost) {
		super(name, item, cost);

		for (final SGTeam team : SGTeam.getTeams())
			teamItems.put(team.getName(), ItemCreator
					.of(item)
					.color(team.getColor())
					.make());
	}

	/**
	 * Colors the item with the player's team color, if they have a team
	 *
	 * @param player
	 * @return the colored item
	 */
	@Override
	protected ItemStack modifyItem(final @NonNull ArenaPlayer player) {
		final ArenaTeam team = player.getAssignedTeam();

		return team != null ? teamItems.get(team.getTeam().getName()).clone() : itemToGive.clone();
	}
}
