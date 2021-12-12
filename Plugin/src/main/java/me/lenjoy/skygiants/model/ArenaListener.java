package me.lenjoy.skygiants.model;

import java.util.Iterator;
import java.util.List;
import java.util.UUID;

import com.destroystokyo.paper.event.entity.WitchConsumePotionEvent;
import com.destroystokyo.paper.event.entity.WitchReadyPotionEvent;
import io.papermc.paper.event.entity.ElderGuardianAppearanceEvent;
import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.comp.Compatibility;
import me.lenjoy.skygiants.settings.Messages;
import me.lenjoy.skygiants.settings.Settings;
import me.lenjoy.skygiants.util.Constants;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Giant;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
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
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.projectiles.ProjectileSource;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.Messenger;
import org.mineacademy.fo.remain.CompMetadata;
import org.mineacademy.fo.remain.Remain;

public final class ArenaListener implements Listener {

	private static final Compatibility NMS = SkyGiantsPlugin.getCompatibility();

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
			final Arena victimArena = victimCache.getArena();

			if (victimArena == null)
				return;

			if (!victimArena.hasStarted() || victimCache.getIngameStats().isDead()) {
				event.setCancelled(true);

				return;
			}

			// The player died or fell into the void
			if (event.getCause() == EntityDamageEvent.DamageCause.VOID || event.getFinalDamage() >= Remain.getHealth(playerVictim)) {

				// Don't let the victim die
				event.setCancelled(true);

				// If the victim is a spectator, teleport them back to the center
				if (victimCache.getIngameStats().isDead() || victimCache.getMode() == ArenaJoinMode.SPECTATING) {
					victim.teleport(victimArena.getSettings().getArenaLocation(ArenaLocationType.SPECTATOR));
					playerVictim.setFlying(true);

					return;
				}

				// Try to get the attacker from the player's metadata
				Entity attacker = null;

				if (CompMetadata.hasTempMetadata(victim, Constants.Metadata.LAST_ATTACKER_TAG))
					attacker = Remain.getEntity((UUID) CompMetadata.getTempMetadata(victim, Constants.Metadata.LAST_ATTACKER_TAG).value());

				// Let the arena handle player deaths
				try {
					victimArena.onPlayerDeath(playerVictim, attacker, event);

				} catch (final ArenaPipelineEndException e) {
					// Returned
				}

			} else
				// Let the arena handle player damages
				try {
					victimArena.onPlayerDamage(playerVictim, event);

				} catch (final ArenaPipelineEndException e) {
					// Returned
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
				case FIRE_TICK:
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

		final boolean hasDied = event.getFinalDamage() >= Remain.getHealth((LivingEntity) entity);

		final Entity damager = event.getDamager();
		final Player attacker = getPlayerFromEntity(damager);

		// Attacker is a player
		if (attacker != null) {
			final ArenaPlayer attackerCache = ArenaPlayer.getCache(attacker);
			final Arena attackerArena = attackerCache.getArena();

			if (attackerArena == null)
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
				final ArenaPlayer victimCache = attackerArena.getCache(victim);

				if (victimCache == null)
					return;

				// Cancel if the arena is not ingame, if the players are in the same team or if PvP is not allowed during warmup
				if (!attackerArena.hasStarted() || !attackerArena.equals(attackerArena) || attackerCache.getAssignedTeam().equals(victimCache.getAssignedTeam())
						|| (attackerArena.getState() == Arena.ArenaState.WARMUP && !attackerArena.getGroup().canPvPDuringWarmup())) {
					event.setCancelled(true);

					return;
				}

				// Let the arena handle players attacking other players
				try {
					attackerArena.onPvP(victim, attacker, event);

				} catch (final ArenaPipelineEndException e) {
					// Returned
				}

			} else if (entity instanceof Giant && isGiant(entity)) {
				final Giant giant = (Giant) entity;
				final Arena giantArena = ArenaRegistry.findArena(CompMetadata.getTempMetadata(giant, Constants.Metadata.ARENA_GIANT_TAG).asString());

				// Shouldn't be happening but just in case
				if (giantArena == null)
					return;

				if (!giantArena.equals(attackerArena) || attackerArena.isEnding()) {
					event.setCancelled(true);

					return;
				}

				// Let the arena handle giant damages
				try {
					attackerArena.onGiantDamage(giant, attacker, event);

				} catch (final ArenaPipelineEndException e) {
					// Returned
				}

			} else if (isBeast(entity)) {
				final Arena beastArena = ArenaRegistry.findArena(CompMetadata.getTempMetadata(entity, Constants.Metadata.ARENA_BEAST_TAG).asString());

				// Shouldn't be happening but just in case
				if (beastArena == null)
					return;

				if (!beastArena.equals(attackerArena) || attackerArena.isEnding()) {
					event.setCancelled(true);

					return;
				}

				if (hasDied) {
					final ArenaTeam attackerTeam = attackerCache.getAssignedTeam();

					event.setCancelled(true);

					// Let the arena handle beast deaths
					try {
						attackerArena.onBeastDeath((Creature) entity, attacker, attackerTeam, event);

					} catch (final ArenaPipelineEndException e) {
						// Returned
					}

				} else
					// Let the arena handle beast damages
					try {
						attackerArena.onBeastDamage((Creature) entity, attacker, event);

					} catch (final ArenaPipelineEndException e) {
						// Returned
					}

			} else {
				// Let the arena handle player attacks
				try {
					attackerArena.onPlayerAttack(entity, attacker, event);

				} catch (final ArenaPipelineEndException e) {
					// Returned
				}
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
			Player killer = null;
			ArenaTeam killerTeam = null;

			if (attackerUUID != null) {
				killer = Remain.getPlayerByUUID((UUID) attackerUUID.value());
				killerTeam = ArenaPlayer.getAssignedTeam(killer);

			} else
				// Let's be prepared for this too
				Common.logFramed("&cUNEXPECTED: Giant died without player attacker in arena " + arena.getName() + " for team " + arena.getGiantsTeam(giant));

			// Let the arena handle giant deaths
			try {
				arena.onGiantDeath(giant, killer, killerTeam, event);

			} catch (final ArenaPipelineEndException e) {
				// Returned
			}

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

		// Let the arena handle other cases
		try {
			arena.onEntityClick(player, entity, event);

		} catch (final ArenaPipelineEndException e) {
			// Returned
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
		final Player player = event.getPlayer();
		final ArenaPlayer cache = ArenaPlayer.getCache(player);
		final Arena arena = cache.getArena();

		// Don't modify message if player is editing an arena
		if (arena == null || cache.getMode() == ArenaJoinMode.EDITING)
			return;

		// Let arenas send messages in their own way
		event.setCancelled(true);

		// Let the arena handle chatting
		try {
			arena.onChat(player, event.getMessage(), event);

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
		final Arena blockArena = ArenaRegistry.findArena(block.getLocation());

		final Player player = event.getPlayer();

		if (blockArena != null) {
			final ArenaPlayer cache = blockArena.getCache(player);

			if (blockArena.getPlacedBlocks().contains(block.getLocation()))
				return;

			// Cancel if player is spectating or not playing in that arena
			if (cache == null || cache.getMode() == ArenaJoinMode.SPECTATING) {

				// Only warn the player if they're not in that arena
				if (cache == null)
					Messenger.warn(player, "You can't place blocks if you aren't editing this arena!");

				event.setCancelled(true);
				return;

			} else if (cache.getMode() == ArenaJoinMode.EDITING)
				// Let the player edit the arena
				return;

		} else if (ArenaPlayer.getArena(player) != null) {
			// Cancel if player is breaking outside the arena
			Common.tell(player, Messages.Ingame.Players.BREAK_OUTSIDE_ARENA);

			event.setCancelled(true);
			return;

		} else
			// Neither the player nor the block are in an arena
			return;

		// Let the arena handle other cases
		try {
			blockArena.onBlockPlace(player, block, event);

		} catch (final ArenaPipelineEndException e) {
			// Returned
		}

		blockArena.getPlacedBlocks().add(block.getLocation());
	}

	/**
	 * Handles players breaking a block
	 *
	 * @param event
	 */
	@EventHandler
	public void onBlockBreak(final BlockBreakEvent event) {
		final Block block = event.getBlock();
		final Arena blockArena = ArenaRegistry.findArena(block.getLocation());

		final Player player = event.getPlayer();

		if (blockArena != null) {
			final ArenaPlayer cache = blockArena.getCache(player);

			if (blockArena.getBrokenBlocks().containsKey(block.getLocation()))
				return;

			// Cancel if player is spectating or not playing in that arena
			if (cache == null || cache.getMode() == ArenaJoinMode.SPECTATING) {

				// Only warn the player if they're not in that arena
				if (cache == null)
					Messenger.warn(player, "You can't break blocks if you aren't editing this arena!");

				event.setCancelled(true);
				return;

			} else if (cache.getMode() == ArenaJoinMode.EDITING)
				// Let the player edit the arena
				return;

		} else if (ArenaPlayer.getArena(player) != null) {
			// Cancel if player is breaking outside the arena
			Common.tell(player, Messages.Ingame.Players.BREAK_OUTSIDE_ARENA);

			event.setCancelled(true);
			return;

		} else
			// Neither the player nor the block are in an arena
			return;

		// Let the arena handle other cases
		try {
			blockArena.onBlockBreak(player, block, event);

		} catch (final ArenaPipelineEndException e) {
			// Returned
		}

		if (!event.isCancelled())
			blockArena.getBrokenBlocks().put(block.getLocation(), block.getState());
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
		if (arena != null)
			try {
				arena.onExplosion(centerLocation, blocks, event);

			} catch (final ArenaPipelineEndException e) {
				// Returned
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

			// Give max duration to every player if the setting is disabled
			if (Settings.Ingame.Potions.IGNORE_POTION_SPLASH_DISTANCE)
				event.setIntensity(entity, 1);

			// Prevent shooter's enemies from getting the effect
			if (!Settings.Ingame.Potions.GIVE_SPLASHED_POTION_TO_ENEMY && !team.equals(ArenaPlayer.getAssignedTeam((Player) entity)))
				event.setIntensity(entity, 0);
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
	// Compatibility classes
	// -----------------------------------------------------------------------------------

	/**
	 * Isolated listener for older versions compatibility
	 */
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

	/**
	 * Isolated listener for older versions compatibility
	 */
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

	/**
	 * Isolated listener for older versions compatibility
	 */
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