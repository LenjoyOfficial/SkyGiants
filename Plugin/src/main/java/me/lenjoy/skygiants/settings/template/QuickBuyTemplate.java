package me.lenjoy.skygiants.settings.template;

import java.util.ArrayList;
import java.util.List;

import me.lenjoy.skygiants.model.ArenaPlayer;
import me.lenjoy.skygiants.shop.item.ShopItem;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.collection.SerializedMap;
import org.mineacademy.fo.menu.model.InventoryDrawer;

/**
 * The template for quick buy menus
 */
public final class QuickBuyTemplate extends CategoryTemplate {

	private final ItemStack notSetItem;

	public QuickBuyTemplate(final SerializedMap map) {
		super(map);

		notSetItem = map.getItem("NotSetItem");
	}

	/**
	 * Fills the drawer with the manager's quick buy items
	 *
	 * @param drawer
	 * @param player
	 */
	public void fillItems(final InventoryDrawer drawer, final ArenaPlayer player) {
		addConstantItems(drawer);

		final List<ItemStack> converted = new ArrayList<>();
		final ShopItem[] items = player.getQuickBuyItems();

		for (final ShopItem item : items)
			converted.add(item != null ? item.convertToItem(player, true) : notSetItem);

		fillInventory(drawer, 'I', converted);

		if (hasSlots('H'))
			addConstantItem(drawer, 'H');
	}
}