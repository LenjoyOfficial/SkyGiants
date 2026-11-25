package me.lenjoy.skygiants.model;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scoreboard.Scoreboard;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.collection.StrictMap;
import org.mineacademy.fo.remain.CompAttribute;
import org.mineacademy.fo.remain.Remain;

import lombok.AllArgsConstructor;

/**
 * A class used to store the state of a player, and restore it or some of its values at a later time.
 */
public final class PlayerState {
	private final Player player;
	private final StrictMap<String, Object> values = new StrictMap<>();

	/**
	 * Saves the current state of the player
	 *
	 * @param player
	 */
	public PlayerState(final Player player) {
		this.player = player;

		for (final Type<?> type : Type.values()) {
			final Object value = type.get(player);

			if (value != null)
				values.put(type.path, value);
		}

		/*Common.log("Saving player state for " + player.getName());
		for (final Map.Entry<String, Object> entry : values.entrySet()) {
			Common.log(entry.getKey() + " = " + entry.getValue());
		}*/
	}

	/**
	 * Restores the specified values in this last position of the player
	 *
	 * @param types
	 */
	public void restore(final Type<?>... types) {
		for (final Type<?> type : types)
			if (values.containsKey(type.path))
				type.apply(player, values);
	}

	/**
	 * Restores everything in this last position and clears the values
	 * <p>
	 * It is recommended not to use this instance anymore after this is called
	 * as the values have been cleared and there is no way to restore them!
	 */
	public void restoreEverything() {
		restore(Type.values());

		values.clear();
	}

	/**
	 * The types of data a player can have
	 */
	@AllArgsConstructor
	public static class Type<T> {
		public static final Type<Location> LOCATION = new Type<>("location", player -> player.getLocation(), Player::teleport);
		public static final Type<Scoreboard> SCOREBOARD = new Type<>("scoreboard", Player::getScoreboard, Player::setScoreboard);
		public static final Type<Location> BED_SPAWN_LOCATION = new Type<>("bedSpawnLocation", Player::getBedSpawnLocation, Player::setBedSpawnLocation);
		public static final Type<String> PLAYER_LIST_NAME = new Type<>("playerListName", Player::getPlayerListName, Player::setPlayerListName);
		public static final Type<GameMode> GAMEMODE = new Type<>("gameMode", Player::getGameMode, Player::setGameMode);

		public static final Type<Map<CompAttribute, Double>> ATTRIBUTES = new Type<>("attributes", player -> {
			final Map<CompAttribute, Double> attributes = new HashMap<>();

			for (final CompAttribute attribute : CompAttribute.values()) {
				final Double value = attribute.get(player);

				if (value != null)
					attributes.put(attribute, value);
			}

			return attributes;

		}, (player, attributes) -> attributes.forEach((attribute, value) -> attribute.set(player, value)));

		public static final Type<Integer> MAX_HEALTH = new Type<>("maxHealth", Remain::getMaxHealth, (BiConsumer<Player, Integer>) CompAttribute.MAX_HEALTH::set);
		public static final Type<Integer> HEALTH = new Type<>("health", Remain::getHealth, (BiConsumer<Player, Integer>) Player::setHealth);
		public static final Type<Float> FLY_SPEED = new Type<>("flySpeed", Player::getFlySpeed, Player::setFlySpeed);
		public static final Type<Float> WALK_SPEED = new Type<>("walkSpeed", Player::getWalkSpeed, Player::setWalkSpeed);

