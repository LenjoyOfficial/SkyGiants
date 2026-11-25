package me.lenjoy.skygiants.beast;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.comp.Compatibility;
import me.lenjoy.skygiants.model.Arena;
import me.lenjoy.skygiants.model.ArenaTeam;
import me.lenjoy.skygiants.settings.Messages;
import me.lenjoy.skygiants.util.Constants;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Creature;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Guardian;
import org.bukkit.entity.Horse;
import org.bukkit.entity.IronGolem;
import org.bukkit.entity.Player;
import org.bukkit.entity.Spider;
import org.bukkit.entity.Witch;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.RandomUtil;
import org.mineacademy.fo.ReflectionUtil;
import org.mineacademy.fo.SerializeUtil;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.collection.StrictMap;
import org.mineacademy.fo.collection.StrictSet;
import org.mineacademy.fo.model.Replacer;
import org.mineacademy.fo.remain.CompAttribute;
import org.mineacademy.fo.remain.CompMetadata;
import org.mineacademy.fo.remain.CompProperty;
import org.mineacademy.fo.remain.Remain;
import org.mineacademy.fo.settings.YamlConfig;

import lombok.Getter;

public abstract class Beast<T extends Creature> extends YamlConfig {

	private static final StrictSet<Beast<?>> beasts = new StrictSet<>();

	// -----------------------------------------------------------------------------------
	// Predefined beasts
	// -----------------------------------------------------------------------------------

	private static final Beast<Spider> ARACHNE = new Arachne();
	private static final Beast<Horse> CENTAUR = new Centaur();
	private static final Beast<Guardian> HYDROS = new Hydros();
	private static final Beast<Witch> RAVEN = new Raven();
	private static final Beast<IronGolem> TALOS = new Talos();

	@Getter
	private final String name;

	/**
	 * The type of the beast
	 */
	@Getter
	private final EntityType type;

	/**
	 * Is this beast enabled for games?
	 */
	private boolean enabled;

	/**
	 * The class path for this beast's NMS entity
	 */
	private final String entityClassPath;

	/**
	 * The beast entities for the arenas that spawned this beast
	 */
	protected final StrictMap<String, T> spawnedBeasts = new StrictMap<>();

	/**
	 * The task that runs the super attack
	 */
	private final Map<String, BukkitTask> superAttackTasks = new HashMap<>();

	// -----------------------------------------------------------------------------
	// Customizable settings
	// -----------------------------------------------------------------------------

	/**
	 * The maximum distance between the player and the beast for the attacks
	 */
	@Getter
	private int attackDistance;

	/**
	 * The time between attacks in ticks
	 */
	@Getter
	private int timeBetweenAttacks;

	/**
	 * The number of normal attacks before a super attack
	 */
	@Getter
	private int attacksBeforeSuper;

	/**
	 * The number of indicator ticking before the super attack
	 */
	protected int indicatorTicksBeforeSuper;

	/**
	 * The potion reward for killing this beast
	 */
	@Getter
	private PotionEffect potionReward;

	/**
	 * Creates a new beast with the given name
	 *
	 * @param name
	 */
	protected Beast(final String name, final EntityType type, final String entityClassPath) {
		this.name = name;
		this.type = type;
		this.entityClassPath = entityClassPath;

		loadConfiguration("beasts/" + name + ".yml");
	}

	/**
	 * @see org.mineacademy.fo.settings.YamlConfig#onLoad()
	 */
	@Override
	protected void onLoad() {
		this.enabled = getBoolean("Enabled");

		final String[] raw = getString("Potion_Reward").split(", ");

		this.potionReward = new PotionEffect(SerializeUtil.deserialize(PotionEffectType.class, raw[0]), 999999, Integer.parseInt(raw[1]) - 1);

		this.attackDistance = getInteger("Attack_Distance");
		this.timeBetweenAttacks = getTime("Time_Between_Attacks").getTimeTicks();
		this.attacksBeforeSuper = getInteger("Attacks_Before_Super_Attack");
		this.indicatorTicksBeforeSuper = getInteger("Indicator_Ticks_Before_Super_Attack");

		try {
			onLoadBeast();

		} catch (final Throwable t) {
			Common.error(t, "Error while loading beast " + this.name);
		}

		if (enabled)
			try {
				final Class<Object> nmsClass = ReflectionUtil.lookupClass(entityClassPath.replace("{version}", Compatibility.getNmsVersion()));

				SkyGiantsPlugin.getCompatibility().registerBeastEntity(this, nmsClass);

			} catch (final Throwable t) {
				Common.error(t, "Error when registering beast " + name);
			}
	}

	/**
	 * Called when (re)loading this beast's config
	 */
	protected void onLoadBeast() {
	}

	/**
	 * Gets the current beast entity of the given arena
	 *
	 * @param arena
	 * @return
	 */
	public final T getEntityFor(final Arena arena) {
		return spawnedBeasts.get(arena.getName());
	}

	// -----------------------------------------------------------------------------
	// Beast management
	// -----------------------------------------------------------------------------

	/**
	 * Spawns this beast for the given arena.
	 *
	 * @param arena
	 */
	public final void prepareEntity(final Creature entity, final Arena arena) {
		final T beast = (T) entity;

		try {
			onSpawn(beast, arena);

		} catch (final Throwable t) {
			// No need to return, we have the basic entity already
			Common.error(t, "Error when preparing beast " + name + " for arena " + arena.getName());
		}

		spawnedBeasts.put(arena.getName(), beast);
	}

