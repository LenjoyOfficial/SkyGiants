package me.lenjoy.skygiants.settings.template;

import java.util.Collections;
import java.util.List;

import me.lenjoy.skygiants.model.arena.ArenaPlayer;
import me.lenjoy.skygiants.shop.item.ShopItem;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.annotation.AutoRegister;
import org.mineacademy.fo.menu.model.InventoryDrawer;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.model.Replacer;

import lombok.Getter;

/**
 * The template for shop category menus that let players buy items from them
 */
@AutoRegister
public final class SimpleCategoryTemplate extends CategoryTemplate {

	@Getter
	private static final SimpleCategoryTemplate instance = new SimpleCategoryTemplate();

	private ItemCreator previousPageItem;
	private ItemCreator nextPageItem;

	private SimpleCategoryTemplate() {
		super("Shop.Shop_Category.Template");
	}

	@Override
	protected void onLoadTemplate() {
		super.onLoadTemplate();

		if (isSet("Previous_Page_Item"))
			previousPageItem = getItemCreator("Previous_Page_Item");

		if (isSet("Next_Page_Item"))
			nextPageItem = getItemCreator("Next_Page_Item");
	}

	/**
	 * Puts the converted shop items into the drawer
	 *
	 * @param drawer
	 * @param currentPageItems
	 */
	public void fillItems(final InventoryDrawer drawer, final ArenaPlayer player, final List<ShopItem> currentPageItems) {
		final List<ItemStack> converted = Common.convert(currentPageItems, item -> item.convertToItem(player, false));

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
