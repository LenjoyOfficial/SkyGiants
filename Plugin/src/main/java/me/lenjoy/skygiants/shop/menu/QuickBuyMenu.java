package me.lenjoy.skygiants.shop.menu;

import java.util.ArrayList;
import java.util.List;

import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.model.arena.ArenaPlayer;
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
		final ArenaPlayer ingameData = SGPlayer.getIngameData(viewer);

		if (ingameData != null)
			template.fillItems(drawer, ingameData);
	}

	/**
	 * @see CategoryMenu#compileHotbar(org.mineacademy.fo.menu.model.InventoryDrawer)
	 */
	@Override
	protected void compileHotbar(final InventoryDrawer drawer) {
		final ArenaPlayer ingameData = SGPlayer.getIngameData(viewer);
		if (ingameData == null)
			return;

		final ShopManager manager = ingameData.getShopManager();

		final List<ItemStack> items = new ArrayList<>();

		for (final ShopCategory category : ShopManager.getCategories())
			items.add(category.convertToItem(ingameData, null));

		template.fillCategories(drawer, items);
		template.fillSeparators(drawer, manager);
	}

	/**
	 * Attempts to buy the item to the player, or on shift click removes the clicked quick buy item
	 */
	@Override
	protected void onClick(final Player player, final int slot, final ClickType click, final ItemStack cursor, final ItemStack clicked) {
		final ArenaPlayer ingameData = SGPlayer.getIngameData(viewer);
		if (ingameData == null)
			return;

		final List<Integer> slots = template.getSlots('I');

		// Player clicked on a shop item
		if (slots.contains(slot)) {
			final int index = slots.indexOf(slot);
			final ShopItem clickedItem = ingameData.getPlayer().getQuickBuyItems()[index];

			if (clickedItem != null) {
				if (click.isShiftClick()) {
					// Remove the item if player shift clicked it
					ingameData.getPlayer().updateQuickBuyItem(index, null);

					restartMenu();

				} else
					// For other clicks just buy the item
					attemptToBuy(clickedItem, player, ingameData);
			}

		} else if (template.getSlots('H').contains(slot))
			// Player clicked the hotbar menu icon
			new HotbarMenu(player, this).displayTo(player, false);
	}

	@Override
	protected void onMenuClose(final Player player, final Inventory inventory) {
		final SGPlayer cache = SGPlayer.getCache(player);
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

		return !slots.isEmpty() ? slots.get(0) : super.getReturnButtonPosition();
	}

	@Override
	public boolean isAllowShift(final int slot) {
		return template.getSlots('I').contains(slot);
	}
}
