package me.lenjoy.skygiants.shop;

import java.util.List;

import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.settings.Settings;
import me.lenjoy.skygiants.shop.item.ShopItem;
import me.lenjoy.skygiants.shop.menu.CategoriesMenu;
import me.lenjoy.skygiants.shop.menu.CategoryMenu;
import me.lenjoy.skygiants.shop.menu.QuickBuyMenu;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.ItemUtil;
import org.mineacademy.fo.debug.LagCatcher;
import org.mineacademy.fo.exception.FoException;
import org.mineacademy.fo.settings.ConfigItems;

import lombok.Getter;
import lombok.Setter;

public final class ShopManager {

	/**
	 * The registered categories
	 */
	private static final ConfigItems<ShopCategory> categories = ConfigItems.fromFolder("shopcategories", ShopCategory.class);

	// -------------------------------------------------------------------------------
	// Shop data
	// -------------------------------------------------------------------------------

	/**
	 * The current viewer
	 */
	@Getter
	private final SGPlayer viewer;

	/**
	 * The currently viewed category by the player
	 */
	@Getter
	@Setter
	private CategoryMenu viewedCategory = null;

	/**
	 * Creates new shop manager for player
	 *
	 * @param player
	 */
	public ShopManager(final SGPlayer player) {
		this.viewer = player;
	}

	/**
	 * Opens the shop in three ways to the player:
	 *
	 * <li>If {@link Settings.Shop#REMEMBER_LAST_CATEGORY} is enabled, it will open the
	 * last viewed category to the player</li>
	 * <li>But if {@link Settings.Shop#SEPARATE_CATEGORY_LIST} is disabled, it will open
	 * the quick buy menu</li>
	 * <li>Else it will open the category menu from where the player can choose a category</li>
	 */
	public void openShop() {
		final Player player = viewer.getPlayer();

		if (!Settings.Shop.SEPARATE_CATEGORY_LIST)
			if (Settings.Shop.REMEMBER_LAST_CATEGORY && viewedCategory != null)
				// If remember last viewed category, open that to the player
				viewedCategory.displayTo(player, false);
			else
				// Else open the quick buy menu as the default shop menu
				new QuickBuyMenu(player, null).displayTo(player, false);

		else
			// Open the category list if categories are in a separate menu
			new CategoriesMenu().displayTo(player);
	}

	// -------------------------------------------------------------------------------
	// Accessing/registering categories
	// -------------------------------------------------------------------------------

	/**
	 * Gets the shop category whose icon is similar to the given item (their material match)
	 *
	 * @param item
	 * @return
	 */
	public static ShopCategory findCategory(final ItemStack item) {
		for (final ShopCategory category : getCategories())
			if (ItemUtil.isSimilar(item, category.getCategoryItem()))
				return category;

		return null;
	}

	/**
	 * Finds the category that contains the given ShopItem
	 *
	 * @param item
	 * @return the category, throws an exception if none of the categories contain it
	 */
	public static ShopCategory findCategory(final ShopItem item) {
		for (final ShopCategory category : getCategories())
			if (category.findShopItem(item.getName()) != null)
				return category;

		throw new FoException("None of the shop categories contain the item " + item);
	}

	/**
	 * Finds the category with the given name
	 *
	 * @param name
	 * @return the category, or null if not found
	 */
	public static ShopCategory findCategory(final String name) {
		for (final ShopCategory category : getCategories())
			if (category.getName().equals(name))
				return category;

		return null;
	}

	/**
	 * Gets the registered shop categories
	 *
	 * @return
	 */
	public static List<ShopCategory> getCategories() {
		return categories.getItems();
	}

	/**
	 * Registers shop categories from the shopcategories/ folder
	 */
	public static void registerCategories() {
		LagCatcher.start("categories");

		categories.loadItems();

		LagCatcher.end("categories", 0, "Registered " + Common.pluralIes(categories.getItems().size(), "category") + " in {time}ms!");
	}
}