	/**
	 * Spawn and customize the entity here
	 *
	 * @param arena
	 * @return the spawned entity
	 */
	protected void onSpawn(final T entity, final Arena arena) {
		final int beastHealth = arena.getGroup().getBeastHealth();

		Remain.setCustomName(entity, Replacer.replaceArray(Messages.Ingame.Beast.DISPLAY_NAME, "name", this.name));

		CompAttribute.KNOCKBACK_RESISTANCE.set(entity, 1);
		CompAttribute.FOLLOW_RANGE.set(entity, 0);
		CompProperty.GRAVITY.apply(entity, false);

		CompMetadata.setTempMetadata(entity, Constants.Metadata.ARENA_BEAST_TAG, arena.getName());

		entity.setRemoveWhenFarAway(false);
		entity.setMaxHealth(beastHealth);
		entity.setHealth(beastHealth);
	}

	/**
	 * Removes this beast from the given arena
	 *
	 * @param arena
	 */
	public final void remove(final Arena arena, @Nullable final ArenaTeam killer) {
		final T beast = spawnedBeasts.remove(arena.getName());
		final MetadataValue customName = CompMetadata.getTempMetadata(beast, "CustomNameHologram");

		// Only handle custom deaths if the killer team != null
		if (killer != null)
			try {
				onDeath(beast, killer);

			} catch (final Throwable t) {
				Common.error(t, "Error while trying to remove beast " + name + " from arena " + arena.getName());
			}

		beast.remove();
		if (superAttackTasks.containsKey(arena.getName())) {
			superAttackTasks.get(arena.getName()).cancel();
			superAttackTasks.remove(arena.getName());
		}

		// 1.8 compatibility
		if (customName != null)
			((ArmorStand) customName.value()).remove();
	}

	/**
	 * Called when a beast entity dies
	 *
	 * @param entity
	 * @param killer
	 */
	protected abstract void onDeath(final Creature entity, final ArenaTeam killer);

	// -----------------------------------------------------------------------------
	// Beast events
	// -----------------------------------------------------------------------------

	/**
	 * Attacks the nearest player to the beast
	 *
	 * @param entity
	 * @param player
	 */
	public abstract void attackPlayer(final Creature entity, final Player player);

	/**
	 * Does a super attack to the nearest player
	 *
	 * @param entity
	 * @param player
	 */
	public final void superAttack(final Arena arena, final Creature entity, final Player player) {
		// Cancel the previous super attack if it's running
		if (superAttackTasks.containsKey(arena.getName()))
			superAttackTasks.get(arena.getName()).cancel();

		superAttackTasks.put(arena.getName(), new BukkitRunnable() {
			final Location start = player.getLocation();
			int timer = 0;

			@Override
			public void run() {
				if (timer >= indicatorTicksBeforeSuper) {

					// Catch and log errors
					try {
						onSuperEnd(start, entity);

					} catch (final Throwable t) {
						Common.error(t, "Error while beast " + name + " was performing a super attack");
					}

					superAttackTasks.get(arena.getName()).cancel();
					superAttackTasks.remove(arena.getName());
					return;
				}

				// Catch and log errors
				try {
					final String sound = getTickSound();

					onSuperTick(start, entity);

					// Play tick sound
					if (sound != null)
						SkyGiantsPlugin.getCompatibility().playSound(null, start, sound);

				} catch (final Throwable t) {
					Common.error(t, "Error while beast " + name + " was ticking a super attack");
				}

				timer++;
			}

		}.runTaskTimer(SkyGiantsPlugin.getInstance(), 0, 10));
	}

	/**
	 * Ticks the indicator for the super attack
	 *
	 * @param start
	 * @param entity
	 */
	protected void onSuperTick(final Location start, final Creature entity) {
	}

	/**
	 * Get the sound that plays when the beast's super ticks, in format 'sound volume pitch',
	 * none by default
	 *
	 * @return
	 */
	protected String getTickSound() {
		return null;
	}

	/**
	 * Performs the super attack when the indicator ticking ends
	 *
	 * @param start
	 * @param entity
	 */
	protected void onSuperEnd(final Location start, final Creature entity) {
	}

	// -----------------------------------------------------------------------------------
	// Static
	// -----------------------------------------------------------------------------------

	/**
	 * Registers a new beast type
	 *
	 * @param beast
	 */
	public static void registerBeast(final Beast<?> beast) {
		for (final Beast<?> other : beasts)
			Valid.checkBoolean(!other.getName().equals(beast.getName()), "Attempt to register new beast with existing name " + beast.name);

		beasts.add(beast);
	}

	/**
	 * Reloads the configuration for all the registered beasts
	 */
	public static void reloadBeasts() {
		for (final Beast<?> beast : beasts)
			beast.reload();
	}

	/**
	 * @return A random beast from the registered beasts
	 */
	public static Beast<?> getRandomBeast() {
		final List<Beast<?>> enabledBeasts = new ArrayList<>();

		for (final Beast<?> beast : beasts)
			if (beast.enabled)
				enabledBeasts.add(beast);

		return RandomUtil.nextItem(enabledBeasts);
	}
}
