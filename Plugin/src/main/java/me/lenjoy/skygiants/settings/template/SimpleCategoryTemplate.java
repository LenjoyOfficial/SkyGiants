package me.lenjoy.skygiants.settings.template;

import java.util.Collections;
import java.util.List;

import me.lenjoy.skygiants.model.ArenaPlayer;
import me.lenjoy.skygiants.shop.item.ShopItem;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.collection.SerializedMap;
import org.mineacademy.fo.menu.model.InventoryDrawer;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.model.Replacer;

/**
 * The template for shop category menus that let players buy items from them
 */
public final class SimpleCategoryTemplate extends CategoryTemplate {

	private ItemCreator previousPageItem;
	private ItemCreator nextPageItem;

	public SimpleCategoryTemplate(final SerializedMap map) {
		super(map);

		if (map.containsKey("PreviousPageItem"))
			previousPageItem = map.getItemCreator("PreviousPageItem");

		if (map.containsKey("NextPageItem"))
			nextPageItem = map.getItemCreator("NextPageItem");
	}

	/**
	 * Puts the converted shop items into the drawer
	 *
	 * @param drawer
	 * @param currentPageItems
	 */
	public void fillItems(final InventoryDrawer drawer, final ArenaPlayer cache, final List<ShopItem> currentPageItems) {
		final List<ItemStack> converted = Common.convert(currentPageItems, item -> item.convertToItem(cache, false));

		fillInventory(drawer, 'I', converted);
	}

	/**
	 * Adds the page turn buttons into the drawer, if the player can turn to the corresponding page
	 *
	 * @param drawer
	 * @param currentPage the page the player is currently viewing, starting from 1
	 * @param pages
	 */
	public void addPreviousNextButtons(final InventoryDrawer drawer, final int currentPage, final int pages) {
		if (currentPage > 1)
			fillInventory(drawer, 'P', Collections.singletonList(previousPageItem
					.replaceVariables(
							line -> Replacer.replaceArray(line,
									"page", currentPage - 1))
					.makeMenuTool()));

		if (pages > 0 && currentPage < pages)
			fillInventory(drawer, 'N', Collections.singletonList(nextPageItem
					.replaceVariables(
							line -> Replacer.replaceArray(line,
									"page", currentPage + 1))
					.makeMenuTool()));
	}
}
