package me.lenjoy.skygiants.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.statistics.PlayerStatistics;
import me.lenjoy.skygiants.settings.Defaults;
import me.lenjoy.skygiants.settings.Menus;
import me.lenjoy.skygiants.settings.Messages;
import me.lenjoy.skygiants.settings.Settings;
import me.lenjoy.skygiants.shop.ShopCategory;
import me.lenjoy.skygiants.shop.ShopManager;
import me.lenjoy.skygiants.shop.item.ShopItem;
import me.lenjoy.skygiants.util.Constants;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.MathUtil;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.collection.SerializedMap;
import org.mineacademy.fo.collection.StrictMap;
import org.mineacademy.fo.collection.StrictSet;
import org.mineacademy.fo.model.Replacer;
import org.mineacademy.fo.remain.Remain;
import org.mineacademy.fo.settings.YamlConfig;

import lombok.Getter;
import lombok.Setter;

public final class ArenaPlayer extends YamlConfig {

	private static final Map<UUID, ArenaPlayer> cacheMap = new HashMap<>();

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

	// -------------------------------------------------------------------------------
	// Ingame data
	// -------------------------------------------------------------------------------

	/**
	 * The arena this player is currently playing in/spectating
	 */
	@Setter
	private String arena;

	/**
	 * The last state of the player stored to restore it later
	 */
	private StrictMap<String, PlayerState> states;

	/**
	 * The mode in which
	 */
	@Getter
	@Setter
	private ArenaJoinMode mode;

	/**
	 * The in game settings of this player
	 */
	@Getter
	private IngameStatistics ingameStats;

	/**
	 * The players that are invisible and this player cannot see
	 */
	private final StrictSet<UUID> hiddenPlayers = new StrictSet<>();

