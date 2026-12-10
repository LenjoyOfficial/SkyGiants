package me.lenjoy.skygiants.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.annotation.Nullable;

import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaPlayer;
import me.lenjoy.skygiants.model.statistics.PlayerStatistics;
import me.lenjoy.skygiants.settings.Defaults;
import me.lenjoy.skygiants.settings.Menus;
import me.lenjoy.skygiants.shop.ShopCategory;
import me.lenjoy.skygiants.shop.item.ShopItem;
import me.lenjoy.skygiants.util.Constants;
import org.bukkit.entity.Player;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.collection.SerializedMap;
import org.mineacademy.fo.collection.StrictMap;
import org.mineacademy.fo.remain.Remain;
import org.mineacademy.fo.settings.YamlConfig;

import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

public final class SGPlayer extends YamlConfig {

	private static final Map<UUID, SGPlayer> cacheMap = new HashMap<>();

	// -------------------------------------------------------------------------------
	// Permanent data
	// -------------------------------------------------------------------------------

	/**
	 * The UUID of this player
	 */
	@Getter
	private final UUID uuid;

	@Getter
	private PlayerStatistics statistics;

	/**
	 * The layout of this player's quick buy items
	 */
	@Getter
	private final ShopItem[] quickBuyItems = new ShopItem[21];

	/**
	 * The customized category slots for this player
	 */
	@Getter
	private final StrictMap<ShopCategory, List<Integer>> categorySlots = new StrictMap<>();

	/**
	 * The last state of the player stored to restore it later
	 */
	private StrictMap<String, PlayerState> states;

	/**
	 * The arena this player is currently playing in/spectating
	 */
	@Getter
	@Setter
	private @Nullable Arena arena;

	/**
	 * Constructs a new player data for the given player
	 *
	 * @param player
	 */
	public SGPlayer(final Player player) {
		super();

		this.uuid = player.getUniqueId();

		setPathPrefix("Player_Data." + this.uuid);
		loadConfiguration("data.db");
	}

	/**
	 * @see org.mineacademy.fo.settings.YamlConfig#onLoad()
	 */
	@Override
	protected void onLoad() {
		// Quick Buy items
		if (isSet("QuickBuyItems"))
			Menus.fillQuickBuyItems(quickBuyItems, getMap("QuickBuyItems", Integer.class, String.class));
		else {
			final ShopItem[] items = Defaults.QUICKBUY_ITEMS;

			for (int i = 0; i < items.length; i++)
				updateQuickBuyItem(i, items[i]);
		}

		// Category slots
		if (isSet("CategorySlots"))
			Menus.fillCategorySlots(categorySlots, getMap("CategorySlots"));
		else
			for (final Map.Entry<ShopCategory, List<Integer>> entry : Defaults.CATEGORY_SLOTS.entrySet())
				updateCategorySlots(entry.getKey(), entry.getValue());

		// Permanent statistics
		statistics = isSet("Statistics") ? get("Statistics", PlayerStatistics.class) : new PlayerStatistics();

		final String name = getPlayer().getName();
		states = new StrictMap<>("Player " + name + " doesn't have any state stored with key '%s'", "Player " + name + " already has a stored state with key '%s'");

		save();
	}

	/**
	 * Unloads this cache from the memory
	 */
	public void removeFromMemory() {
		cacheMap.remove(uuid);
	}

	/**
	 * Returns the player associated with this player data
	 *
	 * @return
	 */
	public Player getPlayer() {
		final Player player = Remain.getPlayerByUUID(uuid);
		Valid.checkBoolean(player != null && player.isOnline(), "Player " + uuid + " has disconnected before we marked them as so!");

		return player;
	}

	/**
	 * Stores a state of the player with the given key, throwing an error if the player
	 * already has a stored state with the key
	 *
	 * @param key
	 * @param state
	 */
	public void storeLastState(final String key, final PlayerState state) {
		states.put(key, state);
	}

	/**
	 * Gets the state with the given key and restores the specified data from it,
	 * then removes it from the map
	 *
	 * @param key
	 * @return
	 */
	public void restoreAndDeleteState(final String key, final PlayerState.Type<?>... types) {
		final PlayerState state = states.remove(key);

		state.restore(types);
	}

