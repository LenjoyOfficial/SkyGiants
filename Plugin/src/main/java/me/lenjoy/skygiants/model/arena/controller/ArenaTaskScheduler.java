package me.lenjoy.skygiants.model.arena.controller;

import java.util.List;
import java.util.Objects;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.UUID;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.beast.Beast;
import me.lenjoy.skygiants.comp.Compatibility;
import me.lenjoy.skygiants.model.SGTeam;
import me.lenjoy.skygiants.model.TeamLocationType;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaPlayer;
import me.lenjoy.skygiants.model.arena.ArenaTeam;
import me.lenjoy.skygiants.model.arena.countdown.ArenaBeastCountdown;
import me.lenjoy.skygiants.model.arena.countdown.ArenaHeartbeat;
import me.lenjoy.skygiants.model.arena.countdown.ArenaStartCountdown;
import me.lenjoy.skygiants.model.arena.countdown.ArenaWarmupCountdown;
import me.lenjoy.skygiants.settings.Settings;
import me.lenjoy.skygiants.settings.Sounds;
import org.bukkit.Location;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Giant;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.RandomUtil;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.collection.StrictMap;
import org.mineacademy.fo.collection.StrictSet;
import org.mineacademy.fo.remain.CompParticle;

import lombok.Getter;

// TODO one common method for all countdowns, like startCountdown(CountdownType type) and stopCountdown(CountdownType type) to avoid code duplication
public class ArenaTaskScheduler {

	private static final Compatibility COMP = SkyGiantsPlugin.getCompatibility();

	private Arena arena;

	@Getter
	private ArenaStartCountdown startCountdown;
	@Getter
	private ArenaWarmupCountdown warmupCountdown;
	@Getter
	private ArenaHeartbeat heartbeat;
	@Getter
	private ArenaBeastCountdown beastCountdown;

	public ArenaTaskScheduler(final Arena arena) {
		this.arena = arena;
	}

	public boolean shouldShortenStartCountdown() {
		return startCountdown != null && startCountdown.getTimeLeft() > Settings.Lobby.FULL_LOBBY_COUNTDOWN;
	}

	public void startLobbyCountdown() {
		if (startCountdown != null)
			Common.log("Start countdown is already running in arena " + arena.getName() + "!");

		startCountdown = new ArenaStartCountdown(arena, false);
		startCountdown.launch();
	}

	public void startFullLobbyCountdown() {
		if (startCountdown != null)
			Common.log("Start countdown is already running in arena " + arena.getName() + "!");

		startCountdown.cancel();
		startCountdown = new ArenaStartCountdown(arena, true);
		startCountdown.launch();
	}

	public void stopStartCountdown() {
		if (startCountdown == null)
			return;
		if (startCountdown.isRunning())
			startCountdown.cancel();

		startCountdown = null;
	}

	// -----------------------------------------------------------------------------------
	// Ingame
	// -----------------------------------------------------------------------------------

	public void startWarmupCountdown() {
		Valid.checkBoolean(warmupCountdown == null || !warmupCountdown.isRunning(), "Warmup countdown is already running in " + arena.getName() + "!");

		warmupCountdown = new ArenaWarmupCountdown(arena);
		warmupCountdown.launch();
	}

	public void stopWarmupCountdown() {
		if (warmupCountdown == null)
			return;
		if (warmupCountdown.isRunning())
			warmupCountdown.cancel();

		warmupCountdown = null;
	}

	public void startHeartbeat() {
		Valid.checkBoolean(heartbeat == null || !heartbeat.isRunning(), "Heartbeat is already running in " + arena.getName() + "!");

		heartbeat = new ArenaHeartbeat(arena);
		heartbeat.launch();
	}

	public void stopHeartbeat() {
		if (heartbeat == null)
			return;
		if (heartbeat.isRunning())
			heartbeat.cancel();

		heartbeat = null;
	}

	public void startBeastCountdown() {
		Valid.checkBoolean(beastCountdown == null || !beastCountdown.isRunning(), "Beast countdown is already running in " + arena.getName() + "!");

		beastCountdown = new ArenaBeastCountdown(arena);
		beastCountdown.launch();
	}

	public void stopBeastCountdown() {
		if (beastCountdown == null)
			return;
		if (beastCountdown.isRunning())
			beastCountdown.cancel();

		beastCountdown = null;
	}

	// -----------------------------------------------------------------------------------
	// Watchers
	// -----------------------------------------------------------------------------------

	private final StrictMap<WatcherType, BukkitTask> watchers = new StrictMap<>();

	public void startWatcher(final WatcherType type) {
		if (watchers.containsKey(type)) {
			Common.log("Watcher " + type + " is already running in arena " + arena.getName() + "!");
			return;
		}

		switch (type) {
			case PLAYERS_AROUND_BEAST:
				final Beast<?> beast = arena.getCurrentBeast().getBeast();
				watchers.put(type, new PlayersAroundBeastWatcher().runTaskTimer(SkyGiantsPlugin.getInstance(), beast.getTimeBetweenAttacks(), beast.getTimeBetweenAttacks()));
				break;

			case PLAYERS_AROUND_GIANTS:
				watchers.put(type, new PlayersAroundGiantsWatcher().runTaskTimer(SkyGiantsPlugin.getInstance(), 0, 5 * 20));
				break;

			case INVISIBLE_PLAYERS:
				watchers.put(type, new InvisiblePlayersWatcher().runTaskTimer(SkyGiantsPlugin.getInstance(), 0, 5));
				break;
		}
	}

	public void cancelWatcher(final WatcherType type) {
		if (!watchers.containsKey(type))
			return;

		watchers.get(type).cancel();
		watchers.remove(type);
	}

	public void cancelWatchers() {
		for (final BukkitTask task : watchers.values())
			task.cancel();

		watchers.clear();
	}