	/**
	 * Constructs a new player data for the given player
	 *
	 * @param player
	 */
	public ArenaPlayer(final Player player) {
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
		ingameStats = new IngameStatistics();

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
	 * Returns the arena this player is playing, or null if not playing any
	 *
	 * @return
	 */
	public Arena getArena() {
		return ArenaRegistry.findArena(arena);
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

	// -------------------------------------------------------------------------------
	// Ingame data
	// -------------------------------------------------------------------------------

	/**
	 * @return The team this player has been assigned to ingame
	 */
	public ArenaTeam getAssignedTeam() {
		return ingameStats.arenaTeam;
	}

	/**
	 * Increases the ingame gold by the given amount
	 *
	 * @param amount
	 */
	public void addGameGold(final int amount) {
		ingameStats.gold += amount;
	}

	/**
	 * Removes the given amount from this player's ingame gold until it becomes 0,
	 * so the gold won't fall below 0
	 *
	 * @param amount
	 * @return How much gold it actually removed (can be lower than given amount)
	 */
	public int removeGameGold(final int amount) {
		final int removed = MathUtil.range(amount, 0, ingameStats.gold);

		ingameStats.gold -= removed;
		return removed;
	}

	/**
	 * Increases the ingame kills of this player
	 *
	 * @param isFinalKill if the player they killed was a final kill
	 * @param isWantedKill if the player they killed was wanted
	 */
	public void increaseKills(final boolean isFinalKill, final boolean isWantedKill) {
		if (isFinalKill)
			ingameStats.finalKills++;
		else if (isWantedKill)
			ingameStats.wantedKills++;
		else
			ingameStats.kills++;
	}

	/**
	 * Increases the amount of deaths
	 */
	public void increaseDeaths() {
		ingameStats.deaths++;
	}

	/**
	 * Adds damage dealt to giants
	 */
	public void addGiantDamage(final int damage) {
		ingameStats.giantDamage += damage;
	}

	/**
	 * Adds damage dealt to beasts
	 */
	public void addBeastDamage(final int damage) {
		ingameStats.beastDamage += damage;
	}

	/**
	 * Increases this player's bonus respawn time by {@link Settings.Ingame.Death#INCREASE_RESPAWN_TIME_BY}
	 * <p>
	 * Only called when increasing respawn time is enabled
	 */
	public void increaseRespawnTime() {
		ingameStats.bonusRespawnTime += Settings.Ingame.Death.INCREASE_RESPAWN_TIME_BY;
	}

	/**
	 * Resets the ingame statistics after a game ends
	 */
	public void resetPlayer() {
		ingameStats = new IngameStatistics();
		mode = null;
		arena = null;
		hiddenPlayers.clear();

		restoreAndDeleteState(Constants.State.BEFORE_JOIN);
	}

	// -------------------------------------------------------------------------------
	// Shop data
	// -------------------------------------------------------------------------------

	/**
	 * Opens the shop for this player
	 */
	public void openShop() {
		ingameStats.shopManager.openShop();
	}

	/**
	 * Gets this player's shop manager
	 *
	 * @return
	 */
	public ShopManager getShop() {
		return ingameStats.shopManager;
	}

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

	// -----------------------------------------------------------------------------------
	// Invisibility
	// -----------------------------------------------------------------------------------

	/**
	 * Checks if the given player has invisibility and if this player can see their armor
	 *
	 * @param player
	 * @return
	 */
	public boolean canSeeArmor(final ArenaPlayer player) {
		if (!Settings.Ingame.Potions.HIDE_INVIS_PLAYER_ARMOR || arena == null || !arena.equals(player.arena))
			return true;

		return !hiddenPlayers.contains(player.uuid);
	}

	/**
	 * Hides the given player's armor from this player only
	 *
	 * @param player
	 */
	public void hideArmor(final Player player) {
		if (!Settings.Ingame.Potions.HIDE_INVIS_PLAYER_ARMOR || !canSeeArmor(getCache(player)))
			return;

		SkyGiantsPlugin.getCompatibility().updateInvisibility(getPlayer(), player, false);

		hiddenPlayers.add(player.getUniqueId());
	}

	/**
	 * Shows the given player's armor to this player only
	 *
	 * @param player
	 */
	public void showArmor(final Player player) {
		if (!Settings.Ingame.Potions.HIDE_INVIS_PLAYER_ARMOR || canSeeArmor(getCache(player)))
			return;

		SkyGiantsPlugin.getCompatibility().updateInvisibility(getPlayer(), player, true);

		hiddenPlayers.remove(player.getUniqueId());
	}

	// -------------------------------------------------------------------------------
	// Spectating
	// -------------------------------------------------------------------------------

	/**
	 * Makes the player spectate the given target in spectator mode
	 *
	 * @param target
	 */
	public void spectatePlayer(final Player target) {
		if (arena == null || mode != ArenaJoinMode.SPECTATING)
			return;

		final Player player = getPlayer();

		storeLastState(Constants.State.BEFORE_SPECTATING, new PlayerState(player));
		Messages.Ingame.Spectator.START_SPECTATING_DISPLAY.show(player, message -> Replacer.replaceArray(message, "player", target.getName()));

		player.setGameMode(GameMode.SPECTATOR);
		// Teleport because if player starts spectating from big distance, they won't actually "enter" the target's body
		player.teleport(target.getLocation());
		player.setSpectatorTarget(target);

		/*if (HookManager.isProtocolLibLoaded()) {
			final PacketContainer packet = new PacketContainer(PacketType.Play.Server.CAMERA);

			packet.getIntegers().write(0, target.getEntityId());
			HookManager.sendPacket(player, packet);
		}*/

		ingameStats.spectatorTarget = target.getUniqueId();
	}

	/**
	 * Teleports the player back after they stopped spectating
	 */
	public void resetSpectating() {
		if (arena == null || mode != ArenaJoinMode.SPECTATING)
			return;

		final Player player = getPlayer();
		final Player target = Remain.getPlayerByUUID(ingameStats.spectatorTarget);

		Messages.Ingame.Spectator.LEAVE_SPECTATING_DISPLAY.show(player, message -> Replacer.replaceArray(message, "player", target.getName()));

		/*if (HookManager.isProtocolLibLoaded()) {
			final PacketContainer packet = new PacketContainer(PacketType.Play.Server.CAMERA);

			packet.getIntegers().write(0, player.getEntityId());
			HookManager.sendPacket(player, packet);
		}*/

		player.setSpectatorTarget(null);
		player.setGameMode(GameMode.ADVENTURE);
		ingameStats.spectatorTarget = null;

		Common.runLater(2, () -> restoreAndDeleteState(Constants.State.BEFORE_SPECTATING));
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
	public static ArenaPlayer getCache(final Player player) {
		if (player == null)
			return null;

		final UUID uuid = player.getUniqueId();
		ArenaPlayer cache = cacheMap.get(uuid);

		if (cache == null) {
			cache = new ArenaPlayer(player);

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
	public static Arena getArena(final Player player) {
		if (player == null)
			return null;

		final ArenaPlayer cache = cacheMap.get(player.getUniqueId());

		return cache != null ? cache.getArena() : null;
	}

	/**
	 * Gets the team assigned to the given player
	 *
	 * @param player
	 * @return the team, or null if player or playing arena is null
	 */
	public static ArenaTeam getAssignedTeam(final Player player) {
		if (player == null)
			return null;

		final ArenaPlayer cache = cacheMap.get(player.getUniqueId());

		return cache != null ? cache.getAssignedTeam() : null;
	}

	// -----------------------------------------------------------------------------------
	// Classes
	// -----------------------------------------------------------------------------------

	@Getter
	public final class IngameStatistics {
		/**
		 * The team this player is assigned to
		 */
		@Setter
		private ArenaTeam arenaTeam;

		/**
		 * The shop manager storing last viewed category
		 */
		private final ShopManager shopManager = new ShopManager(ArenaPlayer.this);

		/**
		 * The player's gold
		 */
		@Setter
		private int gold = 0;

		private int kills = 0;
		private int finalKills = 0;
		private int wantedKills = 0;
		private int deaths = 0;

		private int giantDamage = 0;
		private int beastDamage = 0;

		/**
		 * Is the player currently respawning?
		 */
		@Setter
		private boolean isDead = false;

		/**
		 * The amount of how much longer the player needs to wait before respawning
		 */
		private int bonusRespawnTime = 0;

		/**
		 * The player this player is following as spectator
		 */
		@Getter
		private UUID spectatorTarget;
	}
}
