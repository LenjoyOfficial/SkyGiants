package me.lenjoy.skygiants.settings.template;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import me.lenjoy.skygiants.model.arena.ArenaPlayer;
import me.lenjoy.skygiants.settings.Menus;
import me.lenjoy.skygiants.shop.item.ShopItem;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.annotation.AutoRegister;
import org.mineacademy.fo.menu.model.InventoryDrawer;
import org.mineacademy.fo.model.MenuTemplate;
import org.mineacademy.fo.model.Replacer;

import lombok.Getter;

/**
 * The template for menus that let players add shop items into their Quick Buy category
 */
@AutoRegister
public final class AddQuickBuyTemplate extends MenuTemplate {

	@Getter
	private static final AddQuickBuyTemplate instance = new AddQuickBuyTemplate();

	private ItemStack notSetItem;

	private AddQuickBuyTemplate() {
		super("menus.yml", "Shop.Quick_Buy.Adding_Quick_Buy_Item.Template");
	}

	/**
	 * @see MenuTemplate#onLoadTemplate()
	 */
	@Override
	protected void onLoadTemplate() {
		notSetItem = getItem("Not_Set_Item");
	}

	/**
	 * Fills the inventory drawer with the shop item being added, the player's
	 * quick buy items and the reset button
	 *
	 * @param drawer
	 * @param ingamePlayer
	 * @param beingAdded
	 */
	public void fillDrawer(final InventoryDrawer drawer, final ArenaPlayer ingamePlayer, final ShopItem beingAdded) {
		// Add the shop item being added
		fillInventory(drawer, 'A', Collections.singletonList(Menus.Shop.AddingQuickBuy.ADDING_ITEM.copy()
				.item(beingAdded.getItemToGive())
				.replaceVariables(
						line -> Replacer.replaceArray(line,
								"name", beingAdded.getName(),
								"cost", beingAdded.getCost()))
				.makeMenuTool()));

		// Add the player's quick buy items
		final List<ItemStack> converted = new ArrayList<>();
		final ShopItem[] items = ingamePlayer.getPlayer().getQuickBuyItems();

		for (final ShopItem item : items)
			if (item != null)
				converted.add(item.convertToAddQuickBuyItem(ingamePlayer));
			else
				converted.add(notSetItem);

		fillInventory(drawer, 'I', converted);

		// Add the reset button
		addConstantItem(drawer, 'R');
	}
}