		// Workaround for food level and saturation to compile it as a method from Player class
		// because the methods are moved to HumanEntity in newer versions
		public static final Type<Integer> FOOD_LEVEL = new Type<>("foodLevel", player -> player.getFoodLevel(), (player, value) -> player.setFoodLevel(value));
		public static final Type<Float> SATURATION = new Type<>("saturation", player -> player.getSaturation(), (player, value) -> player.setSaturation(value));
		public static final Type<Integer> FIRE_TICKS = new Type<>("fireTicks", Player::getFireTicks, Player::setFireTicks);
		public static final Type<Integer> REMAINING_AIR = new Type<>("remainingAir", Player::getRemainingAir, Player::setRemainingAir);
		public static final Type<Integer> MAXIMUM_AIR = new Type<>("maximumAir", Player::getMaximumAir, Player::setMaximumAir);
		public static final Type<Float> FALL_DISTANCE = new Type<>("fallDistance", Player::getFallDistance, Player::setFallDistance);
		public static final Type<Integer> LEVEL = new Type<>("level", Player::getLevel, Player::setLevel);
		public static final Type<Float> EXPERIENCE = new Type<>("experience", Player::getExp, Player::setExp);
		public static final Type<Boolean> ALLOW_FLIGHT = new Type<>("allowFlight", Player::getAllowFlight, Player::setAllowFlight);
		public static final Type<Boolean> IS_FLYING = new Type<>("isFlying", Player::isFlying, (player, flying) -> SkyGiantsPlugin.getCompatibility().setFlying(player, flying));

		public static final Type<Collection<PotionEffect>> ACTIVE_POTION_EFFECT = new Type<>("activePotionEffects", Player::getActivePotionEffects, (player, effects) -> {
			for (PotionEffect effect : player.getActivePotionEffects())
				player.removePotionEffect(effect.getType());

			player.addPotionEffects(effects);
		});

		public static final Type<Integer> MAX_STACK_SIZE = new Type<>("maxStackSize", player -> player.getInventory().getMaxStackSize(),
				(player, size) -> player.getInventory().setMaxStackSize(size));

		public static final Type<ItemStack[]> INVENTORY_CONTENT = new Type<>("invContent", player -> player.getInventory().getContents(),
				(player, content) -> player.getInventory().setContents(content));
		public static final Type<ItemStack[]> ARMOR_CONTENT = new Type<>("armorContent", player -> player.getInventory().getArmorContents(),
				(player, content) -> player.getInventory().setArmorContents(content));

		/**
		 * The key of this data type in a map
		 */
		private final String path;

		/**
		 * The getter function for this data type
		 */
		private final Function<Player, T> getter;

		/**
		 * The function to restore this data type to a player
		 */
		private final BiConsumer<Player, T> setter;

		/**
		 * Gets this type of data from a player
		 *
		 * @param player
		 * @return
		 */
		private T get(final Player player) {
			try {
				return getter.apply(player);

			} catch (final Throwable t) {
				Common.error(t, "Couldn't fetch data " + path + " for player " + player.getName());
			}

			return null;
		}

		/**
		 * Applies this type of data from a map to a player
		 *
		 * @param player
		 * @param map
		 */
		private void apply(final Player player, final StrictMap<String, Object> map) {
			try {
				setter.accept(player, (T) map.get(path));

			} catch (final Throwable t) {
				Common.error(t, "Couldn't apply data " + path + " to player " + player.getName());
			}
		}

		/**
		 * @return A list of all the data types
		 */
		public static Type<?>[] values() {
			return new Type[] {LOCATION,
					SCOREBOARD,
					BED_SPAWN_LOCATION,
					PLAYER_LIST_NAME,
					GAMEMODE,
					ATTRIBUTES,
					HEALTH,
					MAX_HEALTH,
					FLY_SPEED,
					WALK_SPEED,
					FOOD_LEVEL,
					SATURATION,
					FIRE_TICKS,
					REMAINING_AIR,
					MAXIMUM_AIR,
					FALL_DISTANCE,
					LEVEL,
					EXPERIENCE,
					ALLOW_FLIGHT,
					IS_FLYING,
					ACTIVE_POTION_EFFECT,
					MAX_STACK_SIZE,
					INVENTORY_CONTENT,
					ARMOR_CONTENT};
		}
	}
}
