package me.lenjoy.skygiants.settings;

import java.util.ArrayList;
import java.util.List;

import me.lenjoy.skygiants.shop.ShopCategory;
import me.lenjoy.skygiants.shop.item.ShopItem;
import org.mineacademy.fo.FileUtil;
import org.mineacademy.fo.annotation.AutoRegister;
import org.mineacademy.fo.collection.StrictMap;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.settings.YamlConfig;

import lombok.Getter;

@AutoRegister
public final class Defaults extends YamlConfig {

	public static final List<ItemCreator> STARTING_KIT = new ArrayList<>();

	public static ShopItem[] QUICKBUY_ITEMS;
	public static StrictMap<ShopCategory, List<Integer>> CATEGORY_SLOTS;

	@Getter
	private static final Defaults instance = new Defaults();

	private Defaults() {
		// Manually extract the file to not set the defaults
		FileUtil.extract("defaults.yml");

		loadConfiguration(NO_DEFAULT, "defaults.yml");
	}

	/**
	 * @see org.mineacademy.fo.settings.YamlConfig#onLoad()
	 */
	@Override
	protected void onLoad() {
		STARTING_KIT.clear();

		for (final String key : getMap("Starting_Kit").keySet())
			STARTING_KIT.add(getItemCreator("Starting_Kit." + key).unbreakable(true));

		QUICKBUY_ITEMS = new ShopItem[21];
		Menus.fillQuickBuyItems(QUICKBUY_ITEMS, getMap("Quick_Buy_Items", Integer.class, String.class));

		CATEGORY_SLOTS = new StrictMap<>();
		Menus.fillCategorySlots(CATEGORY_SLOTS, getMap("Category_Slots"));
	}
}