	/**
	 * Restores the state with the given key and removes it from the map
	 *
	 * @param key
	 */
	public void restoreAndDeleteState(final String key) {
		final PlayerState state = states.remove(key);

		state.restoreEverything();
	}

	/**
	 * Resets the ingame statistics after a game ends
	 */
	public void resetPlayer() {
		arena = null;
		restoreAndDeleteState(Constants.State.BEFORE_JOIN);
	}

	// -------------------------------------------------------------------------------
	// Shop data
	// -------------------------------------------------------------------------------

	/**
	 * Updates this player's quick buy items and saves it into the database
	 * <br>
	 * You have to call {@link #save()} after this method to save the changes into the database
	 *
	 * @param index
	 * @param newItem
	 */
	public void updateQuickBuyItem(final int index, final ShopItem newItem) {
		quickBuyItems[index] = newItem;

		if (newItem == null)
			set("QuickBuyItems." + (index + 1), null);
	}

	/**
	 * Finds the category that contains the given slot, or null if no category contains it
	 *
	 * @param slot
	 * @return
	 */
	public ShopCategory findCategoryBySlot(final int slot) {
		for (final Map.Entry<ShopCategory, List<Integer>> entry : categorySlots.entrySet()) {
			if (entry.getValue().contains(slot)) {
				return entry.getKey();
			}
		}

		return null;
	}

	/**
	 * Updates the slots for the given category and saves it into the database
	 * <br>
	 * You have to call {@link #save()} after this method to save the changes into the database
	 *
	 * @param category
	 * @param newSlots
	 */
	public void updateCategorySlots(final ShopCategory category, final List<Integer> newSlots) {
		if (newSlots.isEmpty() && categorySlots.containsKey(category)) {
			categorySlots.remove(category);
			set("CategorySlots." + category.getName(), null);

		} else {
			categorySlots.override(category, new ArrayList<>(newSlots));
		}
	}

	// -------------------------------------------------------------------------------
	// Serialize
	// -------------------------------------------------------------------------------

	/**
	 * @see YamlConfig#saveToMap()
	 */
	@Override
	public SerializedMap saveToMap() {
		final SerializedMap map = new SerializedMap();

		for (int i = 0; i < quickBuyItems.length; i++)
			if (quickBuyItems[i] != null)
				map.put("QuickBuyItems." + (i + 1), quickBuyItems[i].getName());

		for (final Map.Entry<ShopCategory, List<Integer>> slots : categorySlots.entrySet())
			map.override("CategorySlots." + slots.getKey().getName(), slots.getValue());

		map.put("Statistics", statistics);

		return map;
	}

	// -----------------------------------------------------------------------------------
	// Static
	// -----------------------------------------------------------------------------------

	/**
	 * Gets a player's cache, creating a new one if they didn't have one in the memory.
	 *
	 * @param player
	 * @return the player's data, or null if player is null
	 */
	public static @NonNull SGPlayer getCache(final @NonNull Player player) {
		final UUID uuid = player.getUniqueId();
		SGPlayer cache = cacheMap.get(uuid);

		if (cache == null) {
			cache = new SGPlayer(player);

			cacheMap.put(uuid, cache);
		}

		return cache;
	}

	/**
	 * Gets the arena the given player is currently playing
	 *
	 * @param player
	 * @return the playing arena, or null if not playing or player is null
	 */
	public static @Nullable Arena getArena(final @NonNull Player player) {
		final SGPlayer cache = cacheMap.get(player.getUniqueId());

		return cache != null ? cache.getArena() : null;
	}

	public static @Nullable ArenaPlayer getIngameData(final @NonNull Player player) {
		final Arena arena = getArena(player);

		return arena != null ? arena.getIngameData(player) : null;
	}

	/**
	 * Gets the team assigned to the given player
	 *
	 * @param player
	 * @return the team, or null if player or playing arena is null
	 */
	/*public static ArenaTeam getAssignedTeam(final Player player) {
		if (player == null)
			return null;

		final SGPlayer cache = cacheMap.get(player.getUniqueId());
		if (cache == null)
			return null;

		return cache.getArena() != null ? cache.getArena().getIngameData(player).getAssignedTeam() : null;
	}*/
}
