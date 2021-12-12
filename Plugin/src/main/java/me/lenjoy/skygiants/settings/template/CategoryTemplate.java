package me.lenjoy.skygiants.settings.template;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import me.lenjoy.skygiants.settings.Menus;
import me.lenjoy.skygiants.settings.Settings;
import me.lenjoy.skygiants.shop.ShopCategory;
import me.lenjoy.skygiants.shop.ShopManager;
import me.lenjoy.skygiants.shop.menu.CategoryMenu;
import me.lenjoy.skygiants.shop.menu.QuickBuyMenu;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.collection.SerializedMap;
import org.mineacademy.fo.menu.model.InventoryDrawer;
import org.mineacademy.fo.model.MenuTemplate;

public abstract class CategoryTemplate extends MenuTemplate {
	private final int quickBuySeparatorSlot;

	private boolean isQuickBuyBeforeCategories;

	private ItemStack separator;
	private ItemStack selectedSeparator;

	/**
	 * Creates a new template for a shop category
	 *
	 * @param map
	 */
	protected CategoryTemplate(final SerializedMap map) {
		super(map);

		quickBuySeparatorSlot = map.getMap("S").getInteger("QuickBuySeparator");

		if (!Settings.Shop.SEPARATE_CATEGORY_LIST) {
			this.isQuickBuyBeforeCategories = getSlots('Q').get(0) < getSlots('C').get(0);

			final SerializedMap separators = map.getMap("Separators");

			separator = separators.getItem("NotSelectedCategory");
			selectedSeparator = separators.getItem("SelectedCategory");
		}
	}

	/**
	 * Adds the quick buy category item and other category items into the drawer
	 *
	 * @param drawer
	 * @param categories the items of the categories (NOT including quick buy)
	 */
	public void fillCategories(final InventoryDrawer drawer, final List<ItemStack> categories) {
		fillInventory(drawer, 'Q', Collections.singletonList(Menus.Shop.QuickBuy.ITEM));
		fillInventory(drawer, 'C', categories);
	}

	/**
	 * Fills the drawer with items that separate the category items and the categories
	 *
	 * @param drawer
	 * @param manager
	 */
	public void fillSeparators(final InventoryDrawer drawer, final ShopManager manager) {
		final List<ShopCategory> categories = ShopManager.getCategories();
		final CategoryMenu viewed = manager.getViewedCategory();
		final List<Integer> slots = getSlots('S');

		final List<ItemStack> separators = new ArrayList<>();

		for (int i = 0; i < slots.size(); i++)
			if (viewed instanceof QuickBuyMenu && slots.get(i) == quickBuySeparatorSlot)
				separators.add(selectedSeparator);

			else if (i < (isQuickBuyBeforeCategories ? categories.size() + 1 : categories.size()) && i >= (isQuickBuyBeforeCategories ? 1 : 0) &&
					categories.get(isQuickBuyBeforeCategories ? i - 1 : i).equals(viewed.getCategory()))
				separators.add(selectedSeparator);

			else
				separators.add(separator);

		fillInventory(drawer, 'S', separators);
	}
}
