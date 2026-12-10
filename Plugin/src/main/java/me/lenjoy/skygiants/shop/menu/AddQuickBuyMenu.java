package me.lenjoy.skygiants.shop.menu;

import java.util.List;

import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.model.arena.ArenaPlayer;
import me.lenjoy.skygiants.settings.Defaults;
import me.lenjoy.skygiants.settings.Menus;
import me.lenjoy.skygiants.settings.Settings;
import me.lenjoy.skygiants.settings.template.AddQuickBuyTemplate;
import me.lenjoy.skygiants.shop.item.ShopItem;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.menu.Menu;
import org.mineacademy.fo.menu.button.Button;
import org.mineacademy.fo.menu.model.InventoryDrawer;

/**
 * A menu that handles adding a shop item into a player's Quick Buy category
 */
public final class AddQuickBuyMenu extends Menu {
	private final AddQuickBuyTemplate template;

	private final Player viewer;
	private final ShopItem beingAdded;

	private final Button resetButton;

	public AddQuickBuyMenu(final Player viewer, final ShopItem beingAdded, final CategoriesMenu parent) {
		super(new QuickBuyMenu(viewer, parent));

		this.template = AddQuickBuyTemplate.getInstance();
		this.viewer = viewer;
		this.beingAdded = beingAdded;

		setTitle(Menus.Shop.AddingQuickBuy.INVENTORY_TITLE);
		setSize(template.getInventorySize());

		// We only need to declare the button to register it
		this.resetButton = new ResetButton();
	}

	/**
	 * @see org.mineacademy.fo.menu.Menu#onPreDisplay(org.mineacademy.fo.menu.model.InventoryDrawer)
	 */
	@Override
	protected void onPreDisplay(final InventoryDrawer drawer) {
		final ArenaPlayer ingameData = SGPlayer.getIngameData(viewer);
		if (ingameData == null)
			return;

		template.fillDrawer(drawer, ingameData, beingAdded);
	}

	/**
	 * Puts the shop item being added into the clicked quick buy slot
	 *
	 * @param player
	 * @param slot
	 * @param clicked
	 */
	@Override
	protected void onMenuClick(final Player player, final int slot, final ItemStack clicked) {
		final List<Integer> slots = template.getSlots('I');
		final SGPlayer cache = SGPlayer.getCache(player);
		final ArenaPlayer ingameData = cache.getArena().getIngameData(player);

		// Add the item into the clicked quick buy slot
		if (slots.contains(slot)) {
			final int index = slots.indexOf(slot);

			cache.updateQuickBuyItem(index, beingAdded);
			ingameData.getShopManager().openShop();
		}
	}

	@Override
	protected void onMenuClose(final Player player, final Inventory inventory) {
		final SGPlayer cache = SGPlayer.getCache(player);
		cache.save();
	}

	/**
	 * @see org.mineacademy.fo.menu.Menu#getReturnButtonPosition()
	 */
	@Override
	protected int getReturnButtonPosition() {
		return template.getSlots('B').get(0);
	}

	// -----------------------------------------------------------------------------------
	// Buttons
	// -----------------------------------------------------------------------------------

	/**
	 * A button that resets the player's quick buy items to the defaults
	 */
	private final class ResetButton extends Button {

		/**
		 * @see org.mineacademy.fo.menu.button.Button#onClickedInMenu(org.bukkit.entity.Player, org.mineacademy.fo.menu.Menu, org.bukkit.event.inventory.ClickType)
		 */
		@Override
		public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
			final SGPlayer cache = SGPlayer.getCache(player);

			for (int i = 0; i < cache.getQuickBuyItems().length; i++) {
				final ShopItem newItem = Defaults.QUICKBUY_ITEMS[i];

				cache.updateQuickBuyItem(i, newItem);
			}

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
			return Menus.Shop.AddingQuickBuy.ITEM_RESET;
		}
	}
}
