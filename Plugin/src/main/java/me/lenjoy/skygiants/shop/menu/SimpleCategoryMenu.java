package me.lenjoy.skygiants.shop.menu;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.model.arena.ArenaPlayer;
import me.lenjoy.skygiants.settings.Menus;
import me.lenjoy.skygiants.settings.template.SimpleCategoryTemplate;
import me.lenjoy.skygiants.shop.ShopCategory;
import me.lenjoy.skygiants.shop.ShopManager;
import me.lenjoy.skygiants.shop.item.ShopItem;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.menu.model.InventoryDrawer;
import org.mineacademy.fo.remain.CompMaterial;

/**
 * A basic shop category menu for offering shop items for the player to buy,
 * sorting the items into pages if there are too many
 */
public final class SimpleCategoryMenu extends CategoryMenu {

	private final SimpleCategoryTemplate template;

	private final Map<Integer, List<ShopItem>> pages;
	private int currentPage;

	/**
	 * Creates a shop category for a player's shop from the raw category
	 *
	 * @param category
	 */
	public SimpleCategoryMenu(final Player viewer, final ShopCategory category, final CategoriesMenu parent) {
		super(viewer, category, parent);

		template = SimpleCategoryTemplate.getInstance();

		setTitle(Menus.Shop.Category.INVENTORY_TITLE.replace("{name}", category.getName()));
		setSize(template.getInventorySize());

		this.pages = Common.fillPages(template.getSlots('I').size(), category.getItems());
	}

	/**
	 * @see CategoryMenu#onCategoryDisplay(org.mineacademy.fo.menu.model.InventoryDrawer)
	 */
	@Override
	protected void onCategoryDisplay(final InventoryDrawer drawer) {
		final ArenaPlayer ingameData = SGPlayer.getIngameData(viewer);

		template.fillItems(drawer, ingameData, pages.get(currentPage));
		template.addPreviousNextButtons(drawer, currentPage + 1, pages.size());
		template.addConstantItems(drawer);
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
			items.add(category.convertToItem(ingameData, this.category));

		template.fillCategories(drawer, items);
		template.fillSeparators(drawer, manager);
	}

	/**
	 * Handles clicking in the menu: tries to buy the clicked shop item to the player,
	 * or switches to the next/previous shop page
	 */
	@Override
	protected void onClick(final Player player, final int slot, final ClickType click, final ItemStack cursor, final ItemStack clicked) {
		if (clicked == null || CompMaterial.isAir(clicked.getType()))
			return;

		final ArenaPlayer ingameData = SGPlayer.getIngameData(player);
		if (ingameData == null)
			return;

		final List<Integer> slots = template.getSlots('I');

		// Change between pages
		if (currentPage > 0 && isPreviousPageButtonSlot(slot)) {
			currentPage--;

			restartMenu();

		} else if (currentPage < pages.size() - 1 && isNextPageButtonSlot(slot)) {
			currentPage++;

			restartMenu();
		}

		// Player clicked on a shop item
		if (slots.contains(slot)) {
			final List<ShopItem> currentItems = pages.get(currentPage);
			final int itemIndex = slots.indexOf(slot);

			if (currentItems.size() > itemIndex) {
				final ShopItem item = currentItems.get(itemIndex);

				if (!click.isShiftClick())
					attemptToBuy(item, player, ingameData);

				else if (!Arrays.asList(ingameData.getPlayer().getQuickBuyItems()).contains(item))
					new AddQuickBuyMenu(player, item, (CategoriesMenu) getParent()).displayTo(player, false);
			}
		}
	}

	/*
	 * Check if the given slot is the slot of the next page button
	 */
	private boolean isNextPageButtonSlot(final int slot) {
		final List<Integer> slots = template.getSlots('N');

		return !slots.isEmpty() && slots.get(0) == slot;
	}

	/*
	 * Check if the given slot is the slot of the previous page button
	 */
	private boolean isPreviousPageButtonSlot(final int slot) {
		final List<Integer> slots = template.getSlots('P');

		return !slots.isEmpty() && slots.get(0) == slot;
	}

	/**
	 * @see CategoryMenu#getTemplate()
	 */
	@Override
	public SimpleCategoryTemplate getTemplate() {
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
