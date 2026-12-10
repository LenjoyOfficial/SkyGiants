package me.lenjoy.skygiants.model.arena;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.destroystokyo.paper.event.entity.WitchConsumePotionEvent;
import com.destroystokyo.paper.event.entity.WitchReadyPotionEvent;
import io.papermc.paper.event.entity.ElderGuardianAppearanceEvent;
import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.comp.Compatibility;
import me.lenjoy.skygiants.model.ArenaJoinMode;
import me.lenjoy.skygiants.model.ArenaLocationType;
import me.lenjoy.skygiants.model.ArenaPipelineEndException;
import me.lenjoy.skygiants.model.ArenaRegistry;
import me.lenjoy.skygiants.model.PlayerState;
import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.model.SGTeam;
import me.lenjoy.skygiants.model.arena.animation.RampageTitleAnimation;
import me.lenjoy.skygiants.model.arena.animation.RespawnTitleAnimation;
import me.lenjoy.skygiants.model.arena.hologram.WantedHologram;
import me.lenjoy.skygiants.model.ore.Ore;
import me.lenjoy.skygiants.settings.Messages;
import me.lenjoy.skygiants.settings.Settings;
import me.lenjoy.skygiants.settings.Sounds;
import me.lenjoy.skygiants.util.ArenaUtil;
import me.lenjoy.skygiants.util.Constants;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Giant;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.MathUtil;
import org.mineacademy.fo.Messenger;
import org.mineacademy.fo.PlayerUtil;
import org.mineacademy.fo.RandomUtil;
import org.mineacademy.fo.annotation.AutoRegister;
import org.mineacademy.fo.model.Countdown;
import org.mineacademy.fo.model.Replacer;
import org.mineacademy.fo.remain.CompAttribute;
import org.mineacademy.fo.remain.CompMetadata;
import org.mineacademy.fo.remain.CompParticle;
import org.mineacademy.fo.remain.CompSound;
import org.mineacademy.fo.remain.Remain;

@AutoRegister
public final class ArenaListener implements Listener {

	private static final Compatibility COMP = SkyGiantsPlugin.getCompatibility();

	public ArenaListener() {
		registerCompatible("io.papermc.paper.event.entity.ElderGuardianAppearanceEvent", new ElderGuardianAppearanceListener());
		registerCompatible("com.destroystokyo.paper.event.entity.WitchConsumePotionEvent", new WitchConsumePotionListener());
		registerCompatible("com.destroystokyo.paper.event.entity.WitchReadyPotionEvent", new WitchReadyPotionListener());
	}

	/**
	 * Registers the event listener if the event exists in the running MC version
	 *
	 * @param className
	 * @param listener
	 */
	private void registerCompatible(final String className, final Listener listener) {
		try {
			Class.forName(className);

			Common.registerEvents(listener);

		} catch (final ClassNotFoundException ex) {
			// Do nothing, event doesn't exist
		}
	}

	// ----------------------------------------------------------------------------------
	// Player related events
	// ----------------------------------------------------------------------------------

	/**
	 * Unloads cached player data on quitting
	 *
	 * @param event
	 */
	@EventHandler
	public void removeData(final PlayerQuitEvent event) {
		final Player player = event.getPlayer();
		final SGPlayer cache = SGPlayer.getCache(player);
		final Arena arena = cache.getArena();

		if (arena != null)
			arena.leavePlayer(player);

		cache.removeFromMemory();
	}

