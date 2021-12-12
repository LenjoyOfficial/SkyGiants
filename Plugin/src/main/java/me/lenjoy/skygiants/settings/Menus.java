package me.lenjoy.skygiants.settings;

import java.util.List;
import java.util.Map;

import me.lenjoy.skygiants.settings.template.AddQuickBuyTemplate;
import me.lenjoy.skygiants.settings.template.CategoriesTemplate;
import me.lenjoy.skygiants.settings.template.GroupTemplate;
import me.lenjoy.skygiants.settings.template.HotbarTemplate;
import me.lenjoy.skygiants.settings.template.QuickBuyTemplate;
import me.lenjoy.skygiants.settings.template.SimpleCategoryTemplate;
import me.lenjoy.skygiants.settings.template.SpectatorPlayersTemplate;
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
			public static CategoriesTemplate TEMPLATE;
			public static String INVENTORY_TITLE;

			public static ItemCreator CATEGORY_ITEM;

			/**
			 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
			 */
			private static void init() {
				pathPrefix("Shop.Categories");

				INVENTORY_TITLE = getString("InventoryTitle");
				CATEGORY_ITEM = getItemCreator("CategoryItem");

				TEMPLATE = new CategoriesTemplate(getMap("Template"));
			}
		}

		public static final class Category {
			public static SimpleCategoryTemplate TEMPLATE;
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
				pathPrefix("Shop.ShopCategory");

				INVENTORY_TITLE = getString("InventoryTitle");

				CATEGORY_ITEM = getItemCreator("CategoryItem");
				LORE_WHEN_VIEWING = getStringList("CategoryItem.Lore_When_Viewing");

				TEMPLATE = new SimpleCategoryTemplate(getMap("Template"));

				SHOP_ITEM = getItemCreator("ShopItem");

				pathPrefix("Shop.ShopCategory.ShopItem");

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
			public static QuickBuyTemplate TEMPLATE;
			public static String INVENTORY_TITLE;
			public static ItemStack ITEM;

			public static String LORE_REMOVE;

			/**
			 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
			 */
			private static void init() {
				pathPrefix("Shop.QuickBuy");

				INVENTORY_TITLE = getString("InventoryTitle");
				ITEM = getItem("CategoryItem");

				LORE_REMOVE = getString("SetItem.RemoveFromQuickBuy");

				TEMPLATE = new QuickBuyTemplate(getMap("Template"));
			}
		}

		/**
		 * Adding Quick Buy title, items and templates
		 */
		public static final class AddingQuickBuy {
			public static AddQuickBuyTemplate TEMPLATE;
			public static String INVENTORY_TITLE;

			public static ItemCreator ADDING_ITEM;
			public static ItemCreator ITEM_SET;
			public static ItemStack ITEM_RESET;

			/**
			 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
			 */
			private static void init() {
				pathPrefix("Shop.QuickBuy.AddingQuickBuyItem");

				INVENTORY_TITLE = getString("InventoryTitle");

				ADDING_ITEM = getItemCreator("AddingItem");
				ITEM_SET = getItemCreator("SetItem");
				ITEM_RESET = getItem("Template.R.Display");

				TEMPLATE = new AddQuickBuyTemplate(getMap("Template"));
			}
		}

		/**
		 * Hotbar Manager title, separators, items and templates
		 */
		public static final class HotbarManager {
			public static HotbarTemplate TEMPLATE;
			public static String INVENTORY_TITLE;

			public static ItemCreator CATEGORY_ITEM;
			public static ItemCreator CURRENT_ITEM;
			public static List<String> CURRENT_LORE_REPLACING;

			public static ItemStack RESET_ITEM;

			/**
			 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
			 */
			private static void init() {
				pathPrefix("Shop.HotbarManager");

				INVENTORY_TITLE = getString("InventoryTitle");

				CATEGORY_ITEM = getItemCreator("Categories");
				CURRENT_ITEM = getItemCreator("CurrentHotbar");
				CURRENT_LORE_REPLACING = getStringList("CurrentHotbar.LoreWhenReplacing");

				RESET_ITEM = getItem("Template.R.Display");

				TEMPLATE = new HotbarTemplate(getMap("Template"));
			}
		}
	}

	public static final class Groups {
		public static GroupTemplate TEMPLATE;
		public static String INVENTORY_TITLE;

		public static ItemCreator GROUP_ITEM;
		public static List<String> TOOLTIP_BROWSING;
		public static List<String> TOOLTIP_EDITING;
		public static List<String> TOOLTIP_ARENA_CHANGING;

		/**
		 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
		 */
		private static void init() {
			pathPrefix("ArenaSelector.Groups");

			INVENTORY_TITLE = getString("InventoryTitle");

			GROUP_ITEM = getItemCreator("GroupItem");
			TOOLTIP_BROWSING = getStringList("GroupItem.TooltipBrowsing");
			TOOLTIP_EDITING = getStringList("GroupItem.TooltipEditing");
			TOOLTIP_ARENA_CHANGING = getStringList("GroupItem.TooltipArenaChanging");

			TEMPLATE = new GroupTemplate(getMap("Template"));
		}
	}

	public static final class Spectator {
		public static final class Players {
			public static SpectatorPlayersTemplate TEMPLATE;
			public static String INVENTORY_TITLE;

			/**
			 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
			 */
			private static void init() {
				pathPrefix("Spectator.Players");

				INVENTORY_TITLE = getString("InventoryTitle");
				TEMPLATE = new SpectatorPlayersTemplate(getMap("Template"));
			}
		}
	}

	/**
	 * @see org.mineacademy.fo.settings.YamlStaticConfig#load()
	 */
	@Override
	protected void load() throws Exception {
		createFileAndLoad("menus.yml");
	}

	/**
	 * @see org.mineacademy.fo.settings.YamlConfig#saveComments()
	 */
	@Override
	protected boolean saveComments() {
		return true;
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
