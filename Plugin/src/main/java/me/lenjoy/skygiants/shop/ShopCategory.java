package me.lenjoy.skygiants.shop;

import java.util.ArrayList;
import java.util.List;

import me.lenjoy.skygiants.model.ArenaPlayer;
import me.lenjoy.skygiants.settings.Menus;
import me.lenjoy.skygiants.shop.item.ColorableItem;
import me.lenjoy.skygiants.shop.item.ShopItem;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.ItemUtil;
import org.mineacademy.fo.collection.SerializedMap;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.model.Replacer;
import org.mineacademy.fo.settings.YamlConfig;

import lombok.Getter;

/**
 * A shop category that contains shop items and has an icon
 */
public class ShopCategory extends YamlConfig {

	@Getter
	private ItemStack categoryItem;
	@Getter
	private final List<ShopItem> items = new ArrayList<>();

	/**
	 * Creates a new category from the given name
	 *
	 * @param name
	 */
	private ShopCategory(final String name) {
		loadConfiguration(NO_DEFAULT, "shopcategories/" + name + ".yml");
	}

	/**
	 * @see org.mineacademy.fo.settings.YamlConfig#onLoad()
	 */
	@Override
	protected void onLoad() {
		this.categoryItem = getItem("CategoryItem");
		this.items.clear();
		setPathPrefix("");

		final SerializedMap items = getMap("Items");

		for (final String name : items.keySet()) {
			setPathPrefix("Items." + name);

			final ItemStack item = getItemCreator("").unbreakable(true).make();
			final int cost = getInteger("Cost");

			ShopItem shopItem = new ShopItem(name, item, cost);

			if (getBoolean("Colorable", false))
				shopItem = new ColorableItem(name, item, cost);

			this.items.add(shopItem);
		}
	}

	/**
	 * Creates a clickable icon from this category for the player's shop
	 *
	 * @param player
	 * @return
	 */
	public ItemStack convertToItem(final ArenaPlayer player, final ShopCategory currentCategory) {
		// Don't modify the original builder
		final ItemCreator builder = Menus.Shop.Category.CATEGORY_ITEM.copy()
				.item(categoryItem)
				.hideTags(true);

		if (this.equals(currentCategory))
			builder.clearLore().lore(Menus.Shop.Category.LORE_WHEN_VIEWING);

		return builder
				.replaceVariables(
						line -> Replacer.replaceArray(line,
								"name", getName()))
				.make();
	}

	/**
	 * Attempts to find a shop item by its name, returns null if nothing found
	 *
	 * @param name
	 * @return
	 */
	public ShopItem findShopItem(final String name) {
		for (final ShopItem item : items)
			if (item.getName().equals(name))
				return item;

		return null;
	}

	@Override
	public boolean equals(final Object obj) {
		return obj instanceof ShopCategory && ItemUtil.isSimilar(((ShopCategory) obj).categoryItem, categoryItem);
	}
}