	/**
	 * Handles player damage
	 *
	 * @param event
	 */
	@EventHandler
	public void onEntityDamage(final EntityDamageEvent event) {
		final Entity victim = event.getEntity();

		if (victim instanceof Player) {
			final Player playerVictim = (Player) victim;
			final Arena arena = SGPlayer.getArena(playerVictim);

			if (arena == null)
				return;

			final ArenaPlayer ingameData = arena.getIngameData(playerVictim);

			if (!arena.hasStarted() || ingameData.isDead()) {
				event.setCancelled(true);

				return;
			}

			// The player died or fell into the void
			if (event.getCause() == EntityDamageEvent.DamageCause.VOID || event.getFinalDamage() >= Remain.getHealth(playerVictim)) {

				// Don't let the victim die
				event.setCancelled(true);

				// If the victim is a spectator, teleport them back to the center
				if (ingameData.isDead() || ingameData.getMode() == ArenaJoinMode.SPECTATING) {
					victim.teleport(arena.getSettings().getArenaLocation(ArenaLocationType.SPECTATOR));
					COMP.setFlying(playerVictim, true);

					return;
				}

				// Try to get the killer from the player's metadata
				Entity killer = null;

				if (CompMetadata.hasTempMetadata(victim, Constants.Metadata.LAST_ATTACKER_TAG))
					killer = Remain.getEntity((UUID) CompMetadata.getTempMetadata(victim, Constants.Metadata.LAST_ATTACKER_TAG).value());

				final boolean canRespawn = arena.canPlayerRespawn(ingameData);

				// Give rewards to the killer if it was a player
				if (killer instanceof Player) {
					final Player playerKiller = (Player) killer;
					final ArenaPlayer killerData = arena.getIngameData(playerKiller);
					if (killerData == null) {
						Common.log("&cUNEXPECTED: Killer of " + playerVictim.getName() + " is " + playerKiller.getName() + " but killer is not playing the same arena");

						event.setCancelled(true);
						return;
					}

					// final int kills = CompMetadata.getTempMetadata(playerKiller, Constants.Metadata.ONE_ROUND_KILLS).asInt() + 1;
					final int kills = killerData.getOneRoundKills() + 1;
					final boolean isWanted = Settings.Ingame.Rampage.ENABLED && kills >= Settings.Ingame.Rampage.KILLS_TO_GET_WANTED;

					COMP.playSound(playerKiller, Sounds.INGAME_KILL);

					// Make killer wanted if they have reached the required kills
					if (isWanted && killerData.getWantedHologram() == null) {
						final WantedHologram hologram = new WantedHologram(playerKiller);

						//Common.runLater(2, () -> hologram.hide(playerKiller));
						hologram.spawn();
						hologram.hideFrom(playerKiller);
						killerData.setWantedHologram(hologram);

						// Fancy effects
						CompSound.ENTITY_ENDER_DRAGON_GROWL.play(playerKiller, 1, 1);
						CompParticle.FLAME.spawn(victim.getLocation(), 0.5, 1, 0.5, 1, 15, 1, null);
						new RampageTitleAnimation(playerKiller).launch(false);
					}

					// final int victimKills = CompMetadata.getTempMetadata(victim, Constants.Metadata.ONE_ROUND_KILLS).asInt();
					final int victimKills = ingameData.getOneRoundKills();
					final boolean isVictimWanted = Settings.Ingame.Rampage.ENABLED && victimKills >= Settings.Ingame.Rampage.KILLS_TO_GET_WANTED;

					// Increase kills in the whole game and since last respawn
					killerData.increaseKills(!canRespawn, isVictimWanted);
					killerData.setOneRoundKills(kills);
					// CompMetadata.setTempMetadata(playerKiller, Constants.Metadata.ONE_ROUND_KILLS, kills);

					// Give rewards to the killer
					final int reward = !isWanted && isVictimWanted ? 400 : 250;
					final int removed = Settings.Ingame.Death.STEAL_VICTIM_GOLD ? ingameData.removeGameGold(reward) : reward;

					killerData.addGameGold(removed);

					// Inform the killer about the rewards, with the variables replaced with the victim's data
					arena.getBroadcaster().tell(playerKiller, true,
							arena.getBroadcaster().replaceVariables(playerVictim,
									Replacer.replaceArray(isWanted ? Messages.Ingame.Death.GOT_GOLD_AS_WANTED : Messages.Ingame.Death.GOT_GOLD,
											"victim", victim.getName(),
											"gold", removed)));
				}

				// Reset the victim's spectators
				for (final ArenaPlayer spectatorCache : arena.getPlayers(ArenaJoinMode.SPECTATING)) {
					final Player spectator = spectatorCache.getPlayer().getPlayer();

					if (spectator.getSpectatorTarget() != null && spectator.getSpectatorTarget().getName().equals(victim.getName())) {
						spectatorCache.resetSpectating();
						spectator.teleport(arena.getSettings().getArenaLocation(ArenaLocationType.SPECTATOR));
					}
				}

				ingameData.increaseDeaths();

				// Reset the kills the victim got since their last respawn
				ingameData.setOneRoundKills(0);

				// Remove wanted hologram from victim
				ingameData.removeWantedHologram();

				if (canRespawn) {
					// Don't let victims carry items on their cursor when they die
					playerVictim.getInventory().addItem(playerVictim.getItemOnCursor());
					playerVictim.setItemOnCursor(null);
					playerVictim.setSprinting(false);

					for (final PotionEffect potion : playerVictim.getActivePotionEffects())
						playerVictim.removePotionEffect(potion.getType());

					playerVictim.teleport(arena.getSettings().getArenaLocation(ArenaLocationType.SPECTATOR));

					ingameData.getPlayer().storeLastState(Constants.State.BEFORE_DEATH, new PlayerState(playerVictim));
					ingameData.setDead(true);

					arena.broadcastDeathMessage(playerVictim, killer, event.getCause(), false);

					for (final Player otherPlayer : arena.getAllPlayers())
						otherPlayer.hidePlayer(playerVictim);

					PlayerUtil.normalize(playerVictim, true);
					playerVictim.setGameMode(GameMode.ADVENTURE);
					playerVictim.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 999999, 1, false, true));
					playerVictim.setAllowFlight(true);
					playerVictim.setVelocity(new Vector(0, 0, 0));
					playerVictim.updateInventory();
					playerVictim.closeInventory();

					ArenaUtil.addBlindnessEffect(playerVictim);
					COMP.playSound(playerVictim, Sounds.INGAME_DEATH);

					int respawnTime = Settings.Ingame.Death.DEFAULT_RESPAWN_TIME;

					// Increase respawn time
					if (Settings.Ingame.Death.INCREASE_RESPAWN_TIME_BY != -1) {
						final int bonus = ingameData.getBonusRespawnTime();

						respawnTime += bonus;
						ingameData.increaseRespawnTime();
					}

					final int finalRespawnTime = respawnTime;

					try {
						arena.onPlayerDeathCanRespawn(playerVictim, killer, event);

					} catch (final ArenaPipelineEndException e) {
						// Returned
					}

					new RespawnTimer(arena, arena.getState() == Arena.ArenaState.WARMUP ? 0 : finalRespawnTime, playerVictim).launch();

				} else {
					final ArenaTeam team = Objects.requireNonNull(ingameData.getAssignedTeam(), "Player " + playerVictim.getName() + " team is null");

					try {
						arena.onPlayerFinalDeath(playerVictim, killer, event);

					} catch (final ArenaPipelineEndException e) {
						// Returned
					}

					// victimCache.getIngameStats().setArenaTeam(null);
					arena.broadcastDeathMessage(playerVictim, killer, event.getCause(), true);
					arena.leavePlayer(playerVictim, true);

					if (team.getPlayers().isEmpty())
						arena.eliminateTeam(team);

					// End the game if there's only one team left alive
					final List<ArenaTeam> aliveTeams = arena.getAliveTeams();

					if (aliveTeams.size() == 1)
						arena.endGame(true);
				}

				try {
					arena.onPlayerDeath(playerVictim, killer, event);

				} catch (final ArenaPipelineEndException e) {
					// Returned
				}

			} else {
				if (ingameData.getMode() == ArenaJoinMode.SPECTATING) {
					switch (event.getCause()) {
						case FIRE:
						case FIRE_TICK:
							victim.setFireTicks(0);

						case ENTITY_EXPLOSION:
						case BLOCK_EXPLOSION:
						case PROJECTILE:
						case LIGHTNING:
							event.setCancelled(true);
					}

				} else if (ingameData.getMode() == ArenaJoinMode.PLAYING)
					try {
						arena.onPlayerDamage(playerVictim, event);

					} catch (final ArenaPipelineEndException e) {
						// Returned
					}
			}

		} else if (isGiant(victim)) {
			// Prevent giant from taking damage from fall damage
			if (event.getCause() == EntityDamageEvent.DamageCause.FALL)
				event.setCancelled(true);

		} else if (isBeast(victim)) {
			// Let these causes damage the beast
			switch (event.getCause()) {
				case ENTITY_ATTACK:
				case ENTITY_SWEEP_ATTACK:
				case PROJECTILE:
				case THORNS:
				case FIRE:
					break;

				default:
					event.setCancelled(true);
			}
		}
	}

	/**
	 * Handles players or entities attacking other players or entities
	 *
	 * @param event
	 */
	@EventHandler(priority = EventPriority.LOW)
	public void onEntityAttackEntity(final EntityDamageByEntityEvent event) {
		final Entity entity = event.getEntity();

		if (!(entity instanceof LivingEntity))
			return;

		final Entity damager = event.getDamager();
		final Player attacker = getPlayerFromEntity(damager);

		// Attacker is a player
		if (attacker != null) {
			final Arena arena = SGPlayer.getArena(attacker);
			if (arena == null)
				return;

			final ArenaPlayer ingameData = arena.getIngameData(attacker);

			// Don't allow players to attack during spectating or respawning
			if (ingameData.getMode() == ArenaJoinMode.SPECTATING || ingameData.isDead()) {
				event.setCancelled(true);
				return;
			}

			// Don't allow stunned players to attack
			if (ingameData.isStunned()) {
				event.setCancelled(true);
				return;
			}

			// Player attacked another player
			final ArenaTeam attackerTeam = ingameData.getAssignedTeam();
			if (entity instanceof Player) {
				final Player victim = (Player) entity;
				final ArenaPlayer victimData = arena.getIngameData(victim);

				if (victimData == null)
					return;

				// Cancel if the arena is not ingame, if the players are in the same team or if PvP is not allowed during warmup
				if (!arena.hasStarted() || Objects.equals(attackerTeam, victimData.getAssignedTeam()) || (arena.getState() == Arena.ArenaState.WARMUP && !arena.getGroup().canPvPDuringWarmup())) {
					event.setCancelled(true);
					return;
				}

				// Play a ding sound when the attacker shot the victim
				if (event.getDamager() instanceof Arrow)
					SkyGiantsPlugin.getCompatibility().playSound(attacker, "ENTITY_EXPERIENCE_ORB_PICKUP");

				arena.storeAttacker(victim, attacker);

				// Remove invisibility from the victim
				if (Settings.Ingame.Potions.HIDE_INVIS_PLAYER_ARMOR && victim.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
					final ArenaTeam team = Objects.requireNonNull(attackerTeam);

					// Reveal the player only for the attacker's team
					if (Settings.Ingame.Potions.SHOW_HIT_INVIS_ONLY_TO_TEAM) {
						for (final Player teamPlayer : team.getPlayers()) {
							final ArenaPlayer teamCache = arena.getIngameData(teamPlayer);

							teamCache.showArmor(victimData);
						}

					} else
						// Reveal the player for everybody
						for (final ArenaPlayer player : arena.getPlayers(null))
							player.showArmor(victimData);

					// Show the player to spectators in every case
					for (final ArenaPlayer spectator : arena.getPlayers(ArenaJoinMode.SPECTATING))
						spectator.showArmor(victimData);
				}

				try {
					arena.onPvP(victim, attacker, event);

				} catch (final ArenaPipelineEndException e) {
					// Returned
				}

			} else if (entity instanceof Giant && isGiant(entity)) {
				final Giant giant = (Giant) entity;
				final Arena giantArena = ArenaRegistry.findArena(CompMetadata.getTempMetadata(giant, Constants.Metadata.ARENA_GIANT_TAG).asString());

				// Shouldn't be happening but just in case
				if (giantArena == null)
					return;

				if (!giantArena.equals(arena) || arena.isEnding()) {
					event.setCancelled(true);
					return;
				}

				final ArenaTeam giantTeam = arena.getGiantsTeam(giant);

				// Prevent players attacking their own giants
				if (giantTeam.equals(attackerTeam)) {
					event.setCancelled(true);
					return;
				}

				try {
					arena.onGiantDamage(giant, attacker, event);

				} catch (final ArenaPipelineEndException e) {
					// Returned
				}

				final int health = (int) (Remain.getHealth(giant) - event.getFinalDamage());
				final int maxHealth = CompAttribute.MAX_HEALTH.get(giant).intValue();

				// Display the giant's health to the attacker
				arena.getBroadcaster().tellProgress(attacker, Messages.Ingame.Giant.GIANT_ATTACKING_PROGRESS, MathUtil.percent(health, maxHealth),
						message -> Replacer.replaceArray(message,
								"giantHealth", health,
								"maxGiantHealth", maxHealth));

				arena.storeAttacker(giant, attacker);
				ingameData.addGiantDamage((int) event.getFinalDamage());

				// Notify the giant's team about the attack
				if (!CompMetadata.hasTempMetadata(giant, Constants.Metadata.NOTIFY_COUNTDOWN_TAG)) {
					CompMetadata.setTempMetadata(giant, Constants.Metadata.NOTIFY_COUNTDOWN_TAG, true);

					Common.runLater(5 * 20, () -> CompMetadata.removeTempMetadata(giant, Constants.Metadata.NOTIFY_COUNTDOWN_TAG));

					for (final Player otherPlayer : giantTeam.getPlayers()) {
						COMP.playSound(otherPlayer, Sounds.INGAME_GIANT_ATTACK_NOTIFY);
						ArenaUtil.addBlindnessEffect(otherPlayer);

						arena.getBroadcaster().tell(otherPlayer, Messages.Ingame.Giant.GIANT_ATTACK_NOTIFY, null);
					}
				}

			} else if (isBeast(entity)) {
				final Creature creature = (Creature) entity;

				ingameData.addBeastDamage((int) event.getFinalDamage());

				if (Remain.getHealth(creature) - event.getFinalDamage() <= 0) {
					final Arena beastArena = ArenaRegistry.findArena(CompMetadata.getTempMetadata(entity, Constants.Metadata.ARENA_BEAST_TAG).asString());

					event.setCancelled(true);

					if (!arena.equals(beastArena) || arena.isEnding())
						return;

					final ArenaTeam killerTeam = attackerTeam;

					arena.addBeastReward(killerTeam, attacker);
					killerTeam.increaseBeastKills();
					arena.removeBeast(killerTeam);

				} else {
					try {
						arena.onBeastDeath(creature, attacker, attackerTeam, event);

					} catch (final ArenaPipelineEndException e) {
						// Returned
					}

					// Notify the attacker about the beast's health
					final int health = (int) (Remain.getHealth(creature) - event.getFinalDamage());
					final double maxHealth = CompAttribute.MAX_HEALTH.get(creature);

					arena.getBroadcaster().tellProgress(attacker, Messages.Ingame.Beast.BEAST_ATTACKING_PROGRESS, MathUtil.percent(health, maxHealth),
							message -> Replacer.replaceArray(message,
									"beastHealth", health,
									"maxBeastHealth", maxHealth)
					);

					arena.storeAttacker(entity, attacker);
				}

			} else {
				// Cancel if player tried to attack the shop NPC
				if (CompMetadata.hasTempMetadata(entity, Constants.Metadata.ARENA_SHOP_TAG))
					event.setCancelled(true);
			}

			if (!(entity instanceof Player))
				try {
					arena.onPlayerAttack(entity, attacker, event);

				} catch (final ArenaPipelineEndException e) {
					// Returned
				}

		} else {
			// Prevent players from taking thorns damage from Hydros beast
			if (event.getCause() == EntityDamageEvent.DamageCause.THORNS && entity instanceof Player && isBeast(damager))
				event.setCancelled(true);
		}
	}

	/**
	 * Handles giant and other entity deaths
	 *
	 * @param event
	 */
	@EventHandler
	public void onEntityDeath(final EntityDeathEvent event) {
		final LivingEntity entity = event.getEntity();

		if (entity instanceof Giant && isGiant(entity)) {
			final Giant giant = (Giant) entity;
			final Arena arena = ArenaRegistry.findArena(CompMetadata.getTempMetadata(giant, Constants.Metadata.ARENA_GIANT_TAG).asString());

			// Shouldn't be happening but just in case
			if (arena == null)
				return;

			// Get the giant's killer
			final MetadataValue attackerUUID = CompMetadata.getTempMetadata(giant, Constants.Metadata.LAST_ATTACKER_TAG);
			final Player killer = attackerUUID != null ? Remain.getPlayerByUUID((UUID) attackerUUID.value()) : null;
			final ArenaTeam killerTeam = attackerUUID != null ? arena.getIngameData(killer).getAssignedTeam() : null;

			// Let's be prepared for this too
			if (attackerUUID == null || killerTeam == null)
				Common.logFramed("&cUNEXPECTED: Giant died without player attacker in arena " + arena.getName() + " for team " + arena.getGiantsTeam(giant));

			final ArenaTeam giantTeam = arena.getGiantsTeam(giant);

			try {
				arena.onGiantDeath(giant, killer, killerTeam, event);

			} catch (final ArenaPipelineEndException e) {
				// Returned
			}

			// Eliminate the team instantly
			if (Settings.Ingame.ELIMINATE_TEAM_INSTANTLY) {
				for (final Player teamPlayer : giantTeam.getPlayers()) {
					final Location location = teamPlayer.getLocation();

					for (int i = 0; i < 15; i++)
						CompParticle.CLOUD.spawn(location.clone().add(RandomUtil.nextBetweenDouble(-0.5, 0.5), RandomUtil.nextBetweenDouble(-0.5, 0.5), RandomUtil.nextBetweenDouble(-0.5, 0.5)),
								0, 0.5, 0, 1, 0, 1, null);

					arena.leavePlayer(teamPlayer, true);
				}

				arena.eliminateTeam(giantTeam);
			}
			// Mark the team as eliminated
			else {
				arena.getBroadcaster().tellTeamGiantHealth(giantTeam, Messages.Ingame.Giant.GIANT_HEALTH_PROGRESS);

				giantTeam.setEliminated(true);
				giantTeam.setGiant(null);
			}

			arena.getBroadcaster().tellTeam(giantTeam, Messages.Ingame.Giant.GIANT_KILLED_FOR_TEAM, null);

			// Notify other players in the arena
			COMP.playSound(arena.getAllPlayers(), Sounds.INGAME_TEAM_ELIMINATE);

			if (killerTeam != null)
				arena.getBroadcaster().broadcast(Messages.Ingame.Giant.GIANT_KILLED,
						message -> Replacer.replaceArray(message,
								"killedTeam", giantTeam.getTeam().getColoredName(),
								"killerTeam", killerTeam.getTeam().getColoredName(),
								"killerPlayer", killerTeam.getTeam().getColor().getChatColor() + killer.getName())
				);

			event.getDrops().clear();
			event.setDroppedExp(0);

		} else if (entity instanceof Creeper) {
			final MetadataValue value = CompMetadata.getTempMetadata(entity, Constants.Metadata.BEAST_EXPLOSIVE_TAG);
			if (value == null)
				return;

			event.getDrops().clear();
			event.setDroppedExp(0);
		}
	}

	/**
	 * Handle players right clicking a block or the air
	 *
	 * @param event
	 */
	@EventHandler
	public void onInteract(final PlayerInteractEvent event) {
		final Player player = event.getPlayer();
		final Arena arena = ArenaRegistry.findArena(event.hasBlock() ? event.getClickedBlock().getLocation() : player.getLocation());

		final boolean isBlockInteract = event.getAction() == Action.PHYSICAL || !event.getAction().toString().contains("AIR");

		if (arena == null)
			return;

		final ArenaPlayer cache = arena.getIngameData(player);

		// Don't let players interact with the arena if they're not editing it or if they're spectating
		if (isBlockInteract && (cache == null || cache.getMode() == ArenaJoinMode.SPECTATING) && Remain.isInteractEventPrimaryHand(event)) {

			// Don't warn if they're spectating
			if (cache == null)
				Messenger.warn(player, "You can't interact with this arena if you're not editing it!");

			event.setCancelled(true);
			return;
		}

		// Let the arena handle other cases
		try {
			arena.onClick(player, event);

		} catch (final ArenaPipelineEndException e) {
			// Returned
		}
	}

	/**
	 * Handle players right clicking entites
	 *
	 * @param event
	 */
	@EventHandler
	public void onInteractAtEntity(final PlayerInteractAtEntityEvent event) {
		if (!Remain.isInteractEventPrimaryHand(event))
			return;

		final Player player = event.getPlayer();
		final Entity entity = event.getRightClicked();
		final Arena arena = ArenaRegistry.findArena(entity.getLocation());

		if (arena == null)
			return;

		final ArenaPlayer ingameData = arena.getIngameData(player);

		if (ingameData == null) {
			event.setCancelled(true);

			return;
		}

		try {
			arena.onEntityClick(player, entity, event);

		} catch (final ArenaPipelineEndException e) {
			// Returned
		}

		if (CompMetadata.hasTempMetadata(entity, Constants.Metadata.ARENA_SHOP_TAG)) {
			event.setCancelled(true);

			if (ingameData.getMode() == ArenaJoinMode.PLAYING)
				ingameData.getShopManager().openShop();

		} else if (entity instanceof Player) {
			final Player clickedPlayer = (Player) entity;
			final ArenaPlayer clickedData = arena.getIngameData(clickedPlayer);

			// Spectate clicked player
			if (Settings.Spectator.SPECTATOR_MODE_ENABLED && ingameData.getMode() == ArenaJoinMode.SPECTATING && clickedData != null && clickedData.getMode() != ArenaJoinMode.SPECTATING)
				ingameData.spectatePlayer(clickedPlayer);
		}
	}

	/**
	 * Handles players picking up an item
	 *
	 * @param event
	 */
	@EventHandler
	public void onItemPickup(final PlayerPickupItemEvent event) {
		final Item item = event.getItem();
		final Arena arena = ArenaRegistry.findArena(item.getLocation());

		if (arena == null)
			return;

		final Player player = event.getPlayer();
		final ArenaPlayer ingameData = arena.getIngameData(player);

		// Cancel if player is spectating the arena, is dead or isn't editing the arena
		if (ingameData == null || ingameData.getMode() == ArenaJoinMode.SPECTATING || ingameData.isDead())
			event.setCancelled(true);

		// Let the arena handle other cases
		try {
			arena.onItemPickup(player, item, event);

		} catch (final ArenaPipelineEndException e) {
			// Returned
		}
	}

	/**
	 * Handles players sending a chat message
	 *
	 * @param event
	 */
	@EventHandler
	public void onChat(final AsyncPlayerChatEvent event) {
		final String message = event.getMessage();
		final Player player = event.getPlayer();
		final Arena arena = SGPlayer.getArena(player);

		// Don't modify message if player is editing an arena
		if (arena == null)
			return;

		final ArenaPlayer ingameData = arena.getIngameData(player);
		if (ingameData.getMode() == ArenaJoinMode.EDITING)
			return;

		// Let arenas send messages in their own way
		event.setCancelled(true);

		if (arena.isWaiting() || arena.isStarting())
			Common.runLater(() -> arena.getBroadcaster().broadcast(player, false, Replacer.replaceArray(Messages.Lobby.MESSAGE_FORMAT,
					"message", message)
			));

		else if (arena.hasStarted() || arena.isEnding()) {
			if (ingameData.getMode() == ArenaJoinMode.PLAYING) {
				final ArenaTeam team = Objects.requireNonNull(ingameData.getAssignedTeam(), "Player " + player.getName() + " team is null");

				// Broadcast the message if it starts with '!'
				if (message.startsWith("!"))
					Common.runLater(() -> arena.getBroadcaster().broadcast(player, false, Replacer.replaceArray(Messages.Ingame.Players.SHOUT_MESSAGE_FORMAT,
							"message", message.substring(1))
					));
				else
					Common.runLater(() -> arena.getBroadcaster().tellTeam(team, false, arena.getBroadcaster().replaceVariables(player,
							Replacer.replaceArray(Messages.Ingame.Players.TEAM_MESSAGE_FORMAT,
									"message", message))
					));

			} else
				// Spectarors can only chat with each other
				for (final Player spectator : arena.getSpectators())
					Common.runLater(() -> arena.getBroadcaster().tell(spectator, false, Replacer.replaceArray(Messages.Ingame.Players.SPECTATOR_MESSAGE_FORMAT,
							"message", message)
					));
		}

		try {
			arena.onChat(player, message, event);

		} catch (final ArenaPipelineEndException e) {
			// Returned
		}
	}

	/**
	 * Handles player teleporting
	 *
	 * @param event
	 */
	@EventHandler
	public void onPlayerTeleport(final PlayerTeleportEvent event) {
		final Player player = event.getPlayer();
		final Arena arena = SGPlayer.getArena(player);

		if (arena == null)
			return;

		final ArenaPlayer ingameData = arena.getIngameData(player);

		// Prevent editing players from leaving the arena's world
		if (ingameData.getMode() == ArenaJoinMode.EDITING && !arena.getWorld().getName().equals(event.getTo().getWorld().getName())) {
			Messenger.warn(player, "You have to &e/skygiants leave &6first to leave this world!");

			event.setCancelled(true);
			return;
		}

		if (!Settings.Spectator.SPECTATOR_MODE_ENABLED || (event.getCause() != PlayerTeleportEvent.TeleportCause.SPECTATE && event.getCause() != PlayerTeleportEvent.TeleportCause.UNKNOWN))
			return;

		// Handle leaving from spectating a player
		if (player.getGameMode() == GameMode.SPECTATOR && ingameData.getSpectatorTarget() != null)
			ingameData.resetSpectating();

		// Let the arena handle other cases
		try {
			arena.onTeleport(player, event.getFrom(), event.getTo(), event);

		} catch (final ArenaPipelineEndException e) {
			// Returned
		}
	}

	/**
	 * Updates invisible players for other players
	 *
	 * @param event
	 */
	@EventHandler
	public void onPlayerMove(final PlayerMoveEvent event) {
		final Player player = event.getPlayer();
		final Arena arena = SGPlayer.getArena(player);

		if (arena == null)
			return;

		final ArenaPlayer ingameData = arena.getIngameData(player);

		final boolean hasInvisibility = player.hasPotionEffect(PotionEffectType.INVISIBILITY);

		if (!event.getFrom().getChunk().equals(event.getTo().getChunk())) {
			if (Settings.Ingame.Potions.HIDE_INVIS_PLAYER_ARMOR)
				for (final Player otherPlayer : arena.getAllPlayers()) {
					final ArenaPlayer otherData = arena.getIngameData(otherPlayer);

					if (hasInvisibility && !otherData.canSeeArmor(ingameData))
						COMP.updateInvisibility(otherPlayer, player, false);

					if (otherPlayer.hasPotionEffect(PotionEffectType.INVISIBILITY) && !ingameData.canSeeArmor(otherData))
						COMP.updateInvisibility(player, otherPlayer, false);
				}

			// TODO: Other refresh stuff?
		}

		// Make the wanted hologram follow the player
		final WantedHologram hologram = ingameData.getWantedHologram();

		if (hologram != null) {
			//hologram.hide(player);
			hologram.teleport(event.getTo().clone().add(0, 0.4, 0));
		}

		try {
			arena.onMove(player, event.getFrom(), event.getTo(), event);

		} catch (final ArenaPipelineEndException e) {
			// Handled
		}
	}

	/**
	 * Handles players placing a block
	 *
	 * @param event
	 */
	@EventHandler
	public void onBlockPlace(final BlockPlaceEvent event) {
		final Block block = event.getBlock();
		final Arena arena = ArenaRegistry.findArena(block.getLocation());

		final Player player = event.getPlayer();

		if (arena != null) {
			final ArenaPlayer ingameData = arena.getIngameData(player);

			if (!arena.getWorldController().containsPlacedBlock(block.getLocation())) {

				// Cancel if player is spectating or not playing in that arena
				if (ingameData == null || ingameData.getMode() == ArenaJoinMode.SPECTATING) {
					// Only warn the player if they're not in that arena
					if (ingameData == null)
						Messenger.warn(player, "You can't place blocks if you aren't editing this arena!");

					event.setCancelled(true);
				}
				// Let the player freely edit the arena
				else if (ingameData.getMode() != ArenaJoinMode.EDITING) {
					final Location location = block.getLocation();
					final ArenaTeam team = Objects.requireNonNull(arena.getIngameData(player).getAssignedTeam(), "Player " + player.getName() + " team is null");

					// Cancel if player tries to place blocks around the giant or the shop
					if (team.getGiantRegion().isWithin(location) || team.getShopRegion().isWithin(location)) {
						Common.tellTimed(1, player, Messages.Ingame.Players.PLACE_PROTECTED_AREA);

						event.setCancelled(true);
						return;
					}

					// Auto-ignite TNTs
					if (Settings.Ingame.AUTO_INGITE_TNT && block.getType() == Material.TNT) {
						event.getBlockPlaced().setType(Material.AIR);

						final TNTPrimed tnt = location.getWorld().spawn(location.add(0.5, 0, 0.5), TNTPrimed.class);

						CompMetadata.setTempMetadata(tnt, Constants.Metadata.EXPLOSIVE_TAG, arena.getName());
					}

					try {
						arena.onBlockPlace(player, block, event);

					} catch (final ArenaPipelineEndException e) {
						// Returned
					}

					arena.getWorldController().addPlacedBlock(block.getLocation());
				}
			}

		} else if (SGPlayer.getArena(player) != null) {
			// Cancel if player is placing outside the arena
			Common.tell(player, Messages.Ingame.Players.PLACE_OUTSIDE_ARENA);

			event.setCancelled(true);
		}
	}

	/**
	 * Handles players breaking a block
	 *
	 * @param event
	 */
	@EventHandler
	public void onBlockBreak(final BlockBreakEvent event) {
		final Block block = event.getBlock();
		final Arena arena = ArenaRegistry.findArena(block.getLocation());

		final Player player = event.getPlayer();

		if (arena != null) {
			final ArenaPlayer ingameData = arena.getIngameData(player);

			if (!arena.getWorldController().containsBrokenBlock(block.getLocation())) {

				// Cancel if player is spectating or not playing in that arena
				if (ingameData == null || ingameData.getMode() == ArenaJoinMode.SPECTATING) {
					// Only warn the player if they're not in that arena
					if (ingameData == null)
						Messenger.warn(player, "You can't break blocks if you aren't editing this arena!");

					event.setCancelled(true);
				}
				// Let the player edit the arena
				else if (ingameData.getMode() != ArenaJoinMode.EDITING) {
					final Location location = block.getLocation();

					// First check if the block is an ore
					final Ore ore = Ore.findOre(block);

					if (ore != null) {
						// Cancel if players can't break ores in the center
						if (!Settings.Ingame.CAN_DESTROY_ORES_IN_CENTER && arena.getSettings().getCenterRegion().isWithin(location)) {
							event.setCancelled(true);

							return;
						}

						try {
							ore.onBreak(player, block.getLocation().clone().add(0.5, 0.5, 0.5));

							block.setType(arena.getSettings().getCenterRegion().isWithin(location) ? Material.BEDROCK : Material.AIR);

						} catch (final Throwable t) {
							// Prevent the block break if an error occured
							Common.error(t, "Error while trying to break " + ore.getName());
						}

						event.setCancelled(true);
						return;
					}

					// Then check if broken block is in protected area
					boolean isProtected = false;
					String protectedMessage = "";

					protectedCheck:
					{
						for (final ArenaTeam team : arena.getAliveTeams()) {
							// Cancel if the block is around the giant
							if (team.getGiantRegion().isWithin(location) || team.getShopRegion().isWithin(location)) {
								isProtected = true;
								protectedMessage = Messages.Ingame.Players.BREAK_PROTECTED_AREA;

								break protectedCheck;
							}
						}

						// Cancel if it's a default block and it's in the center or players can't break default blocks
						if (!arena.getWorldController().containsPlacedBlock(location)) {
							if (arena.getSettings().getCenterRegion().isWithin(location)) {
								isProtected = true;
								protectedMessage = Messages.Ingame.Players.BREAK_PROTECTED_AREA;

							} else if (!Settings.Ingame.CAN_DESTROY_MAP) {
								isProtected = true;
								protectedMessage = Messages.Ingame.Players.BREAK_DEFAULT_BLOCK;
							}
						}
					}

					if (isProtected) {
						Common.tellTimed(1, player, protectedMessage);

						event.setCancelled(true);
					}

					// Let the arena handle other cases
					try {
						arena.onBlockBreak(player, block, event);

					} catch (final ArenaPipelineEndException e) {
						// Returned
					}

					if (!event.isCancelled())
						arena.getWorldController().addBrokenBlock(block.getLocation(), block.getState());
				}
			}

		} else if (SGPlayer.getArena(player) != null) {
			// Cancel if player is breaking outside the arena
			Common.tell(player, Messages.Ingame.Players.BREAK_OUTSIDE_ARENA);

			event.setCancelled(true);
		}
	}

	/**
	 * Handles block explosions, such as ender crystals
	 *
	 * @param event
	 */
	@EventHandler
	public void onBlockExplode(final BlockExplodeEvent event) {
		handleExplosion(event.getBlock().getLocation(), event.blockList(), event);
	}

	/**
	 * Handles entity explosions, such as TNT or creeper
	 *
	 * @param event
	 */
	@EventHandler
	public void onEntityExplode(final EntityExplodeEvent event) {
		handleExplosion(event.getLocation(), event.blockList(), event);
	}

	/**
	 * Resets the destroyed blocks that are in an arena, and it isn't ingame
	 *
	 * @param centerLocation
	 * @param blocks
	 * @param event
	 */
	private void handleExplosion(final Location centerLocation, final List<Block> blocks, final Cancellable event) {
		final Arena arena = ArenaRegistry.findArena(centerLocation);

		// Let the arena first handle explosions
		if (arena != null) {
			if (event instanceof EntityExplodeEvent) {
				final EntityExplodeEvent explodeEvent = (EntityExplodeEvent) event;
				final Entity entity = explodeEvent.getEntity();

				if (CompMetadata.hasTempMetadata(entity, Constants.Metadata.BEAST_EXPLOSIVE_TAG))
					blocks.clear();

				else if (CompMetadata.hasTempMetadata(entity, Constants.Metadata.EXPLOSIVE_TAG)) {
					for (final SGTeam team : arena.getSettings().getTeams()) {
						final ArenaTeam ingameTeam = arena.getTeamStatistics(team);

						// Ignore blocks around giant and shop
						blocks.removeIf(block -> !ingameTeam.isEliminated() && (ingameTeam.getGiantRegion().isWithin(block.getLocation()) || ingameTeam.getShopRegion().isWithin(block.getLocation())));
					}

					// Ignore default blocks if explosions can't destroy the map
					if (!Settings.Ingame.CAN_DESTROY_MAP)
						blocks.removeIf(block -> !arena.getWorldController().containsPlacedBlock(block.getLocation()));
				}
			}

			try {
				arena.onExplosion(centerLocation, blocks, event);

			} catch (final ArenaPipelineEndException e) {
				// Returned
			}
		}

		for (final Iterator<Block> iterator = blocks.iterator(); iterator.hasNext(); ) {
			final Block block = iterator.next();
			final Arena blockArena = ArenaRegistry.findArena(block.getLocation());

			if (blockArena != null) {
				if (blockArena.hasStarted() && Settings.Ingame.CAN_DESTROY_MAP)
					continue;

				iterator.remove();
			}
		}
	}

	@EventHandler
	public void onExplosionPrime(ExplosionPrimeEvent event) {
		final Entity entity = event.getEntity();
		final MetadataValue value = CompMetadata.getTempMetadata(entity, Constants.Metadata.BEAST_EXPLOSIVE_TAG);
		if (value == null)
			return;

		if (entity instanceof Creeper)
			event.setRadius(event.getRadius() * 0.6f);
	}

	// -----------------------------------------------------------------------------------
	// Grief prevention
	// -----------------------------------------------------------------------------------

	/**
	 * Prevents splash potion abuse in arenas
	 *
	 * @param event
	 */
	@EventHandler
	public void onPotionSplash(final PotionSplashEvent event) {
		final ThrownPotion potion = event.getEntity();
		final Player player = getPlayerFromEntity(potion);

		if (player == null)
			return;

		final Arena arena = ArenaRegistry.findArena(potion.getLocation());
		if (arena == null)
			return;

		final ArenaPlayer ingameData = arena.getIngameData(player);
		if (ingameData == null) {
			event.setCancelled(true);
			return;
		}

		final ArenaTeam team = ingameData.getAssignedTeam();

		// Player is a spectator
		if (team == null) {
			event.setCancelled(true);
			return;
		}

		for (final LivingEntity entity : event.getAffectedEntities()) {
			// Prevent other entities from getting the effect
			if (!(entity instanceof Player))
				event.setIntensity(entity, 0);

			else {
				// Give max duration to every player if the setting is disabled
				if (Settings.Ingame.Potions.IGNORE_POTION_SPLASH_DISTANCE)
					event.setIntensity(entity, 1);

				// Prevent shooter's enemies from getting the effect
				if (!Settings.Ingame.Potions.GIVE_SPLASHED_POTION_TO_ENEMY && !team.equals(arena.getIngameData((Player) entity).getAssignedTeam()))
					event.setIntensity(entity, 0);
			}
		}
	}

	/**
	 * Prevents the lightning of Raven beast from igniting any blocks
	 *
	 * @param event
	 */
	@EventHandler
	public void onBlockIgnite(final BlockIgniteEvent event) {
		if (event.getCause() == BlockIgniteEvent.IgniteCause.LIGHTNING && (event.getIgnitingEntity() != null && CompMetadata.hasTempMetadata(event.getIgnitingEntity(), Constants.Metadata.BEAST_LIGHTNING_TAG)))
			event.setCancelled(true);
	}

	/**
	 * Prevent stunned players from swinging their arms
	 *
	 * @param event
	 */
	@EventHandler
	public void onPlayerSwing(final PlayerAnimationEvent event) {
		final Player player = event.getPlayer();
		final Arena arena = SGPlayer.getArena(player);

		if (arena != null && arena.getIngameData(player).isStunned()) {
			event.setCancelled(true);
		}
	}

	/**
	 * Gets the player from the given entity.
	 * <p>
	 * If the entity is a player, it simply returns itself, but if it is a projectile, it returns its shooter,
	 * otherwise it returns null
	 *
	 * @param entity the damager
	 */
	private Player getPlayerFromEntity(final Entity entity) {
		if (entity instanceof Player)
			return (Player) entity;

		else if (entity instanceof Projectile) {
			final ProjectileSource shooter = ((Projectile) entity).getShooter();

			if (shooter instanceof Player)
				return (Player) shooter;
		}

		return null;
	}

	/**
	 * Checks if the given entity is a giant in a game
	 *
	 * @param entity
	 * @return
	 */
	private boolean isGiant(final Entity entity) {
		return CompMetadata.hasTempMetadata(entity, Constants.Metadata.ARENA_GIANT_TAG);
	}

	/**
	 * Checks if the given entity is a beast in a game
	 *
	 * @param entity
	 * @return
	 */
	private boolean isBeast(final Entity entity) {
		return entity instanceof Creature && CompMetadata.hasTempMetadata(entity, Constants.Metadata.ARENA_BEAST_TAG);
	}

	// -----------------------------------------------------------------------------------
	// Classes
	// -----------------------------------------------------------------------------------

	/**
	 * A respawn timer countdown for dead players
	 */
	private static final class RespawnTimer extends Countdown {

		private final Arena arena;
		private final Player player;

		/**
		 * Create a new respawn timer for a player with the given countdown seconds
		 *
		 * @param countdownSeconds
		 * @param player
		 */
		private RespawnTimer(final Arena arena, final int countdownSeconds, final Player player) {
			super(countdownSeconds);

			this.arena = arena;
			this.player = player;
		}

		/**
		 * @see org.mineacademy.fo.model.Countdown#onStart()
		 */
		@Override
		protected void onStart() {
			if (getCountdownSeconds() == 0) {
				cancel();
				onEnd();

			} else {
				COMP.setFlying(player, true);

				onTick();
			}
		}

		/**
		 * @see org.mineacademy.fo.model.Countdown#onTick()
		 */
		@Override
		protected void onTick() {
			if (arena.getPlayingPlayers().contains(player))
				arena.getBroadcaster().tell(player, Messages.Ingame.Death.DEATH_COUNTER, message -> Replacer.replaceArray(message,
						"timeLeft", getTimeLeft()));
			else
				cancel();
		}

		/**
		 * @see org.mineacademy.fo.model.Countdown#onEnd()
		 */
		@Override
		protected void onEnd() {
			final ArenaPlayer ingameData = arena.getIngameData(player);
			final ArenaTeam ingameTeam = Objects.requireNonNull(ingameData.getAssignedTeam(), "Player " + player.getName() + " team is null");
			final PotionEffect reward = ingameTeam.getBeastReward();
			COMP.setFlying(player, false);
			player.setAllowFlight(false);

			player.teleport(RandomUtil.nextItem(arena.getSettings().getTeamSpawns(ingameTeam.getTeam())));
			player.setFallDistance(0);

			if (reward != null)
				reward.apply(player);

			ArenaUtil.addBlindnessEffect(player);
			new RespawnTitleAnimation(player).launch(false);

			ingameData.setDead(false);

			for (final Player otherPlayer : arena.getAllPlayers())
				otherPlayer.showPlayer(player);

			ingameData.getPlayer().restoreAndDeleteState(
					Constants.State.BEFORE_DEATH,
					PlayerState.Type.GAMEMODE,
					PlayerState.Type.ATTRIBUTES,
					PlayerState.Type.LEVEL,
					PlayerState.Type.IS_FLYING,
					PlayerState.Type.ALLOW_FLIGHT,
					PlayerState.Type.INVENTORY_CONTENT,
					PlayerState.Type.ARMOR_CONTENT
			);

			player.removePotionEffect(PotionEffectType.INVISIBILITY);
			player.setHealth(CompAttribute.MAX_HEALTH.get(player));
		}
	}

	// -----------------------------------------------------------------------------------
	// Compatibility classes
	// -----------------------------------------------------------------------------------

	private final class ElderGuardianAppearanceListener implements Listener {

		/**
		 * Prevents the Hydros beast from giving Mining Fatigue to players along with the appearance
		 *
		 * @param event
		 */
		@EventHandler
		public void onElderGuardianAppearance(final ElderGuardianAppearanceEvent event) {
			if (isBeast(event.getEntity()))
				event.setCancelled(true);
		}
	}

	private final class WitchConsumePotionListener implements Listener {

		/**
		 * Prevents the Raven beast from drinking potions
		 *
		 * @param event
		 */
		@EventHandler
		public void onWitchDrink(final WitchConsumePotionEvent event) {
			if (isBeast(event.getEntity()))
				event.setCancelled(true);
		}
	}

	private final class WitchReadyPotionListener implements Listener {

		/**
		 * Prevents the Raven beast from drinking potions
		 *
		 * @param event
		 */
		@EventHandler
		public void onWitchPotionReady(final WitchReadyPotionEvent event) {
			if (isBeast(event.getEntity()))
				event.setCancelled(true);
		}
	}
}
