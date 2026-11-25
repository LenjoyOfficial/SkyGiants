package me.lenjoy.skygiants.beast;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.Arena;
import me.lenjoy.skygiants.model.ArenaJoinMode;
import me.lenjoy.skygiants.model.ArenaPlayer;
import me.lenjoy.skygiants.model.ArenaTeam;
import me.lenjoy.skygiants.util.Constants;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.RandomUtil;
import org.mineacademy.fo.model.SimpleTime;
import org.mineacademy.fo.model.Tuple;
import org.mineacademy.fo.remain.CompMetadata;
import org.mineacademy.fo.remain.CompParticle;
import org.mineacademy.fo.remain.CompSound;
import org.mineacademy.fo.remain.Remain;

final class Centaur extends Beast<Horse> {

	private SimpleTime stunDuration;

	private String stunMessage;

	private CompParticle stunParticle;

	Centaur() {
		super("Centaur", EntityType.HORSE, "me.lenjoy.skygiants.comp.{version}.beast.EntityCentaur");

		registerBeast(this);
	}

	/**
	 * @see Beast#onLoadBeast()
	 */
	@Override
	protected void onLoadBeast() {
		this.stunDuration = getTime("Stun.Duration");
		this.stunMessage = getString("Stun.Message");
		this.stunParticle = get("Stun.Particle", CompParticle.class);
	}

	/**
	 * @see me.lenjoy.skygiants.beast.Beast#onSpawn(org.bukkit.entity.Creature, me.lenjoy.skygiants.model.Arena)
	 */
	@Override
	protected void onSpawn(final Horse entity, final Arena arena) {
		entity.setColor(Horse.Color.WHITE);
		entity.setStyle(Horse.Style.NONE);

		try {
			entity.setVariant(Horse.Variant.HORSE);
		} catch (final Throwable t) {
			// Newer MC
		}

		super.onSpawn(entity, arena);
	}

	/**
	 * @see me.lenjoy.skygiants.beast.Beast#onDeath(org.bukkit.entity.Creature, me.lenjoy.skygiants.model.ArenaTeam)
	 */
	@Override
	public void onDeath(final Creature entity, final ArenaTeam killer) {
		CompSound.ENTITY_HORSE_DEATH.play(entity.getLocation());
	}

	/**
	 * @see me.lenjoy.skygiants.beast.Beast#attackPlayer(org.bukkit.entity.Creature, org.bukkit.entity.Player)
	 */
	@Override
	public void attackPlayer(final Creature entity, final Player player) {
		final Location location = entity.getLocation();
		final Horse horse = (Horse) entity;

		SkyGiantsPlugin.getCompatibility().setStanding(horse, true);
		CompSound.ENTITY_HORSE_ANGRY.play(location, 1, 1);

		Common.runLater(20, () -> stun(horse, location));
	}

	/*
	 * Makes the beast stun players around it
	 */
	private void stun(final Horse horse, final Location location) {
		final int distance = getAttackDistance();

		SkyGiantsPlugin.getCompatibility().setStanding(horse, false);
		CompSound.ENTITY_PLAYER_BIG_FALL.play(horse.getLocation(), 1, 0.5F);

		for (int i = 0; i < 40; i++)
			CompParticle.CLOUD.spawn(location.clone().add(RandomUtil.nextBetweenDouble(-distance, distance), 0, RandomUtil.nextBetweenDouble(-distance, distance)),
					0, 0, 0, 1, 0, 0, null);

		final List<Player> stunnedPlayers = new ArrayList<>();

		for (final Entity nearby : horse.getNearbyEntities(distance, 1, distance))
			if (nearby instanceof Player) {
				final Player other = (Player) nearby;
				ArenaPlayer cache = ArenaPlayer.getCache(other);
				if (cache.getIngameStats().isDead() || cache.getMode() != ArenaJoinMode.PLAYING)
					continue;

				stunnedPlayers.add(other);
				Remain.sendTitle(other, 0, 40, 0, "", "&c&lYOU'VE BEEN STUNNED!");

				CompMetadata.setTempMetadata(other, Constants.Metadata.STUNNED_TAG);
				Common.runLater(40, () -> CompMetadata.removeTempMetadata(other, Constants.Metadata.STUNNED_TAG));
			}

		Common.runTimer(1, new StunRunnable(stunnedPlayers));
	}

	/**
	 * @see me.lenjoy.skygiants.beast.Beast#onSuperTick(org.bukkit.Location, org.bukkit.entity.Creature)
	 */
	@Override
	protected void onSuperTick(final Location start, final Creature entity) {
		for (int i = 0; i < 20; i++)
			CompParticle.EXPLOSION_NORMAL.spawn(start.clone().add(RandomUtil.nextBetweenDouble(-1.5, 1.5), 0, RandomUtil.nextBetweenDouble(-1.5, 1.5)),
					0, 0.1, 0, 1D, 0, 0, null);
	}

	/**
	 * @see me.lenjoy.skygiants.beast.Beast#getTickSound()
	 */
	@Override
	protected String getTickSound() {
		return "UI_BUTTON_CLICK 1 1.5";
	}

	/**
	 * @see me.lenjoy.skygiants.beast.Beast#onSuperEnd(org.bukkit.Location, org.bukkit.entity.Creature)
	 */
	@Override
	protected void onSuperEnd(final Location start, final Creature entity) {
		SkyGiantsPlugin.getCompatibility().spawnCentaurCreeper(start);
	}

	// -----------------------------------------------------------------------------------
	// Runnables
	// -----------------------------------------------------------------------------------

	/**
	 * The runnable that stuns the player
	 */
	private static final class StunRunnable extends BukkitRunnable {

		private final List<Tuple<Player, Location>> stunnedPlayers;
		private int timer = 0;

		private StunRunnable(final List<Player> stunnedPlayers) {
			this.stunnedPlayers = Common.convert(stunnedPlayers, player -> new Tuple<>(player, findHighestBelowPlayer(player.getLocation())));
		}

		/*
		 * Searches for the highest non-air block below the given location
		 */
		private Location findHighestBelowPlayer(final Location location) {
			final World world = location.getWorld();

			for (int y = location.getBlockY(); y >= 0; y--) {
				final Block block = world.getBlockAt(location.getBlockX(), y, location.getBlockZ());

				if (block.getType().isSolid()) {
					location.setY(y + 1);

					return location;
				}
			}

			return null;
		}

		@Override
		public void run() {
			if (this.timer >= 40) {
				cancel();
				return;
			}

			for (final Tuple<Player, Location> tuple : this.stunnedPlayers) {
				final Player player = tuple.getKey();
				final ArenaPlayer cache = ArenaPlayer.getCache(player);
				final Location loc = tuple.getValue();
				if (loc == null)
					continue;

				if (!cache.getIngameStats().isDead())
					player.teleport(loc);

				if (RandomUtil.chanceD(0.2)) {
					final Location clone = loc.clone().add(RandomUtil.nextBetweenDouble(-0.5, 0.5), RandomUtil.nextBetweenDouble(0, 2), RandomUtil.nextBetweenDouble(-0.5, 0.5));

					CompParticle.FIREWORKS_SPARK.spawn(clone, 0, 0, 0, 1, 0, 0, null);
				}
			}

			this.timer++;
		}
	}
}
