package me.lenjoy.skygiants.comp;

import java.util.List;
import java.util.Map;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.beast.Beast;
import me.lenjoy.skygiants.model.Arena;
import me.lenjoy.skygiants.model.ArenaTeam;
import me.lenjoy.skygiants.util.Constants;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Giant;
import org.bukkit.entity.Guardian;
import org.bukkit.entity.Horse;
import org.bukkit.entity.IronGolem;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.MinecraftVersion;
import org.mineacademy.fo.ReflectionUtil;
import org.mineacademy.fo.remain.Remain;

import lombok.NonNull;

public abstract class Compatibility {

	// The implementation class for the current server version
	private static final Class<? extends Compatibility> COMP_CLASS;
	private static final String NMS_VERSION;

	static {
		Class<? extends Compatibility> clazz;
		String nmsVersion = null;

		try {
			nmsVersion = Remain.getNmsVersion();
			if (MinecraftVersion.atLeast(MinecraftVersion.V.v1_21))
				for (final Map.Entry<List<String>, String> entry : Constants.CompVersions.NMS_VERSION_TO_PACKAGE.entrySet()) {
					if (entry.getKey().contains(Bukkit.getMinecraftVersion())) {
						nmsVersion = entry.getValue();
						break;
					}
				}

			clazz = ReflectionUtil.lookupClass("me.lenjoy.skygiants.comp." + nmsVersion + "." + nmsVersion + "_Compatible");

		} catch (final Exception e) {
			Common.error(e);
			clazz = null;
		}

		if (clazz == null) {
			Common.log("This server version (" + Bukkit.getVersion() + ") won't be compatible with some of the features!");
			Bukkit.getPluginManager().disablePlugin(SkyGiantsPlugin.getInstance());
		}

		COMP_CLASS = clazz;
		NMS_VERSION = nmsVersion;
	}

	// -----------------------------------------------------------------------------------
	// Scoreboard
	// -----------------------------------------------------------------------------------

	/**
	 * Sets the health display's render type in the tablist to integer for the player
	 *
	 * @param player
	 * @param arena
	 */
	public abstract void updateHealthDisplay(Player player, Arena arena);

	// -----------------------------------------------------------------------------------
	// World borders
	// -----------------------------------------------------------------------------------

	/**
	 * Creates a world border for each player surrounding their team base
	 *
	 * @param arena
	 */
	public abstract void setupWorldBorders(final Arena arena);

	/**
	 * Resets the world borders for the arena's players
	 *
	 * @param arena
	 */
	public abstract void resetWorldBorders(final Arena arena);

	/**
	 * Resets the world border for the given player
	 *
	 * @param player
	 * @param arena
	 */
	public abstract void resetWorldBorderFor(final Player player, final Arena arena);

	// -----------------------------------------------------------------------------------
	// Invisibility
	// -----------------------------------------------------------------------------------

	/**
	 * Updates the visibility of the player's armor for the given other player
	 *
	 * @param player    the player to send the packets to
	 * @param updated   the player whose armor to hide/show
	 * @param showArmor either show (true) or hide (false) the player's armor
	 */
	public abstract void updateInvisibility(final Player player, final Player updated, final boolean showArmor);

	// -----------------------------------------------------------------------------------
	// Entities
	// -----------------------------------------------------------------------------------

	/**
	 * Registers the custom NMS entities
	 *
	 * @deprecated internal use
	 */
	@Deprecated
	public abstract void registerCustomEntities();

	/**
	 * Registers the NMS entity for the given beast
	 *
	 * @param beast
	 * @param entityClass the NMS class of the beast entity, must contain a private
	 *                    {@code (Arena, NMS.World)} constructor!
	 */
	public abstract void registerBeastEntity(Beast<?> beast, @NonNull Class<?> entityClass);

	/**
	 * Spawns the shop villager for the given team
	 *
	 * @param team
	 * @param arena
	 * @return
	 */
	public abstract LivingEntity spawnShopVillager(ArenaTeam team, Arena arena);

