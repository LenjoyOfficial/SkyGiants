package me.lenjoy.skygiants.model;

import java.util.Collection;

import javax.annotation.Nullable;

import me.lenjoy.skygiants.beast.Beast;
import me.lenjoy.skygiants.model.hologram.ShopHologram;
import me.lenjoy.skygiants.util.Constants;
import org.bukkit.entity.Giant;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.potion.PotionEffect;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.collection.SerializedMap;
import org.mineacademy.fo.collection.StrictMap;
import org.mineacademy.fo.debug.LagCatcher;
import org.mineacademy.fo.region.Region;
import org.mineacademy.fo.remain.CompAttribute;
import org.mineacademy.fo.remain.CompColor;
import org.mineacademy.fo.remain.CompMetadata;
import org.mineacademy.fo.remain.CompProperty;
import org.mineacademy.fo.settings.ConfigItems;
import org.mineacademy.fo.settings.YamlConfig;

import lombok.Getter;
import lombok.Setter;

public class ArenaTeam extends YamlConfig {

	/**
	 * The team instances
	 */
	private static final ConfigItems<ArenaTeam> teams = ConfigItems.fromFolder("teams", ArenaTeam.class);

	/**
	 * The color of this team
	 */
	@Getter
	private CompColor color;

	/**
	 * The beast rewards for this team stored for each arena
	 */
	private final StrictMap<String, PotionEffect> beastRewards = new StrictMap<>();

	/**
	 * Creates a new team with the given name
	 *
	 * @param name
	 */
	private ArenaTeam(final String name) {
		loadConfiguration(NO_DEFAULT, "teams/" + name + ".yml");
	}

	@Override
	protected void onLoad() {
		this.color = CompColor.fromName(getString("Color"));
	}

	/**
	 * @return This team's colored name
	 */
	public final String getColoredName() {
		return color.getChatColor() + getName();
	}

	@Override
	public final boolean equals(final Object o) {
		return o instanceof ArenaTeam && (this == o || getName().equals(((ArenaTeam) o).getName()));
	}

	// --------------------------------------------------------------------------
	// Per arena management
	// --------------------------------------------------------------------------

	/**
	 * Adds the player to this team, checking if they are playing an arena
	 *
	 * @param player
	 */
	public void assignTo(final Player player) {
		final ArenaPlayer cache = ArenaPlayer.getCache(player);
		Valid.checkBoolean(cache.getArena() != null, "Player " + player.getName() + " is not playing any arena");

		cache.getIngameStats().setArenaTeam(this);
	}

	/**
	 * Called when a shop entity is spawned for an arena
	 *
	 * @param arena
	 * @return
	 */
	public void onShopSpawn(final LivingEntity shopEntity, final Arena arena) {
		CompAttribute.MOVEMENT_SPEED.set(shopEntity, 0);
		CompAttribute.KNOCKBACK_RESISTANCE.set(shopEntity, 1);
		CompProperty.SILENT.apply(shopEntity, true);
		shopEntity.setRemoveWhenFarAway(false);

		CompMetadata.setTempMetadata(shopEntity, Constants.Metadata.ARENA_SHOP_TAG, arena.getName());
	}

	/**
	 * Prepares this team's giant for the arena
	 *
	 * @param arena
	 * @return
	 */
	public void onGiantSpawn(final Giant giant, final Arena arena) {
		final int giantHealth = arena.getGroup().getGiantHealth();

		CompAttribute.MAX_HEALTH.set(giant, giantHealth);
		CompAttribute.MOVEMENT_SPEED.set(giant, 0);
		CompAttribute.KNOCKBACK_RESISTANCE.set(giant, 1);
		giant.setRemoveWhenFarAway(false);
		giant.setHealth(giantHealth);

		CompMetadata.setTempMetadata(giant, Constants.Metadata.ARENA_GIANT_TAG, arena.getName());
	}

	/**
	 * Returns the beast potion reward for the given arena, or null if this team
	 * doesn't have any reward
	 *
	 * @param arena
	 * @return
	 */
	public final PotionEffect getBeastReward(final Arena arena) {
		return beastRewards.get(arena.getName());
	}

	/**
	 * Adds the given arena's beast reward to this team, throwing an exception if
	 * the arena doesn't have a spawned beast
	 *
	 * @param arena
	 */
	public final void addBeastReward(final Arena arena) {
		final Beast<?> beast = arena.getBeast();
		Valid.checkNotNull(beast, "Arena " + arena.getName() + " doesn't have a spawned beast");

		for (final Player player : arena.getTeamPlayers(this))
			beast.getPotionReward().apply(player);

		beastRewards.put(arena.getName(), beast.getPotionReward());
	}

	/**
	 * Removes the beast reward from this team, throwing an exception
	 * if it didn't have any reward
	 *
	 * @param arena
	 */
	public final void removeBeastReward(final Arena arena) {
		final PotionEffect reward = beastRewards.get(arena.getName());
		Valid.checkNotNull(reward, "Team " + getName() + " doesn't have a reward for " + arena.getName());

		for (final Player player : arena.getTeamPlayers(this))
			player.removePotionEffect(reward.getType());

		beastRewards.remove(arena.getName());
	}

	// -----------------------------------------------------------------------------------
	// Serialization
	// -----------------------------------------------------------------------------------

	/**
	 * @see YamlConfig#saveToMap()
	 */
	@Override
	public SerializedMap saveToMap() {
		return SerializedMap.ofArray(
				"Color", color
		);
	}

	// --------------------------------------------------------------------------
	// Accessing teams
	// --------------------------------------------------------------------------

	/**
	 * Tries to find the team with the given name
	 *
	 * @param name
	 * @return the team, or null if not found
	 */
	public static ArenaTeam findTeam(final String name) {
		return teams.findItem(name);
	}

	/**
	 * @return A list of all the registered teams
	 */
	public static Collection<ArenaTeam> getTeams() {
		return teams.getItems();
	}

	/**
	 * Registers the teams from the teams/ folder
	 */
	public static void registerTeams() {
		LagCatcher.start("teams");

		teams.loadItems();

		LagCatcher.end("teams", 0, "Registered " + Common.plural(teams.getItems().size(), "team") + " in {time}ms!");
	}

	// -----------------------------------------------------------------------------------
	// Classes
	// -----------------------------------------------------------------------------------

	@Getter
	@Setter
	public static class IngameTeamStatistics {

		private boolean isEliminated = false;

		private @Nullable Villager shopVillager;
		private @Nullable Region shopRegion;
		private @Nullable ShopHologram shopHologram;

		private @Nullable Giant giant;
		private @Nullable Region giantRegion;

		private int beastKills = 0;

		public void increaseBeastKills() {
			this.beastKills++;
		}
	}
}
