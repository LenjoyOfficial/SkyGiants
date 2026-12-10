package me.lenjoy.skygiants.settings.template;

import java.util.ArrayList;
import java.util.List;

import me.lenjoy.skygiants.model.arena.ArenaPlayer;
import me.lenjoy.skygiants.shop.item.ShopItem;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.annotation.AutoRegister;
import org.mineacademy.fo.menu.model.InventoryDrawer;

import lombok.Getter;

/**
 * The template for quick buy menus
 */
@AutoRegister
public final class QuickBuyTemplate extends CategoryTemplate {

	@Getter
	private static final QuickBuyTemplate instance = new QuickBuyTemplate();

	private ItemStack notSetItem;

	private QuickBuyTemplate() {
		super("Shop.Quick_Buy.Template");
	}

	@Override
	protected void onLoadTemplate() {
		super.onLoadTemplate();

		notSetItem = getItem("Not_Set_Item");
	}

	/**
	 * Fills the drawer with the manager's quick buy items
	 *
	 * @param drawer
	 * @param ingamePlayer
	 */
	public void fillItems(final InventoryDrawer drawer, final ArenaPlayer ingamePlayer) {
		addConstantItems(drawer);

		final List<ItemStack> converted = new ArrayList<>();
		final ShopItem[] items = ingamePlayer.getPlayer().getQuickBuyItems();

		for (final ShopItem item : items)
			converted.add(item != null ? item.convertToItem(ingamePlayer, true) : notSetItem);

		fillInventory(drawer, 'I', converted);

		if (hasSlots('H'))
			addConstantItem(drawer, 'H');
	}
}
