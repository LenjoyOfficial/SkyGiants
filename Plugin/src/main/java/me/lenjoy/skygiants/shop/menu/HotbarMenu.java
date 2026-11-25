package me.lenjoy.skygiants.shop.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import me.lenjoy.skygiants.model.ArenaPlayer;
import me.lenjoy.skygiants.settings.Defaults;
import me.lenjoy.skygiants.settings.Menus;
import me.lenjoy.skygiants.settings.Settings;
import me.lenjoy.skygiants.settings.template.HotbarTemplate;
import me.lenjoy.skygiants.shop.ShopCategory;
import me.lenjoy.skygiants.shop.ShopManager;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.menu.Menu;
import org.mineacademy.fo.menu.button.Button;
import org.mineacademy.fo.menu.model.InventoryDrawer;
import org.mineacademy.fo.remain.CompMaterial;

/**
 * The hotbar manager to easily modify hotbar slots for categories
 */
public final class HotbarMenu extends Menu {

	private final HotbarTemplate template;

	private final Player viewer;
	private ShopCategory beingChanged = null;

	private final Button resetButton;

	/**
	 * Creates a new hotbar manager for the given shop manager
	 */
	public HotbarMenu(final Player viewer, final QuickBuyMenu parent) {
		super(parent);

		this.template = HotbarTemplate.getInstance();
		this.viewer = viewer;

		setTitle(Menus.Shop.HotbarManager.INVENTORY_TITLE);
		setSize(template.getInventorySize());

		this.resetButton = new ResetButton();
	}

	/**
	 * Adds the player's category slots, the categories to choose from, the separators and the buttons
	 * into the drawer
	 */
	@Override
	protected void onPreDisplay(final InventoryDrawer drawer) {
		template.fillDrawer(drawer, ArenaPlayer.getCache(viewer), beingChanged != null);
	}

	/**
	 * @see org.mineacademy.fo.menu.Menu#onMenuClick(org.bukkit.entity.Player, int, org.bukkit.inventory.ItemStack)
	 */
	@Override
	protected void onMenuClick(final Player player, final int slot, final ItemStack clicked) {
		final List<Integer> categorySlots = template.getSlots('C');
		final List<Integer> playerSlots = template.getSlots('P');
		final boolean notNull = clicked != null && !CompMaterial.isAir(clicked.getType());

		// Player selected the category to be changed
		if (notNull && playerSlots.contains(slot)) {
			beingChanged = ShopManager.findCategory(clicked);

			restartMenu();

		} else if (categorySlots.contains(slot)) {
			final ArenaPlayer cache = ArenaPlayer.getCache(getViewer());
			// Creating Integer for remove() method to parse it as an Object argument
			final Integer actualSlot = categorySlots.indexOf(slot);

			// Remove clicked category slot
			if (notNull) {
				final ShopCategory category = ShopManager.findCategory(clicked);
				final List<Integer> clickedCategorySlots = cache.getCategorySlots().get(category);

				clickedCategorySlots.remove(actualSlot);
				cache.updateCategorySlots(category, clickedCategorySlots);

				restartMenu();
			}

			// If player has selected a category, add the clicked slot
			if (beingChanged != null) {
				final List<Integer> newSlots = cache.getCategorySlots().getOrDefault(beingChanged, new ArrayList<>());

				newSlots.add(actualSlot);
				cache.updateCategorySlots(beingChanged, newSlots);

				beingChanged = null;

				restartMenu();
			}
		}
	}

	@Override
	protected void onMenuClose(final Player player, final Inventory inventory) {
		final ArenaPlayer cache = ArenaPlayer.getCache(getViewer());
		cache.save();
	}

	/**
	 * @see org.mineacademy.fo.menu.Menu#getReturnButtonPosition()
	 */
	@Override
	protected int getReturnButtonPosition() {
		final List<Integer> slots = template.getSlots('B');

		return slots.size() > 0 ? slots.get(0) : super.getReturnButtonPosition();
	}

	// -----------------------------------------------------------------------------------
	// Buttons
	// -----------------------------------------------------------------------------------

	/**
	 * A button that resets the player's category slots to the defaults
	 */
	private final class ResetButton extends Button {

		/**
		 * @see org.mineacademy.fo.menu.button.Button#onClickedInMenu(org.bukkit.entity.Player, org.mineacademy.fo.menu.Menu, org.bukkit.event.inventory.ClickType)
		 */
		@Override
		public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
			final ArenaPlayer cache = ArenaPlayer.getCache(player);

			for (final Map.Entry<ShopCategory, List<Integer>> entry : Defaults.CATEGORY_SLOTS.entrySet())
				cache.updateCategorySlots(entry.getKey(), entry.getValue());

			// Return to the quick buy menu if enabled
			if (Settings.Shop.RETURN_AFTER_RESETTING)
				getParent().displayTo(player, false);
			else
				restartMenu();
		}

		/**
		 * @see org.mineacademy.fo.menu.button.Button#getItem()
		 */
		@Override
		public ItemStack getItem() {
			return Menus.Shop.HotbarManager.RESET_ITEM;
		}
	}
}