	/**
	 * Spawns the giant for the given team
	 *
	 * @param team
	 * @param arena
	 * @return
	 */
	public abstract Giant spawnGiant(ArenaTeam team, Arena arena);

	/**
	 * Spawns the given beast in the arena
	 *
	 * @param beast
	 * @param arena
	 */
	public abstract void spawnBeast(Beast<?> beast, Arena arena);

	/**
	 * Spawns a charged creeper for the Centaur beast at the given location
	 *
	 * @param location
	 */
	public abstract void spawnCentaurCreeper(final Location location);

	/**
	 * Removes the goals from the given mob, for example looking around and attacking
	 *
	 * @param entity
	 */
	public abstract void clearGoals(Creature entity);

	/**
	 * Adds the look around goal to the given mob
	 *
	 * @param entity
	 */
	public abstract void addLookGoal(Creature entity);

	/**
	 * Makes the given mob look at the given entity
	 *
	 * @param entity
	 * @param lookAt
	 */
	public abstract void turnTowards(Creature entity, Entity lookAt);

	/**
	 * Swings the given iron golem's arms
	 *
	 * @param golem
	 */
	public abstract void swingGolemArms(IronGolem golem);

	/**
	 * Sets if the given guardian should shoot a laser towards their target
	 *
	 * @param guardian
	 * @param hasLaser
	 */
	public abstract void setLaser(Guardian guardian, boolean hasLaser);

	/**
	 * Sets the amount of fuse ticks to wait for the creeper to explode after it's ignited
	 *
	 * @param creeper
	 * @param fuseTicks
	 */
	public abstract void setMaxFuseTicks(Creeper creeper, int fuseTicks);

	/**
	 * Sets if the horse is standing on its rear legs
	 *
	 * @param horse
	 * @param standing
	 */
	public abstract void setStanding(Horse horse, boolean standing);

	/**
	 * Creates a ThrownPotion with the given potion BEFORE SPAWNING, this solves the
	 * texture of the potion not showing after thrown
	 *
	 * @param potion
	 * @param location the location to spawn
	 * @return
	 */
	public abstract ThrownPotion spawnThrownPotion(ItemStack potion, Location location);

	/**
	 * Toggles the given player's flying state
	 * <p>
	 * This fixes an issue in 1.8 where {@code Player#setFlying(true)} doesn't work
	 *
	 * @param player
	 * @param flying
	 */
	public abstract void setFlying(Player player, boolean flying);

	// -----------------------------------------------------------------------------------
	// Misc
	// -----------------------------------------------------------------------------------

	/**
	 * Returns the color of the given potion effect
	 *
	 * @param effect
	 * @return
	 */
	public abstract Color getPotionColor(PotionEffectType effect);

	/**
	 * Plays the given sound to a list of players
	 *
	 * @param players
	 * @param sound   the raw sound, in format 'sound volume pitch'
	 */
	public final void playSound(final Iterable<Player> players, final String sound) {
		for (final Player player : players)
			playSound(player, player.getLocation(), sound);
	}

	/**
	 * Plays the given sound to a player at their location
	 *
	 * @param player
	 * @param sound  the raw sound, in format 'sound volume pitch'
	 */
	public final void playSound(final Player player, final String sound) {
		playSound(player, null, sound);
	}

	/**
	 * Plays the given sound to a player at the given location
	 *
	 * @param player   the player, when null the world's players
	 * @param location the location, when null the player's location
	 * @param sound    the raw sound, in format 'sound volume pitch'
	 */
	public abstract void playSound(Player player, final Location location, String sound);

	// -----------------------------------------------------------------------------------
	// Static
	// -----------------------------------------------------------------------------------

	/**
	 * Return an instance of the implementation class, called on plugin start
	 *
	 * @deprecated internal use only, use {@link me.lenjoy.skygiants.SkyGiantsPlugin#getCompatibility()}
	 */
	@Deprecated
	public static Compatibility getImplementation() {
		return ReflectionUtil.instantiate(COMP_CLASS);
	}

	public static String getNmsVersion() {
		return NMS_VERSION;
	}
}
