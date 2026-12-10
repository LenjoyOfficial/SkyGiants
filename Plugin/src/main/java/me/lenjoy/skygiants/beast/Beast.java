package me.lenjoy.skygiants.beast;

import java.util.ArrayList;
import java.util.List;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaTeam;
import me.lenjoy.skygiants.settings.Messages;
import me.lenjoy.skygiants.util.Constants;
import org.bukkit.Location;
import org.bukkit.entity.Creature;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Guardian;
import org.bukkit.entity.Horse;
import org.bukkit.entity.IronGolem;
import org.bukkit.entity.Player;
import org.bukkit.entity.Spider;
import org.bukkit.entity.Witch;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.RandomUtil;
import org.mineacademy.fo.ReflectionUtil;
import org.mineacademy.fo.SerializeUtil;
import org.mineacademy.fo.Valid;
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

	private static final List<Beast<?>> enabledBeasts = new ArrayList<>();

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
	@Getter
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
				final Class<Object> nmsClass = ReflectionUtil.lookupClass(entityClassPath.replace("{version}", SkyGiantsPlugin.getNmsVersion()));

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
	 * Called when a beast entity dies
	 *
	 * @param entity
	 * @param killer
	 */
	public abstract void onDeath(final Creature entity, final ArenaTeam killer);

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
	 * Creates and starts a new super attack for this beast
	 *
	 * @param arena
	 * @param start
	 * @return
	 */
	public BukkitTask createSuperAttack(final Arena arena, final Location start) {
		return new SuperAttackRunnable(arena, start).runTaskTimer(SkyGiantsPlugin.getInstance(), 0, 10);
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

		if (beast.enabled)
			enabledBeasts.add(beast);
	}

	/**
	 * Reloads the configuration for all the registered beasts
	 */
	public static void reloadBeasts() {
		enabledBeasts.clear();

		for (final Beast<?> beast : beasts) {
			beast.reload();
			if (beast.enabled)
				enabledBeasts.add(beast);
		}
	}

	/**
	 * @return A random beast from the registered beasts
	 */
	public static Beast<?> getRandomBeast() {
		return RandomUtil.nextItem(enabledBeasts);
	}

	// -----------------------------------------------------------------------------------
	// Classes
	// -----------------------------------------------------------------------------------

	public class SuperAttackRunnable extends BukkitRunnable {

		private final Arena arena;
		private final T entity;
		private final Location start;
		private int timer = 0;

		public SuperAttackRunnable(final Arena arena, final Location start) {
			this.arena = arena;
			this.entity = (T) arena.getCurrentBeast().getEntity();
			this.start = start;
		}

		@Override
		public void run() {
			if (timer >= indicatorTicksBeforeSuper) {

				// Catch and log errors
				try {
					onSuperEnd(start, entity);

				} catch (final Throwable t) {
					Common.error(t, "Error while beast " + name + " was performing a super attack");
				}

				arena.getCurrentBeast().cancelSuperAttack();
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
	}
}
