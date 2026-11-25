package me.lenjoy.skygiants.model;

import java.util.Iterator;
import java.util.List;
import java.util.UUID;

import com.destroystokyo.paper.event.entity.WitchConsumePotionEvent;
import com.destroystokyo.paper.event.entity.WitchReadyPotionEvent;
import io.papermc.paper.event.entity.ElderGuardianAppearanceEvent;
import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.beast.Beast;
import me.lenjoy.skygiants.comp.Compatibility;
import me.lenjoy.skygiants.model.animation.RampageTitleAnimation;
import me.lenjoy.skygiants.model.animation.RespawnTitleAnimation;
import me.lenjoy.skygiants.model.hologram.WantedHologram;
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
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerKickEvent;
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
import org.mineacademy.fo.ItemUtil;
import org.mineacademy.fo.MathUtil;
import org.mineacademy.fo.Messenger;
import org.mineacademy.fo.PlayerUtil;
import org.mineacademy.fo.RandomUtil;
import org.mineacademy.fo.annotation.AutoRegister;
import org.mineacademy.fo.model.Countdown;
import org.mineacademy.fo.model.Replacer;
import org.mineacademy.fo.region.Region;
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
		final ArenaPlayer cache = ArenaPlayer.getCache(player);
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
			final ArenaPlayer victimCache = ArenaPlayer.getCache(playerVictim);
			final Arena arena = victimCache.getArena();

			if (arena == null)
				return;

			if (!arena.hasStarted() || victimCache.getIngameStats().isDead()) {
				event.setCancelled(true);

				return;
			}

			// The player died or fell into the void
			if (event.getCause() == EntityDamageEvent.DamageCause.VOID || event.getFinalDamage() >= Remain.getHealth(playerVictim)) {

				// Don't let the victim die
				event.setCancelled(true);

				// If the victim is a spectator, teleport them back to the center
				if (victimCache.getIngameStats().isDead() || victimCache.getMode() == ArenaJoinMode.SPECTATING) {
					victim.teleport(arena.getSettings().getArenaLocation(ArenaLocationType.SPECTATOR));
					COMP.setFlying(playerVictim, true);

					return;
				}

				// Try to get the killer from the player's metadata
				Entity killer = null;

				if (CompMetadata.hasTempMetadata(victim, Constants.Metadata.LAST_ATTACKER_TAG))
					killer = Remain.getEntity((UUID) CompMetadata.getTempMetadata(victim, Constants.Metadata.LAST_ATTACKER_TAG).value());

				final boolean canRespawn = arena.canPlayerRespawn(victimCache);

				// Reset the victim's spectators
				for (final ArenaPlayer spectatorCache : arena.getPlayers(ArenaJoinMode.SPECTATING)) {
					final Player spectator = spectatorCache.getPlayer();

					if (spectator.getSpectatorTarget() != null && spectator.getSpectatorTarget().getName().equals(victim.getName())) {
						spectatorCache.resetSpectating();
						spectator.teleport(arena.getSettings().getArenaLocation(ArenaLocationType.SPECTATOR));
					}
				}

				// Give rewards to the killer if it was a player
				if (killer instanceof Player) {
					final Player playerKiller = (Player) killer;
					final ArenaPlayer killerCache = ArenaPlayer.getCache(playerKiller);

					final int kills = CompMetadata.getTempMetadata(playerKiller, Constants.Metadata.ONE_ROUND_KILLS).asInt() + 1;
					final boolean isWanted = Settings.Ingame.Rampage.ENABLED && kills >= Settings.Ingame.Rampage.KILLS_TO_GET_WANTED;

					// Increase kills in the whole game and since last respawn
					killerCache.increaseKills(!canRespawn);
					CompMetadata.setTempMetadata(playerKiller, Constants.Metadata.ONE_ROUND_KILLS, kills);

					COMP.playSound(playerKiller, Sounds.INGAME_KILL);

					// Make killer wanted if they have reached the required kills
					if (isWanted && CompMetadata.getTempMetadata(playerKiller, Constants.Metadata.WANTED_HOLOGRAM) == null) {
						//final Hologram hologram = DHAPI.createHologram(playerKiller.getName() + Constants.Metadata.WANTED_HOLOGRAM, playerKiller.getLocation().add(0, 0.8, 0), false, Messages.Ingame.Players.WANTED_HOLOGRAM_LORE);
						final WantedHologram hologram = new WantedHologram(playerKiller);

						//Common.runLater(2, () -> hologram.hide(playerKiller));
						hologram.spawn();
						hologram.hideFrom(playerKiller);
						CompMetadata.setTempMetadata(playerKiller, Constants.Metadata.WANTED_HOLOGRAM, hologram);

						// Fancy effects
						CompSound.ENTITY_ENDER_DRAGON_GROWL.play(playerKiller, 1, 1);
						CompParticle.FLAME.spawn(victim.getLocation(), 0.5, 1, 0.5, 1, 15, 1, null);
						new RampageTitleAnimation(playerKiller).launch(false);
					}

					final int victimKills = CompMetadata.getTempMetadata(victim, Constants.Metadata.ONE_ROUND_KILLS).asInt();
					final boolean isVictimWanted = Settings.Ingame.Rampage.ENABLED && victimKills >= Settings.Ingame.Rampage.KILLS_TO_GET_WANTED;

					// Give rewards to the killer
					final int reward = !isWanted && isVictimWanted ? 400 : 250;
					final int removed = Settings.Ingame.Death.STEAL_VICTIM_GOLD ? victimCache.removeGameGold(reward) : reward;

					killerCache.addGameGold(removed);

					// Inform the killer about the rewards, with the variables replaced with the victim's data
					arena.getBroadcaster().tell(playerKiller, true,
							arena.getBroadcaster().replaceVariables(playerVictim,
									Replacer.replaceArray(isWanted ? Messages.Ingame.Death.GOT_GOLD_AS_WANTED : Messages.Ingame.Death.GOT_GOLD,
											"victim", victim.getName(),
											"gold", removed)));
				}

				// Reset the kills the victim got since their last respawn
				CompMetadata.setTempMetadata(victim, Constants.Metadata.ONE_ROUND_KILLS, 0);

				//final Hologram hologram = DHAPI.getHologram(victim.getName() + Constants.Metadata.WANTED_HOLOGRAM);
				final MetadataValue value = CompMetadata.getTempMetadata(victim, Constants.Metadata.WANTED_HOLOGRAM);

				// Remove wanted hologram from victim
				if (value != null) {
					//hologram.delete();
					((WantedHologram) value.value()).remove();
					CompMetadata.removeTempMetadata(victim, Constants.Metadata.WANTED_HOLOGRAM);
				}

				if (canRespawn) {
					// Don't let victims carry items on their cursor when they die
					playerVictim.getInventory().addItem(playerVictim.getItemOnCursor());
					playerVictim.setItemOnCursor(null);

					playerVictim.teleport(arena.getSettings().getArenaLocation(ArenaLocationType.SPECTATOR));

					victimCache.storeLastState(Constants.State.BEFORE_DEATH, new PlayerState(playerVictim));
					victimCache.getIngameStats().setDead(true);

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
						final int bonus = victimCache.getIngameStats().getBonusRespawnTime();

						respawnTime += bonus;
						victimCache.increaseRespawnTime();
					}

					final int finalRespawnTime = respawnTime;

					new RespawnTimer(arena, arena.getState() == Arena.ArenaState.WARMUP ? 0 : finalRespawnTime, playerVictim).launch();

				} else {
					final ArenaTeam team = victimCache.getAssignedTeam();

					arena.broadcastDeathMessage(playerVictim, killer, event.getCause(), true);

					victimCache.getIngameStats().setArenaTeam(null);
					arena.leavePlayer(playerVictim, true);

					if (arena.getTeamPlayers(team).size() == 0)
						arena.eliminateTeam(team);

					// End the game if there's only one team left alive
					final List<ArenaTeam> aliveTeams = arena.getAliveTeams();

					if (aliveTeams.size() == 1) {
						final ArenaTeam winnerTeam = aliveTeams.iterator().next();

						// TODO game end
						for (final Player otherPlayer : arena.getAllPlayers())
							if (winnerTeam.equals(ArenaPlayer.getAssignedTeam(otherPlayer)))
								arena.getBroadcaster().tell(otherPlayer, true, "&f\n&aCongrats you won!\n&f");

							else
								arena.getBroadcaster().tell(otherPlayer, true, "&f\n" + winnerTeam.getColoredName() + " Team &awon!\n&f");

						arena.stopArena(false);
					}
				}

			} else if (victimCache.getMode() == ArenaJoinMode.SPECTATING) {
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
			final ArenaPlayer attackerCache = ArenaPlayer.getCache(attacker);
			final Arena arena = attackerCache.getArena();

			if (arena == null)
				return;

			// Don't allow players to attack during spectating or respawning
			if (attackerCache.getMode() == ArenaJoinMode.SPECTATING || attackerCache.getIngameStats().isDead()) {
				event.setCancelled(true);

				return;
			}

			// Don't allow stunned players to attack
			if (CompMetadata.hasTempMetadata(attacker, Constants.Metadata.STUNNED_TAG)) {
				event.setCancelled(true);

				return;
			}

			// Player attacked another player
			if (entity instanceof Player) {
				final Player victim = (Player) entity;
				final ArenaPlayer victimCache = arena.getCache(victim);

				if (victimCache == null)
					return;

				// Cancel if the arena is not ingame, if the players are in the same team or if PvP is not allowed during warmup
				if (!arena.hasStarted() || attackerCache.getAssignedTeam().equals(victimCache.getAssignedTeam())
						|| (arena.getState() == Arena.ArenaState.WARMUP && !arena.getGroup().canPvPDuringWarmup())) {
					event.setCancelled(true);

					return;
				}

				// Play a ding sound when the attacker shot the victim
				if (event.getDamager() instanceof Arrow)
					SkyGiantsPlugin.getCompatibility().playSound(attacker, "ENTITY_EXPERIENCE_ORB_PICKUP");

				arena.storeAttacker(victim, attacker);

				// Remove invisibility from the victim
				if (Settings.Ingame.Potions.HIDE_INVIS_PLAYER_ARMOR && victim.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
					final ArenaTeam team = arena.getCache(attacker).getAssignedTeam();

					// Reveal the player only for the attacker's team
					if (Settings.Ingame.Potions.SHOW_HIT_INVIS_ONLY_TO_TEAM) {
						for (final Player teamPlayer : arena.getTeamPlayers(team)) {
							final ArenaPlayer teamCache = arena.getCache(teamPlayer);

							teamCache.showArmor(victim);
						}

					} else
						// Reveal the player for everybody
						for (final ArenaPlayer player : arena.getPlayers(null))
							player.showArmor(victim);

					// Show the player to spectators in every case
					for (final ArenaPlayer spectator : arena.getPlayers(ArenaJoinMode.SPECTATING))
						spectator.showArmor(victim);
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
				if (giantTeam.equals(arena.getCache(attacker).getAssignedTeam())) {
					event.setCancelled(true);

					return;
				}

				final int health = (int) (Remain.getHealth(giant) - event.getFinalDamage());
				final int maxHealth = CompAttribute.MAX_HEALTH.get(giant).intValue();

				// Display the giant's health to the attacker
				arena.getBroadcaster().tellProgress(attacker, Messages.Ingame.Giant.GIANT_ATTACKING_PROGRESS, MathUtil.percent(health, maxHealth),
						message -> Replacer.replaceArray(message,
								"giantHealth", health,
								"maxGiantHealth", maxHealth));

				arena.storeAttacker(giant, attacker);

				// Notify the giant's team about the attack
				if (!CompMetadata.hasTempMetadata(giant, Constants.Metadata.NOTIFY_COUNTDOWN_TAG)) {
					CompMetadata.setTempMetadata(giant, Constants.Metadata.NOTIFY_COUNTDOWN_TAG, true);

					Common.runLater(5 * 20, () -> CompMetadata.removeTempMetadata(giant, Constants.Metadata.NOTIFY_COUNTDOWN_TAG));

					for (final Player otherPlayer : arena.getTeamPlayers(giantTeam)) {
						COMP.playSound(otherPlayer, Sounds.INGAME_GIANT_ATTACK_NOTIFY);
						ArenaUtil.addBlindnessEffect(otherPlayer);

						arena.getBroadcaster().tell(otherPlayer, Messages.Ingame.Giant.GIANT_ATTACK_NOTIFY, null);
					}
				}

			} else if (isBeast(entity)) {
				final Creature creature = (Creature) entity;

				if (Remain.getHealth(creature) - event.getFinalDamage() <= 0) {
					final Arena beastArena = ArenaRegistry.findArena(CompMetadata.getTempMetadata(entity, Constants.Metadata.ARENA_BEAST_TAG).asString());

					event.setCancelled(true);

					if (!arena.equals(beastArena) || arena.isEnding())
						return;

					final ArenaTeam killerTeam = attackerCache.getAssignedTeam();
					final Beast<?> beast = arena.getBeast();
					final PotionEffect potionReward = beast.getPotionReward();

					// Give rewards
					killerTeam.addBeastReward(arena);

					// Remove the beast
					beast.remove(arena, killerTeam);

					// Broadcast the kill message
					final String replaced = Replacer.replaceArray(Messages.Ingame.Beast.BEAST_KILLED,
							"potionEffect", ItemUtil.bountifyCapitalized(potionReward.getType().getName()),
							"amplifier", potionReward.getAmplifier() + 1,
							"romanAmplifier", MathUtil.toRoman(potionReward.getAmplifier() + 1));

					if ("team".equals(Messages.Ingame.Beast.BEAST_KILL_MESSAGE_TARGET))
						arena.getBroadcaster().tellTeam(killerTeam, Settings.PREFIX_GLOBAL_MESSAGES, replaced);

					else if ("all".equals(Messages.Ingame.Beast.BEAST_KILL_MESSAGE_TARGET))
						arena.getBroadcaster().broadcast(attacker, Settings.PREFIX_GLOBAL_MESSAGES, replaced);

				} else {
					// Notify the attacker about the beast's health
					final int health = (int) (Remain.getHealth(creature) - event.getFinalDamage());
					final double maxHealth = CompAttribute.MAX_HEALTH.get(creature);

					arena.getBroadcaster().tellProgress(attacker, Messages.Ingame.Beast.BEAST_ATTACKING_PROGRESS, MathUtil.percent(health, maxHealth),
							message -> Replacer.replaceArray(message,
									"beastHealth", health,
									"maxBeastHealth", maxHealth));

					arena.storeAttacker(entity, attacker);
				}

			} else {
				// Cancel if player tried to attack the shop NPC
				if (CompMetadata.hasTempMetadata(entity, Constants.Metadata.ARENA_SHOP_TAG))
					event.setCancelled(true);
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
			final ArenaTeam killerTeam = attackerUUID != null ? ArenaPlayer.getAssignedTeam(killer) : null;

			// Let's be prepared for this too
			if (attackerUUID == null || killerTeam == null)
				Common.logFramed("&cUNEXPECTED: Giant died without player attacker in arena " + arena.getName() + " for team " + arena.getGiantsTeam(giant));

			final ArenaTeam giantTeam = arena.getGiantsTeam(giant);
			final ArenaPlayer killerCache = ArenaPlayer.getCache(killer);

			killerCache.increaseGiantKills();

			// Eliminate the team instantly
			if (Settings.Ingame.ELIMINATE_TEAM_INSTANTLY) {
				for (final Player teamPlayer : arena.getTeamPlayers(giantTeam)) {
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

				arena.setTeamTag(giantTeam, "Eliminated", true);
				arena.removeTeamTag(giantTeam, "Giant");
			}

			arena.getBroadcaster().tellTeam(giantTeam, Messages.Ingame.Giant.GIANT_KILLED_FOR_TEAM, null);

			// Notify other players in the arena
			COMP.playSound(arena.getAllPlayers(), Sounds.INGAME_TEAM_ELIMINATE);

			arena.getBroadcaster().broadcast(Messages.Ingame.Giant.GIANT_KILLED,
					message -> Replacer.replaceArray(message,
							"killedTeam", giantTeam.getColoredName(),
							"killerTeam", killerTeam.getColoredName(),
							"killerPlayer", killerTeam.getColor().getChatColor() + killer.getName()));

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

		final ArenaPlayer cache = arena.getCache(player);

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

		final ArenaPlayer cache = arena.getCache(player);

		if (cache == null) {
			event.setCancelled(true);

			return;
		}

		if (CompMetadata.hasTempMetadata(entity, Constants.Metadata.ARENA_SHOP_TAG)) {
			event.setCancelled(true);

			if (cache.getMode() == ArenaJoinMode.PLAYING)
				cache.openShop();

		} else if (entity instanceof Player) {
			final Player clickedPlayer = (Player) entity;
			final ArenaPlayer clickedCache = arena.getCache(clickedPlayer);

			// Spectate clicked player
			if (Settings.Spectator.SPECTATOR_MODE_ENABLED && cache.getMode() == ArenaJoinMode.SPECTATING && clickedCache != null && clickedCache.getMode() != ArenaJoinMode.SPECTATING)
				cache.spectatePlayer(clickedPlayer);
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
		final ArenaPlayer cache = arena.getCache(player);

		// Cancel if player is spectating the arena, is dead or isn't editing the arena
		if (cache == null || cache.getMode() == ArenaJoinMode.SPECTATING || cache.getIngameStats().isDead())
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
		final ArenaPlayer cache = ArenaPlayer.getCache(player);
		final Arena arena = cache.getArena();

		// Don't modify message if player is editing an arena
		if (arena == null || cache.getMode() == ArenaJoinMode.EDITING)
			return;

		// Let arenas send messages in their own way
		event.setCancelled(true);

		if (arena.isWaiting() || arena.isStarting())
			Common.runLater(() -> arena.getBroadcaster().broadcast(player, false, Replacer.replaceArray(Messages.Lobby.MESSAGE_FORMAT,
					"message", message)
			));

		else if (arena.hasStarted() || arena.isEnding()) {
			if (cache.getMode() == ArenaJoinMode.PLAYING) {
				final ArenaTeam team = cache.getAssignedTeam();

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
					Common.runLater(() -> arena.getBroadcaster().tell(spectator.getPlayer(), false, Replacer.replaceArray(Messages.Ingame.Players.SPECTATOR_MESSAGE_FORMAT,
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
		final ArenaPlayer cache = ArenaPlayer.getCache(player);
		final Arena arena = cache.getArena();

		if (arena == null)
			return;

		// Prevent editing players from leaving the arena's world
		if (cache.getMode() == ArenaJoinMode.EDITING && !arena.getWorld().getName().equals(event.getTo().getWorld().getName())) {
			Messenger.warn(player, "You have to &e/skygiants leave &6first to leave this world!");

			event.setCancelled(true);
			return;
		}

		if (!Settings.Spectator.SPECTATOR_MODE_ENABLED || (event.getCause() != PlayerTeleportEvent.TeleportCause.SPECTATE && event.getCause() != PlayerTeleportEvent.TeleportCause.UNKNOWN))
			return;

		// Handle leaving from spectating a player
		if (player.getGameMode() == GameMode.SPECTATOR && cache.getIngameStats().getSpectatorTarget() != null)
			cache.resetSpectating();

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
		final ArenaPlayer cache = ArenaPlayer.getCache(player);
		final Arena arena = cache.getArena();

		if (arena == null)
			return;

		final boolean hasInvisibility = player.hasPotionEffect(PotionEffectType.INVISIBILITY);

		if (!event.getFrom().getChunk().equals(event.getTo().getChunk())) {
			if (Settings.Ingame.Potions.HIDE_INVIS_PLAYER_ARMOR)
				for (final Player otherPlayer : arena.getAllPlayers()) {
					final ArenaPlayer otherCache = arena.getCache(otherPlayer);

					if (hasInvisibility && !otherCache.canSeeArmor(cache))
						COMP.updateInvisibility(otherPlayer, player, false);

					if (otherPlayer.hasPotionEffect(PotionEffectType.INVISIBILITY) && !cache.canSeeArmor(otherCache))
						COMP.updateInvisibility(player, otherPlayer, false);
				}

			// Other refresh stuff?
		}

		// Make the wanted hologram follow the player
		//final Hologram hologram = DHAPI.getHologram(player.getName() + Constants.Metadata.WANTED_HOLOGRAM);
		final MetadataValue value = CompMetadata.getTempMetadata(player, Constants.Metadata.WANTED_HOLOGRAM);

		if (value != null) {
			//DHAPI.moveHologram(hologram, event.getTo().clone().add(0, 2.4, 0));
			//hologram.hide(player);
			((WantedHologram) value.value()).teleport(event.getTo().clone().add(0, 0.4, 0));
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
			final ArenaPlayer cache = arena.getCache(player);

			if (!arena.getPlacedBlocks().contains(block.getLocation())) {

				// Cancel if player is spectating or not playing in that arena
				if (cache == null || cache.getMode() == ArenaJoinMode.SPECTATING) {
					// Only warn the player if they're not in that arena
					if (cache == null)
						Messenger.warn(player, "You can't place blocks if you aren't editing this arena!");

					event.setCancelled(true);
				}
				// Let the player freely edit the arena
				else if (cache.getMode() != ArenaJoinMode.EDITING) {
					final Location location = block.getLocation();
					final ArenaTeam team = arena.getCache(player).getAssignedTeam();

					// Cancel if player tries to place blocks around the giant or the shop
					if (arena.getGiantRegion(team).isWithin(location) || arena.getShopRegion(team).isWithin(location)) {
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

					arena.getPlacedBlocks().add(block.getLocation());
				}
			}

		} else if (ArenaPlayer.getArena(player) != null) {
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
			final ArenaPlayer cache = arena.getCache(player);

			if (!arena.getBrokenBlocks().containsKey(block.getLocation())) {

				// Cancel if player is spectating or not playing in that arena
				if (cache == null || cache.getMode() == ArenaJoinMode.SPECTATING) {
					// Only warn the player if they're not in that arena
					if (cache == null)
						Messenger.warn(player, "You can't break blocks if you aren't editing this arena!");

					event.setCancelled(true);
				}
				// Let the player edit the arena
				else if (cache.getMode() != ArenaJoinMode.EDITING) {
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
						for (final ArenaTeam team : arena.getAliveTeams())
							// Cancel if the block is around the giant
							if (arena.getGiantRegion(team).isWithin(location) || arena.getShopRegion(team).isWithin(location)) {
								isProtected = true;
								protectedMessage = Messages.Ingame.Players.BREAK_PROTECTED_AREA;

								break protectedCheck;
							}

						// Cancel if it's a default block and it's in the center or players can't break default blocks
						if (!arena.getPlacedBlocks().contains(location)) {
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
						arena.getBrokenBlocks().put(block.getLocation(), block.getState());
				}
			}

		} else if (ArenaPlayer.getArena(player) != null) {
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
					for (final ArenaTeam team : arena.getSettings().getTeams()) {
						// Ignore blocks around giant and shop
						final Region giantRegion = arena.getGiantRegion(team);
						final Region shopRegion = arena.getShopRegion(team);

						blocks.removeIf(block -> arena.isNotEliminated(team) && (giantRegion.isWithin(block.getLocation()) || shopRegion.isWithin(block.getLocation())));
					}

					// Ignore default blocks if explosions can't destroy the map
					if (!Settings.Ingame.CAN_DESTROY_MAP)
						blocks.removeIf(block -> !arena.getPlacedBlocks().contains(block.getLocation()));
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
		final ArenaPlayer cache = ArenaPlayer.getCache(player);

		if (arena == null)
			return;

		if (cache.getArena() == null) {
			event.setCancelled(true);

			return;
		}

		final ArenaTeam team = cache.getAssignedTeam();

		for (final LivingEntity entity : event.getAffectedEntities()) {
			// Prevent other entities from getting the effect
			if (!(entity instanceof Player))
				event.setIntensity(entity, 0);

			else {
				// Give max duration to every player if the setting is disabled
				if (Settings.Ingame.Potions.IGNORE_POTION_SPLASH_DISTANCE)
					event.setIntensity(entity, 1);

				// Prevent shooter's enemies from getting the effect
				if (!Settings.Ingame.Potions.GIVE_SPLASHED_POTION_TO_ENEMY && !team.equals(ArenaPlayer.getAssignedTeam((Player) entity)))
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
		if (event.getCause() == BlockIgniteEvent.IgniteCause.LIGHTNING && CompMetadata.hasTempMetadata(event.getIgnitingEntity(), Constants.Metadata.BEAST_LIGHTNING_TAG))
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
		final Arena arena = ArenaPlayer.getArena(player);

		if (arena != null && CompMetadata.hasTempMetadata(player, Constants.Metadata.STUNNED_TAG)) {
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
	private final class RespawnTimer extends Countdown {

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
			final ArenaPlayer cache = ArenaPlayer.getCache(player);
			final PotionEffect reward = cache.getAssignedTeam().getBeastReward(arena);
			COMP.setFlying(player, false);
			player.setAllowFlight(false);

			player.teleport(RandomUtil.nextItem(arena.getSettings().getTeamSpawns(cache.getAssignedTeam())));
			player.setFallDistance(0);

			if (reward != null)
				reward.apply(player);

			ArenaUtil.addBlindnessEffect(player);
			new RespawnTitleAnimation(player).launch(false);

			cache.getIngameStats().setDead(false);

			for (final Player otherPlayer : arena.getAllPlayers())
				otherPlayer.showPlayer(player);

			cache.restoreAndDeleteState(Constants.State.BEFORE_DEATH,
					PlayerState.Type.GAMEMODE,
					PlayerState.Type.ATTRIBUTES,
					PlayerState.Type.LEVEL,
					PlayerState.Type.IS_FLYING,
					PlayerState.Type.ALLOW_FLIGHT,
					PlayerState.Type.INVENTORY_CONTENT,
					PlayerState.Type.ARMOR_CONTENT);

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
			if (!isBeast(event.getEntity()))
				return;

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