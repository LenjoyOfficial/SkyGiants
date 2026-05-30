package me.lenjoy.skygiants.settings;

import java.util.List;
import java.util.Map;

import me.lenjoy.skygiants.shop.ShopCategory;
import me.lenjoy.skygiants.shop.ShopManager;
import me.lenjoy.skygiants.shop.item.ShopItem;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.collection.SerializedMap;
import org.mineacademy.fo.collection.StrictMap;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.settings.YamlStaticConfig;

public final class Menus extends YamlStaticConfig {

	public static final class Shop {

		public static final class Categories {
			public static String INVENTORY_TITLE;

			public static ItemCreator CATEGORY_ITEM;

			/**
			 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
			 */
			private static void init() {
				setPathPrefix("Shop.Categories");

				INVENTORY_TITLE = getString("InventoryTitle");
				CATEGORY_ITEM = getItemCreator("CategoryItem");
			}
		}

		public static final class Category {
			public static String INVENTORY_TITLE;

			public static ItemCreator CATEGORY_ITEM;
			public static List<String> LORE_WHEN_VIEWING;

			public static ItemCreator SHOP_ITEM;

			public static String ITEM_NAME_CANBUY;
			public static String ITEM_NAME_TOO_EXPENSIVE;

			public static List<String> ITEM_LORE_IF_IN_QUICKBUY;
			public static String ITEM_LORE_COST;
			public static String ITEM_LORE_CANBUY;
			public static String ITEM_LORE_TOO_EXPENSIVE;
			public static String ITEM_LORE_QUICKBUY;

			/**
			 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
			 */
			private static void init() {
				setPathPrefix("Shop.Shop_Category");

				INVENTORY_TITLE = getString("InventoryTitle");

				CATEGORY_ITEM = getItemCreator("CategoryItem");
				LORE_WHEN_VIEWING = getStringList("CategoryItem.Lore_When_Viewing");

				SHOP_ITEM = getItemCreator("ShopItem");

				setPathPrefix("Shop.Shop_Category.ShopItem");

				ITEM_NAME_CANBUY = getString("CanBuyName");
				ITEM_NAME_TOO_EXPENSIVE = getString("TooExpensiveName");

				ITEM_LORE_IF_IN_QUICKBUY = getStringList("Lore_If_In_Quick_Buy");
				ITEM_LORE_COST = getString("Cost");
				ITEM_LORE_CANBUY = getString("CanBuyLore");
				ITEM_LORE_TOO_EXPENSIVE = getString("TooExpensiveLore");
				ITEM_LORE_QUICKBUY = getString("AddToQuickBuy");
			}
		}

		/**
		 * Quick Buy items
		 */
		public static final class QuickBuy {
			public static String INVENTORY_TITLE;
			public static ItemStack ITEM;

			public static String LORE_REMOVE;

			/**
			 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
			 */
			private static void init() {
				setPathPrefix("Shop.Quick_Buy");

				INVENTORY_TITLE = getString("InventoryTitle");
				ITEM = getItem("CategoryItem");

				LORE_REMOVE = getString("SetItem.RemoveFromQuickBuy");
			}
		}

		/**
		 * Adding Quick Buy title, items and templates
		 */
		public static final class AddingQuickBuy {
			public static String INVENTORY_TITLE;

			public static ItemCreator ADDING_ITEM;
			public static ItemCreator ITEM_SET;
			public static ItemStack ITEM_RESET;

			/**
			 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
			 */
			private static void init() {
				setPathPrefix("Shop.Quick_Buy.Adding_Quick_Buy_Item");

				INVENTORY_TITLE = getString("InventoryTitle");

				ADDING_ITEM = getItemCreator("AddingItem");
				ITEM_SET = getItemCreator("SetItem");
				ITEM_RESET = getItem("Template.R.Display");
			}
		}

		/**
		 * Hotbar Manager title, separators, items and templates
		 */
		public static final class HotbarManager {
			public static String INVENTORY_TITLE;

			public static ItemCreator CATEGORY_ITEM;
			public static ItemCreator CURRENT_ITEM;
			public static List<String> CURRENT_LORE_REPLACING;

			public static ItemStack RESET_ITEM;

			/**
			 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
			 */
			private static void init() {
				setPathPrefix("Shop.Hotbar_Manager");

				INVENTORY_TITLE = getString("InventoryTitle");

				CATEGORY_ITEM = getItemCreator("Categories");
				CURRENT_ITEM = getItemCreator("CurrentHotbar");
				CURRENT_LORE_REPLACING = getStringList("CurrentHotbar.LoreWhenReplacing");

				RESET_ITEM = getItem("Template.R.Display");
			}
		}
	}

	public static final class Groups {
		public static String INVENTORY_TITLE;

		public static ItemCreator GROUP_ITEM;
		public static List<String> TOOLTIP_BROWSING;
		public static List<String> TOOLTIP_EDITING;
		public static List<String> TOOLTIP_ARENA_CHANGING;

		/**
		 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
		 */
		private static void init() {
			setPathPrefix("ArenaSelector.Groups");

			INVENTORY_TITLE = getString("InventoryTitle");

			GROUP_ITEM = getItemCreator("GroupItem");
			TOOLTIP_BROWSING = getStringList("GroupItem.TooltipBrowsing");
			TOOLTIP_EDITING = getStringList("GroupItem.TooltipEditing");
			TOOLTIP_ARENA_CHANGING = getStringList("GroupItem.TooltipArenaChanging");
		}
	}

	public static final class Spectator {
		public static final class Players {
			public static String INVENTORY_TITLE;

			/**
			 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
			 */
			private static void init() {
				setPathPrefix("Spectator.Players");

				INVENTORY_TITLE = getString("Inventory_Title");
			}
		}
	}

	/**
	 * @see YamlStaticConfig#onLoad()
	 */
	@Override
	protected void onLoad() throws Exception {
		loadConfiguration("menus.yml");
	}

	/**
	 * Fills the array with the parsed quick buy items from the given map
	 *
	 * @param serialized the serialized map to parse
	 * @return an array containing the deserialized items
	 */
	public static void fillQuickBuyItems(final ShopItem[] items, final Map<Integer, String> serialized) {
		for (final Map.Entry<Integer, String> entry : serialized.entrySet())
			for (final ShopCategory category : ShopManager.getCategories()) {
				final ShopItem item = category.findShopItem(entry.getValue());

				if (item != null)
					items[entry.getKey() - 1] = item;
			}
	}

	/**
	 * Fills the map with the deserialized category slots from the given map
	 *
	 * @param serialized the serialized map to parse
	 * @return
	 */
	public static void fillCategorySlots(final StrictMap<ShopCategory, List<Integer>> slots, final SerializedMap serialized) {
		for (final ShopCategory category : ShopManager.getCategories())
			if (serialized.containsKey(category.getName()))
				slots.put(category, serialized.getList(category.getName(), Integer.class));
	}
}