	// -----------------------------------------------------------------------------------
	// Classes
	// -----------------------------------------------------------------------------------

	public enum WatcherType {
		PLAYERS_AROUND_BEAST,
		PLAYERS_AROUND_GIANTS,
		INVISIBLE_PLAYERS
	}

	/**
	 * A repeating task that watches players around the beast
	 */
	private final class PlayersAroundBeastWatcher extends BukkitRunnable {

		private final Creature beastEntity = arena.getCurrentBeast().getEntity();
		private final Location location = beastEntity.getLocation();
		private int attacked = 0;

		@Override
		public void run() {
			if (arena.getCurrentBeast() == null || !arena.hasStarted()) {
				cancel();
				return;
			}

			final Beast<?> beast = arena.getCurrentBeast().getBeast();
			final SortedSet<Player> sorted = new TreeSet<>((first, second) -> {
				final Double firstDistance = first.getLocation().distanceSquared(location);
				final Double secondDistance = second.getLocation().distanceSquared(location);

				return firstDistance.compareTo(secondDistance);
			});

			// Select alive players out of nearby entities
			for (final Player player : arena.getAlivePlayers())
				if (player.getLocation().distanceSquared(location) <= beast.getAttackDistance() * beast.getAttackDistance())
					sorted.add(player);

			if (!sorted.isEmpty()) {
				// The TreeSet automatically sorts the players by their distance to the beast
				final Player nearest = sorted.first();

				arena.storeAttacker(nearest, beastEntity);
				COMP.turnTowards(beastEntity, nearest);

				if (attacked++ == beast.getAttacksBeforeSuper()) {
					arena.getCurrentBeast().superAttack(nearest);
					attacked = 0;

				} else
					beast.attackPlayer(beastEntity, nearest);
			}
		}
	}

	/**
	 * A repeating task that watches players around the teams' giants
	 */
	private final class PlayersAroundGiantsWatcher extends BukkitRunnable {

		@Override
		public void run() {
			if (!arena.hasStarted()) {
				cancel();

				return;
			}

			teamLoop:
			for (final SGTeam team : arena.getSettings().getTeams()) {
				final ArenaTeam ingameTeam = arena.getTeamStatistics(team);
				final Giant giant = ingameTeam.getGiant();

				if (!ingameTeam.isEliminated() && giant != null) {
					final List<Entity> nearbyEntities = ingameTeam.getGiantRegion().getEntities();
					final List<Player> teamPlayers = ingameTeam.getPlayers();

					for (final Player player : arena.getAlivePlayers()) {
						if (nearbyEntities.contains(player) && !teamPlayers.contains(player)) {

							// Make the giant jump
							giant.setVelocity(new Vector(0, 1.3, 0));
							COMP.playSound(null, giant.getLocation(), Sounds.INGAME_GIANT_JUMP);

							for (int i = 0; i < 40; i++) {
								final Location location = arena.getSettings().getTeamLocation(team, TeamLocationType.GIANT).clone()
										.add(RandomUtil.nextBetweenDouble(-5, 5), 0, RandomUtil.nextBetweenDouble(-5, 5));

								CompParticle.CLOUD.spawn(location, 0, 0, 0, 0D, 0, 0, null);
							}

							// Damage nearby players after a little delay
							Common.runLater(30, () -> damageNearbyPlayers(ingameTeam, giant));

							continue teamLoop;
						}
					}
				}
			}
		}

		private void damageNearbyPlayers(final ArenaTeam team, final Giant giant) {
			if (!arena.isEnding()) {
				final List<Player> teamPlayers = team.getPlayers();
				final List<Entity> nearbyEntities = team.getGiantRegion().getEntities();

				for (final Player otherPlayer : arena.getAlivePlayers())
					if (!teamPlayers.contains(otherPlayer) && nearbyEntities.contains(otherPlayer))
						otherPlayer.damage(RandomUtil.nextBetween(2, 3), giant);

				COMP.playSound(null, giant.getLocation(), Sounds.INGAME_GIANT_FALL);
			}
		}
	}

	/**
	 * A repeating task that watches invisible players and updates their armor visilibity
	 */
	private final class InvisiblePlayersWatcher extends BukkitRunnable {

		/**
		 * The invisible players, stored here to only hide and show their armor once
		 */
		final StrictSet<UUID> invisiblePlayers = new StrictSet<>();

		@Override
		public void run() {
			if (!arena.hasStarted()) {
				cancel();

				return;
			}

			for (final Player player : arena.getAlivePlayers()) {
				final ArenaPlayer ingameData = arena.getIngameData(player);

				if (player.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
					if (!invisiblePlayers.contains(player.getUniqueId())) {
						invisiblePlayers.add(player.getUniqueId());

						// Hide player's armor from others
						final List<SGTeam> teams = arena.getSettings().getTeams();

						teams.remove(Objects.requireNonNull(ingameData.getAssignedTeam()).getTeam());

						for (final SGTeam team : teams) {
							final ArenaTeam ingameTeam = arena.getTeamStatistics(team);

							for (final Player teamPlayer : ingameTeam.getPlayers())
								arena.getIngameData(teamPlayer).hideArmor(ingameData);
						}
					}

					// Spawn footsteps to indicate where they are
					if (player.isOnGround())
						CompParticle.FOOTSTEP.spawn(player.getLocation(), 0.1, 0, 0.1, 1, 1, 0, null);

				} else if (invisiblePlayers.contains(player.getUniqueId())) {
					// Show the player's armor again
					for (final Player otherPlayer : arena.getAllPlayers())
						arena.getIngameData(otherPlayer).showArmor(ingameData);

					invisiblePlayers.remove(player.getUniqueId());
				}
			}
		}
	}
}
