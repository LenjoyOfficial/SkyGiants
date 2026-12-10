package me.lenjoy.skygiants.settings.template;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import me.lenjoy.skygiants.settings.Menus;
import me.lenjoy.skygiants.shop.ShopCategory;
import me.lenjoy.skygiants.shop.ShopManager;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.annotation.AutoRegister;
import org.mineacademy.fo.menu.model.InventoryDrawer;
import org.mineacademy.fo.model.MenuTemplate;
import org.mineacademy.fo.model.Replacer;

import lombok.Getter;

/**
 * The template for the menu listing the categories to choose from
 */
@AutoRegister
public final class CategoriesTemplate extends MenuTemplate {

	@Getter
	private static final CategoriesTemplate instance = new CategoriesTemplate();

	private List<ItemStack> items;
	private Map<Integer, ShopCategory> categories;

	private CategoriesTemplate() {
		super("menus.yml", "Shop.Categories.Template");
	}

	/**
	 * @see MenuTemplate#onLoadTemplate()
	 */
	@Override
	protected void onLoadTemplate() {
		final List<Integer> patternSlots = getSlots('P');
		items = new ArrayList<>(patternSlots.size());
		categories = new HashMap<>();

		final Collection<ShopCategory> shopCategories = ShopManager.getCategories();
		final Iterator<ShopCategory> iterator = shopCategories.iterator();
		final int size = shopCategories.size();
		int i = 0;

		for (final String pattern : getStringList("Pattern")) {
			final int patternCategories = StringUtils.countMatches(pattern, "C");

			if (patternCategories == size) {
				for (final char c : pattern.toCharArray()) {
					if (c == 'C' && iterator.hasNext()) {
						final ShopCategory category = iterator.next();

						categories.put(patternSlots.get(i), category);
						items.add(Menus.Shop.Categories.CATEGORY_ITEM.copy()
								.item(category.getCategoryItem())
								.replaceVariables(
										line -> Replacer.replaceArray(line,
												"name", category.getName()))
								.makeMenuTool());
					} else
						items.add(null);

					i++;
				}

				break;
			}
		}
	}

	/**
	 * Fills the drawer with the quick buy and category items
	 *
	 * @param drawer
	 */
	public void fillItems(final InventoryDrawer drawer) {
		addConstantItems(drawer);

		addConstantItem(drawer, 'Q');
		fillInventory(drawer, 'P', items);
	}

	public ShopCategory findCategoryBySlot(int slot) {
		return categories.get(slot);
	}
}
