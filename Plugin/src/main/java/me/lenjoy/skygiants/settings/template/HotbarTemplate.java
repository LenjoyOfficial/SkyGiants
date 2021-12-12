package me.lenjoy.skygiants.settings.template;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import me.lenjoy.skygiants.model.ArenaPlayer;
import me.lenjoy.skygiants.settings.Menus;
import me.lenjoy.skygiants.shop.ShopCategory;
import me.lenjoy.skygiants.shop.ShopManager;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.collection.SerializedMap;
import org.mineacademy.fo.menu.model.InventoryDrawer;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.model.MenuTemplate;
import org.mineacademy.fo.model.Replacer;

/**
 * The template for hotbar manager menus
 */
public final class HotbarTemplate extends MenuTemplate {
	private final List<ItemStack> categories;

	private final ItemStack separator;
	private final ItemStack separatorWhenReplacing;

	public HotbarTemplate(final SerializedMap map) {
		super(map);

		categories = new ArrayList<>(getSlots('P').size());

		final List<String> patterns = map.getStringList("Patterns");
		final char[] pattern = patterns.get(ShopManager.getCategories().size()).toCharArray();

		int index = 0;

		for (final char c : pattern)
			if (c == 'C') {
				final ShopCategory category = ShopManager.getCategories().get(index++);

				categories.add(Menus.Shop.HotbarManager.CATEGORY_ITEM.copy()
						.item(category.getCategoryItem())
						.replaceVariables(
								line -> Replacer.replaceArray(line,
										"name", category.getName()))
						.makeMenuTool());
			} else
				categories.add(null);

		separator = map.getItem("Separator");
		separatorWhenReplacing = map.getItem("SeparatorWhenReplacing");
	}

	/**
	 * Fills the drawer with the categories, category slots, separators and reset button
	 *
	 * @param drawer
	 * @param player
	 * @param isReplacing
	 */
	public void fillDrawer(final InventoryDrawer drawer, final ArenaPlayer player, final boolean isReplacing) {
		addConstantItems(drawer);
		fillInventory(drawer, 'P', categories);

		// Separators
		if (hasSlots('S')) {
			final List<ItemStack> separators = new ArrayList<>();

			for (int i = 0; i < getSlots('S').size(); i++)
				separators.add(isReplacing ? separatorWhenReplacing : separator);

			fillInventory(drawer, 'S', separators);
		}

		// Category slots
		final ArrayList<ItemStack> converted = new ArrayList<>(9);

		for (int i = 0; i < 9; i++)
			converted.add(null);

		for (final Map.Entry<ShopCategory, List<Integer>> slots : player.getCategorySlots().entrySet()) {
			final ShopCategory category = slots.getKey();

			for (final int slot : slots.getValue()) {
				final ItemCreator builder = Menus.Shop.HotbarManager.CURRENT_ITEM.copy()
						.item(category.getCategoryItem());

				if (isReplacing)
					builder.clearLore().lore(Replacer.replaceArray(Menus.Shop.HotbarManager.CURRENT_LORE_REPLACING, "name", category.getName()));

				converted.set(slot, builder
						.replaceVariables(
								line -> Replacer.replaceArray(line,
										"name", category.getName()))
						.makeMenuTool());
			}
		}

		fillInventory(drawer, 'C', converted);

		// Reset button
		addConstantItem(drawer, 'R');
	}
}
