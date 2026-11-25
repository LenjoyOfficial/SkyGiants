package me.lenjoy.skygiants.shop.menu;

import java.util.ArrayList;
import java.util.List;

import me.lenjoy.skygiants.model.ArenaPlayer;
import me.lenjoy.skygiants.settings.Menus;
import me.lenjoy.skygiants.settings.template.QuickBuyTemplate;
import me.lenjoy.skygiants.shop.ShopCategory;
import me.lenjoy.skygiants.shop.ShopManager;
import me.lenjoy.skygiants.shop.item.ShopItem;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.menu.model.InventoryDrawer;

/**
 * Quick Buy is a special category where players can store the most important/used
 * shop items to quickly buy them.
 * <p>
 * They can add a new item by shift clicking on it in its category.
 */
public final class QuickBuyMenu extends CategoryMenu {
	private final QuickBuyTemplate template;

	public QuickBuyMenu(final Player viewer, final CategoriesMenu parent) {
		super(viewer, null, parent);

		this.template = QuickBuyTemplate.getInstance();

		setTitle(Menus.Shop.QuickBuy.INVENTORY_TITLE);
		setSize(template.getInventorySize());
	}

	/**
	 * @see CategoryMenu#onCategoryDisplay(org.mineacademy.fo.menu.model.InventoryDrawer)
	 */
	@Override
	protected void onCategoryDisplay(final InventoryDrawer drawer) {
		final ArenaPlayer cache = ArenaPlayer.getCache(viewer);

		template.fillItems(drawer, cache);
	}

	/**
	 * @see CategoryMenu#compileHotbar(org.mineacademy.fo.menu.model.InventoryDrawer)
	 */
	@Override
	protected void compileHotbar(final InventoryDrawer drawer) {
		final ArenaPlayer cache = ArenaPlayer.getCache(viewer);
		final ShopManager manager = cache.getShop();

		final List<ItemStack> items = new ArrayList<>();

		for (final ShopCategory category : ShopManager.getCategories())
			items.add(category.convertToItem(cache, null));

		template.fillCategories(drawer, items);
		template.fillSeparators(drawer, manager);
	}

	/**
	 * Attempts to buy the item to the player, or on shift click removes the clicked quick buy item
	 */
	@Override
	protected void onClick(final Player player, final int slot, final ClickType click, final ItemStack cursor, final ItemStack clicked) {
		final ArenaPlayer cache = ArenaPlayer.getCache(player);
		final List<Integer> slots = template.getSlots('I');

		// Player clicked on a shop item
		if (slots.contains(slot)) {
			final int index = slots.indexOf(slot);
			final ShopItem clickedItem = cache.getQuickBuyItems()[index];

			if (clickedItem != null) {
				if (click.isShiftClick()) {
					// Remove the item if player shift clicked it
					cache.updateQuickBuyItem(index, null);

					restartMenu();

				} else
					// For other clicks just buy the item
					attemptToBuy(clickedItem, player, cache);
			}

		} else if (template.getSlots('H').contains(slot))
			// Player clicked the hotbar menu icon
			new HotbarMenu(player, this).displayTo(player, false);
	}

	@Override
	protected void onMenuClose(final Player player, final Inventory inventory) {
		final ArenaPlayer cache = ArenaPlayer.getCache(player);
		cache.save();
	}

	/**
	 * @see CategoryMenu#getTemplate()
	 */
	@Override
	public QuickBuyTemplate getTemplate() {
		return template;
	}

	/**
	 * @see org.mineacademy.fo.menu.Menu#getReturnButtonPosition()
	 */
	@Override
	protected int getReturnButtonPosition() {
		final List<Integer> slots = template.getSlots('B');

		return slots.size() > 0 ? slots.get(0) : super.getReturnButtonPosition();
	}
}
