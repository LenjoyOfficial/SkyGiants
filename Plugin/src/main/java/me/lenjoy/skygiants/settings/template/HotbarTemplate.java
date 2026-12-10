package me.lenjoy.skygiants.settings.template;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.settings.Menus;
import me.lenjoy.skygiants.shop.ShopCategory;
import me.lenjoy.skygiants.shop.ShopManager;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.annotation.AutoRegister;
import org.mineacademy.fo.menu.model.InventoryDrawer;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.model.MenuTemplate;
import org.mineacademy.fo.model.Replacer;
import org.mineacademy.fo.remain.CompMaterial;

import lombok.Getter;

/**
 * The template for hotbar manager menus
 */
@AutoRegister
public final class HotbarTemplate extends MenuTemplate {

	@Getter
	private static final HotbarTemplate instance = new HotbarTemplate();

	private List<ItemStack> items;
	private Map<Integer, ShopCategory> categories;

	private ItemStack separator;
	private ItemStack separatorWhenReplacing;

	private HotbarTemplate() {
		super("menus.yml", "Shop.Hotbar_Manager.Template");
	}

	/**
	 * @see MenuTemplate#onLoadTemplate()
	 */
	@Override
	protected void onLoadTemplate() {
		final List<Integer> patternSlots = getSlots('P');
		this.items = new ArrayList<>(patternSlots.size());
		this.categories = new HashMap<>();

		final List<ShopCategory> categories = ShopManager.getCategories();
		final Iterator<ShopCategory> iterator = categories.iterator();
		final List<String> patterns = getStringList("Patterns");
		final char[] pattern = patterns.get(categories.size()).toCharArray();

		int i = 0;

		for (final char c : pattern) {
			if (c == 'C' && iterator.hasNext()) {
				final ShopCategory category = iterator.next();
				this.categories.put(patternSlots.get(i), category);

				this.items.add(Menus.Shop.HotbarManager.CATEGORY_ITEM.copy()
						.item(category.getCategoryItem())
						.replaceVariables(
								line -> Replacer.replaceArray(line,
										"name", category.getName()))
						.makeMenuTool());
			} else
				this.items.add(null);

			i++;
		}

		separator = getItem("Separator");
		separatorWhenReplacing = getItem("SeparatorWhenReplacing");
	}

	/**
	 * Fills the drawer with the categories, category slots, separators and reset button
	 *
	 * @param drawer
	 * @param player
	 * @param isReplacing
	 */
	public void fillDrawer(final InventoryDrawer drawer, final SGPlayer player, final boolean isReplacing) {
		addConstantItems(drawer);
		fillInventory(drawer, 'P', items);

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
			converted.add(isReplacing ? ItemCreator.of(CompMaterial.GRAY_DYE, "&eClick to put this category in this slot!").makeMenuTool() : null);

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

	public ShopCategory findCategoryBySlot(final int slot) {
		return categories.get(slot);
	}
}
