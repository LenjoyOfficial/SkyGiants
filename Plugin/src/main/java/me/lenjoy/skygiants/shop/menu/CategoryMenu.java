package me.lenjoy.skygiants.shop.menu;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.comp.Compatibility;
import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.model.arena.ArenaPlayer;
import me.lenjoy.skygiants.settings.Messages;
import me.lenjoy.skygiants.settings.Settings;
import me.lenjoy.skygiants.settings.Sounds;
import me.lenjoy.skygiants.shop.ShopCategory;
import me.lenjoy.skygiants.shop.ShopManager;
import me.lenjoy.skygiants.shop.item.ShopItem;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.collection.expiringmap.ExpiringMap;
import org.mineacademy.fo.menu.Menu;
import org.mineacademy.fo.menu.model.InventoryDrawer;
import org.mineacademy.fo.model.MenuTemplate;
import org.mineacademy.fo.model.Replacer;

import lombok.Getter;

/**
 * A shop category for a shop menu that can be opened with a button and has items in it
 */
public abstract class CategoryMenu extends Menu {

	private static final Compatibility COMP = SkyGiantsPlugin.getCompatibility();

	private static final ExpiringMap<UUID, Boolean> buyCooldowns = ExpiringMap.builder().expiration(50, TimeUnit.MILLISECONDS).build();

	/**
	 * The shop category this menu is displaying
	 */
	@Getter
	protected final ShopCategory category;

	/**
	 * The player that is currently viewing this menu
	 */
	protected final Player viewer;

	/**
	 * Creates a new category menu from the given category and parent menu
	 *
	 * @param viewer
	 * @param category
	 * @param parent
	 */
	protected CategoryMenu(final Player viewer, final ShopCategory category, final CategoriesMenu parent) {
		super(parent);

		this.category = category;
		this.viewer = viewer;
	}

	/**
	 * Puts in the category buttons and separators if enabled
	 *
	 * @param drawer
	 */
	@Override
	protected final void onPreDisplay(final InventoryDrawer drawer) {
		final ArenaPlayer ingameData = SGPlayer.getIngameData(viewer);
		if (ingameData == null) {
			Common.log("&cUNEXPECTED: Player " + viewer.getName() + " has no ingame data when opening a shop menu");
			return;
		}

		ingameData.getShopManager().setViewedCategory(this);

		if (!Settings.Shop.SEPARATE_CATEGORY_LIST)
			compileHotbar(drawer);

		this.onCategoryDisplay(drawer);

		super.onPreDisplay(drawer);
	}

	/**
	 * Fills the drawer with the categories and the separators
	 *
	 * @param drawer
	 */
	protected abstract void compileHotbar(InventoryDrawer drawer);

	/**
	 * Called before this category is displayed to a player
	 *
	 * @param drawer
	 */
	protected abstract void onCategoryDisplay(InventoryDrawer drawer);

	/**
	 * Attempts to buy an item to this shop's owner
	 *
	 * @param item
	 */
	protected final void attemptToBuy(final ShopItem item, final Player player, final ArenaPlayer ingameData) {
		final int gold = ingameData.getGold();

		if (!buyCooldowns.containsKey(player.getUniqueId())) {
			if (gold >= item.getCost()) {
				// Give the item to the player and remove the cost from them
				item.give(player);
				ingameData.setGold(gold - item.getCost());

				Common.tellTimed(Messages.Shop.SUCCESS_DELAY, player, Replacer.replaceArray(Messages.Shop.SUCCESSFUL_BUY,
						"item", item.getName(),
						"amount", item.getItemToGive().getAmount()));

				COMP.playSound(player, Sounds.SHOP_BUY);

				restartMenu();

			} else {
				// Player doesn't have enough currency
				Common.tellTimed(Messages.Shop.NOT_ENOUGH_DELAY, player, Replacer.replaceArray(Messages.Shop.TOO_EXPENSIVE,
						"item", item.getName(),
						"amount", item.getItemToGive().getAmount()));

				COMP.playSound(player, Sounds.SHOP_TOO_EXPENSIVE);
			}

			buyCooldowns.put(player.getUniqueId(), true);
		}
	}

	/**
	 * @see org.mineacademy.fo.menu.Menu#onMenuClick(org.bukkit.entity.Player, int, org.bukkit.event.inventory.InventoryAction, org.bukkit.event.inventory.ClickType, org.bukkit.inventory.ItemStack, org.bukkit.inventory.ItemStack, boolean)
	 */
	@Override
	protected final void onMenuClick(final Player player, final int slot, final InventoryAction action, final ClickType click, final ItemStack cursor, final ItemStack clicked, final boolean cancelled) {
		// Check if the player clicked on another category
		final MenuTemplate template = getTemplate();
		final CategoriesMenu parent = getParent() != null ? (CategoriesMenu) getParent() : null;

		final List<ShopCategory> categories = ShopManager.getCategories();
		final List<Integer> slots = template.getSlots('C');
		final int i = slots.indexOf(slot);

		if (i > -1 && i < categories.size()) {
			final ShopCategory category = categories.get(i);

			// Only open another category if it's not this one
			if (!category.equals(this.category))
				new SimpleCategoryMenu(viewer, category, parent).displayTo(player, false);

		} else if (!Settings.Shop.SEPARATE_CATEGORY_LIST && template.getSlots('Q').get(0) == slot && !(this instanceof QuickBuyMenu))
			new QuickBuyMenu(player, parent).displayTo(player, false);

		// Let the subclasses handle other cases
		try {
			onClick(player, slot, click, cursor, clicked);

		} catch (final Throwable t) {
			Common.error(t, "Error occured while clicking in category menu " + this.getClass());
		}
	}

	/**
	 * Called when a player clicks an item in this menu
	 *
	 * @param player
	 * @param slot
	 * @param click
	 * @param cursor
	 * @param clicked
	 */
	protected void onClick(final Player player, final int slot, final ClickType click, final ItemStack cursor, final ItemStack clicked) {
	}

	/**
	 * Return the template for your category menu here
	 *
	 * @return
	 */
	protected abstract MenuTemplate getTemplate();
}
