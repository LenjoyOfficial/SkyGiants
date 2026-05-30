package me.lenjoy.skygiants.shop.menu;

import java.util.List;

import me.lenjoy.skygiants.settings.Menus;
import me.lenjoy.skygiants.settings.template.CategoriesTemplate;
import me.lenjoy.skygiants.shop.ShopManager;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.menu.Menu;
import org.mineacademy.fo.menu.model.InventoryDrawer;
import org.mineacademy.fo.remain.CompMaterial;

/**
 * A menu listing all the available categories including quick buy for the player
 * to open one and buy items
 */
public final class CategoriesMenu extends Menu {
	private final CategoriesTemplate template;

	public CategoriesMenu() {
		template = CategoriesTemplate.getInstance();

		setTitle(Menus.Shop.Categories.INVENTORY_TITLE);
		setSize(template.getInventorySize());
	}

	@Override
	protected void onPreDisplay(final InventoryDrawer drawer) {
		template.fillItems(drawer);
	}

	/**
	 * Opens the clicked category or quick buy for the player
	 */
	@Override
	protected void onMenuClick(final Player player, final int slot, final ItemStack clicked) {
		final List<Integer> slots = template.getSlots('P');
		final boolean notNull = clicked != null && !CompMaterial.isAir(clicked.getType());

		if (notNull)
			if (slots.contains(slot)) {
				final CategoryMenu menu = new SimpleCategoryMenu(player, ShopManager.findCategory(clicked), this);

				menu.displayTo(player, false);

			} else if (template.hasSlots('Q') && template.getSlots('Q').contains(slot))
				new QuickBuyMenu(player, this).displayTo(player, false);
	}
}
