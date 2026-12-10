package me.lenjoy.skygiants.shop.item;

import java.util.Arrays;
import java.util.List;

import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.model.arena.ArenaPlayer;
import me.lenjoy.skygiants.settings.Menus;
import me.lenjoy.skygiants.shop.ShopManager;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.model.Replacer;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;

@AllArgsConstructor
@Getter
public class ShopItem {
	/**
	 * The name of this item, for example Oak Planks
	 */
	protected final String name;

	/**
	 * The itemstack to give to the player when they bought this item
	 */
	protected final ItemStack itemToGive;

	/**
	 * The cost of this item, measured in the game's currency
	 */
	protected final int cost;

	/**
	 * Add this item to the player's inventory, considering his category slots
	 *
	 * @param player
	 */
	public final void give(final Player player) {
		final ArenaPlayer ingameData = SGPlayer.getIngameData(player);
		if (ingameData == null)
			return;

		final List<Integer> currentCategorySlots = ingameData.getPlayer().getCategorySlots().get(ShopManager.findCategory(this));
		final PlayerInventory inventory = player.getInventory();

		// Apply modifications made by subclasses
		final ItemStack newItem = modifyItem(ingameData);

		if (currentCategorySlots != null) {
			int remaining = itemToGive.getAmount();

			for (final int slot : currentCategorySlots) {
				if (remaining > 0) {
					final ItemStack currentSlotItem = inventory.getItem(slot);

					if (currentSlotItem != null) {
						// Check if the types match and currentSlotItem isn't at max stack
						if (newItem.getType() == currentSlotItem.getType() && currentSlotItem.getMaxStackSize() > currentSlotItem.getAmount()) {
							final int neededToMaxStack = currentSlotItem.getMaxStackSize() - currentSlotItem.getAmount();

							// If we can add all remaining just add it to currentSlotItem's amount
							if (neededToMaxStack >= remaining) {
								currentSlotItem.setAmount(currentSlotItem.getAmount() + remaining);
								inventory.setItem(slot, currentSlotItem);

								break;

							} else {
								// Else max out the stack and continue with the reduced remaining
								currentSlotItem.setAmount(currentSlotItem.getMaxStackSize());
								inventory.setItem(slot, currentSlotItem);

								remaining -= neededToMaxStack;
							}
						}

					} else {
						// If there's nothing in this slot just add the whole stack here
						newItem.setAmount(remaining);
						inventory.setItem(slot, newItem);

						break;
					}

					// If this is the last slot just add the remaining to the inventory
					if (Common.last(currentCategorySlots) == slot) {
						newItem.setAmount(remaining);
						inventory.addItem(newItem);

						break;
					}
				} else
					break;
			}
		} else
			inventory.addItem(newItem);
	}

	// -----------------------------------------------------------------------------------
	// Converting to ItemStack
	// -----------------------------------------------------------------------------------

	/**
	 * Modifies the item right before buying, for example color it if
	 * this is a ColorableItem
	 *
	 * @param player
	 * @return
	 */
	protected ItemStack modifyItem(final @NonNull ArenaPlayer player) {
		return itemToGive.clone();
	}

	/**
	 * Converts this item to an ItemStack to display in the given player's shop
	 *
	 * @param player
	 * @param isQuickBuy if the player is viewing the quick buy menu
	 * @return
	 */
	public final ItemStack convertToItem(final ArenaPlayer player, final boolean isQuickBuy) {
		final ItemStack modified = modifyItem(player);
		final boolean inQuickBuy = Arrays.asList(player.getPlayer().getQuickBuyItems()).contains(this);

		// Don't modify the original builder
		final ItemCreator builder = Menus.Shop.Category.SHOP_ITEM.copy().item(modified);

		if (isQuickBuy || !inQuickBuy)
			builder.clearLore().lore(Menus.Shop.Category.ITEM_LORE_IF_IN_QUICKBUY);

		return builder
				//.damage(modified.getDurability())
				.hideTags(true)
				.replaceVariables(
						line -> Replacer.replaceArray(line,
								"name", player.getGold() >= cost ?
										Menus.Shop.Category.ITEM_NAME_CANBUY.replace("{name}", name) :
										Menus.Shop.Category.ITEM_NAME_TOO_EXPENSIVE.replace("{name}", name),

								"cost", Menus.Shop.Category.ITEM_LORE_COST.replace("{cost}", cost + ""),
								"quickBuy", isQuickBuy ?
										Menus.Shop.QuickBuy.LORE_REMOVE :
										!inQuickBuy ? Menus.Shop.Category.ITEM_LORE_QUICKBUY : "",
								"purchase", player.getGold() >= cost ?
										Menus.Shop.Category.ITEM_LORE_CANBUY :
										Menus.Shop.Category.ITEM_LORE_TOO_EXPENSIVE))
				.make();
	}

	/**
	 * Converts this item into an ItemStack to display when the player
	 * is adding a quick buy item
	 *
	 * @param player
	 * @return
	 */
	public final ItemStack convertToAddQuickBuyItem(final ArenaPlayer player) {
		if (player.getAssignedTeam() == null)
			return null;

		final ItemStack modified = modifyItem(player);

		return Menus.Shop.AddingQuickBuy.ITEM_SET.copy()
				.item(modified)
				.color(player.getAssignedTeam().getTeam().getColor())
				.damage(modified.getDurability())
				.hideTags(true)
				.replaceVariables(line -> Replacer.replaceArray(line,
						"name", name,
						"cost", name))
				.make();
	}
}
