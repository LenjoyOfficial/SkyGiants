package me.lenjoy.skygiants.model.arena;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import javax.annotation.Nullable;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.beast.Beast;
import me.lenjoy.skygiants.comp.Compatibility;
import me.lenjoy.skygiants.menu.ArenaEditorMenu;
import me.lenjoy.skygiants.model.ArenaDeathCause;
import me.lenjoy.skygiants.model.ArenaJoinMode;
import me.lenjoy.skygiants.model.ArenaLocationType;
import me.lenjoy.skygiants.model.ArenaPipelineEndException;
import me.lenjoy.skygiants.model.PlayerState;
import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.model.SGTeam;
import me.lenjoy.skygiants.model.ScoreSystem;
import me.lenjoy.skygiants.model.TeamLocationType;
import me.lenjoy.skygiants.model.arena.animation.FightTitleAnimation;
import me.lenjoy.skygiants.model.arena.controller.ArenaTaskScheduler;
import me.lenjoy.skygiants.model.arena.controller.ArenaWorldController;
import me.lenjoy.skygiants.model.arena.hologram.ShopHologram;
import me.lenjoy.skygiants.settings.Messages;
import me.lenjoy.skygiants.settings.Settings;
import me.lenjoy.skygiants.settings.Sounds;
import me.lenjoy.skygiants.tool.SpectatorToolLeave;
import me.lenjoy.skygiants.tool.SpectatorToolOptions;
import me.lenjoy.skygiants.tool.SpectatorToolPlayerMenu;
import me.lenjoy.skygiants.tool.ToolEditorMenu;
import me.lenjoy.skygiants.tool.ToolLeaveLobby;
import me.lenjoy.skygiants.util.Constants;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Giant;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.Cancellable;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.ItemUtil;
import org.mineacademy.fo.MathUtil;
import org.mineacademy.fo.Messenger;
import org.mineacademy.fo.PlayerUtil;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.collection.StrictMap;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.model.RandomNoRepeatPicker;
import org.mineacademy.fo.model.Replacer;
import org.mineacademy.fo.model.Variables;
import org.mineacademy.fo.region.Region;
import org.mineacademy.fo.remain.CompAttribute;
import org.mineacademy.fo.remain.CompMetadata;
import org.mineacademy.fo.remain.CompSound;
import org.mineacademy.fo.remain.Remain;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

public class Arena {

	private static final Compatibility COMP = SkyGiantsPlugin.getCompatibility();

	@Getter
	private final String name;
	@Getter @Setter
	private ArenaGroup group;

	@Getter @Setter
	private ArenaState state;

	private ScoreSystem scoreSystem;

	/**
	 * The player who is currently editing this arena, null when nobody is editing
	 */
	@Getter
	private ArenaPlayer editor;

	@Getter
	private final ArenaSettings settings;
	@Getter
	private final ArenaWorldController worldController;
	@Getter
	private final ArenaTaskScheduler taskScheduler;
	@Getter
	private final ArenaBroadcaster broadcaster;
	@Getter
	private final ArenaScoreboard scoreboard;

	private final Map<UUID, ArenaPlayer> players = new HashMap<>();

	private ArenaEditorMenu editorMenu;

	private final StrictMap<String, ArenaTeam> teamStatistics = new StrictMap<>();

	/**
	 * The beast in the center. It is null if it isn't spawned at the moment
	 */
	@Getter
	private ActiveBeast currentBeast = null;

	/**
	 * Creates a new arena instance with the given name and group.
	 *
	 * @param name the arena's name
	 */
	public Arena(final String name, final ArenaGroup group) {
		this.name = name;
		this.group = group;

		this.settings = createSettings();

		// Put after ArenaSettings because the teams are loaded in the settings
		for (final SGTeam team : settings.getTeams())
			teamStatistics.put(team.getName(), new ArenaTeam(team));

		this.worldController = new ArenaWorldController(this);
		this.taskScheduler = new ArenaTaskScheduler(this);
		this.broadcaster = new ArenaBroadcaster(this);
		this.scoreboard = createScoreboard();
		this.scoreSystem = new ScoreSystem(this);

		if (state != ArenaState.EDITING)
			worldController.scanAndFillOres(null);

		group.registerArena(this);
	}

	/**
	 * Return a new instance of the settings for this arena class
	 * <br>
	 * Override for your custom arena!
	 *
	 * @return
	 */
	protected ArenaSettings createSettings() {
		return new ArenaSettings(this);
	}

	/**
	 * Return a new instance of the scoreboard for this arena class
	 * <br>
	 * Override for your custom arena!
	 *
	 * @return
	 */
	protected ArenaScoreboard createScoreboard() {
		return new ArenaScoreboard(this);
	}

	public boolean isCompleted() {
		for (final ArenaLocationType type : ArenaLocationType.values())
			if (settings.getArenaLocation(type) == null)
				return false;

		for (final SGTeam team : settings.getTeams())
			if (!settings.isTeamCompleted(team))
				return false;

		return settings.isArenaRegionSet() && settings.isCenterRegionSet();
	}

	/**
	 * Shortcut for {@code getSettings().getArenaRegion().getWorld()}
	 */
	public @Nullable World getWorld() {
		if (settings.getArenaRegion() == null)
			return null;

		return settings.getArenaRegion().getWorld();
	}

	@Override
	public final boolean equals(final Object obj) {
		return this == obj || (obj instanceof Arena && ((Arena) obj).getName().equals(name));
	}

	// --------------------------------------------------------------------------------
	// Player management
	// --------------------------------------------------------------------------------

	/**
	 * Puts the player in this game if it hasn't started yet
	 *
	 * @param player
	 */
	public final void joinPlayer(@NonNull final Player player, final ArenaJoinMode mode) {
		final SGPlayer cache = SGPlayer.getCache(player);
		final ArenaPlayer ingameData = new ArenaPlayer(cache);

		if (!canJoin(player, mode))
			return;

		// Enable modifying the world
		if (mode == ArenaJoinMode.EDITING && state != ArenaState.EDITING) {

			// Kick out waiting players from the lobby
			final List<Player> players = getAllPlayers();

			// Kick playing players from this arena
			if (!players.isEmpty())
				for (final Player otherPlayer : players) {
					leavePlayer(otherPlayer);

					Messenger.error(otherPlayer, Replacer.replaceArray(Messages.Commands.Errors.KICKED_ARENA_MAINTENANCE,
							"arena", name));
				}

			try {
				worldController.restoreWorld();

			} catch (final Exception e) {
				Common.error(e, "Error while restoring world for arena " + name + " before editing");
				return;
			}
		}

		cache.setArena(this);
		cache.storeLastState(Constants.State.BEFORE_JOIN, new PlayerState(player));

		if (mode != ArenaJoinMode.EDITING)
			players.put(player.getUniqueId(), ingameData);

		if (mode == ArenaJoinMode.SPECTATING) {
			markAsSpectator(player);

		} else {
			PlayerUtil.normalize(player, true);
			player.setMaxHealth(20);
			player.setHealth(20);

			if (mode == ArenaJoinMode.PLAYING) {
				ingameData.setMode(mode);

				// Set up the player for lobby
				try {
					onLobbyJoin(player);

				} catch (final Throwable t) {
					Common.error(t, "Couldn't put player " + player.getName() + " into arena " + name);
					ingameData.setMode(null);

					return;
				}

				player.teleport(settings.getArenaLocation(ArenaLocationType.WAITING));

				final int nTeams = settings.getTeams().size();
				if (isWaiting() && players.size() >= group.getMinPlayers())
					// If there are enough players, start the countdown
					launchStartCountdown();

				else if (isStarting() && players.size() >= group.getTeamSize() * nTeams && taskScheduler.shouldShortenStartCountdown()) {
					// But if the lobby is full, start the countdown again with the full lobby countdown
					taskScheduler.startFullLobbyCountdown();

				}
				else
					scoreboard.updateScoreboards();

			} else {
				getWorld().setAutoSave(true);

				// Mark the arena as being edited
				editor = ingameData;
				state = ArenaState.EDITING;
				settings.setSetup(false);

				// Set up the player for editing
				try {
					onEditStart(player);

				} catch (final Throwable t) {
					Common.error(t, "Couldn't put player " + player.getName() + " into arena " + name);

					return;
				}

				Common.runLater(5, () -> player.teleport(settings.getArenaLocation(ArenaLocationType.BEAST)));
				ingameData.setMode(mode);

				editorMenu = new ArenaEditorMenu(this);
			}
		}
	}

	/**
	 * Checks if the player is able to join this arena with the given mode
	 *
	 * @param player
	 * @param mode
	 * @return
	 */
	protected boolean canJoin(final Player player, final ArenaJoinMode mode) {
		final SGPlayer cache = SGPlayer.getCache(player);

		// Player wants join another arena, but they are already in one
		if (mode != ArenaJoinMode.SPECTATING && cache.getArena() != null) {
			final ArenaPlayer ingameData = cache.getArena().getIngameData(player);
			Messenger.error(player, Replacer.replaceArray(ingameData.getMode() == ArenaJoinMode.EDITING ?
							Messages.Commands.Errors.ALREADY_EDITING :
							Messages.Commands.Errors.ALREADY_PLAYING,
					"arena", cache.getArena().name)
			);

			return false;

		} else if (mode != ArenaJoinMode.EDITING && !settings.isSetup()) {
			Messenger.error(player, Messages.Commands.Errors.STATE_ERRORS.get(state));

			return false;

		} else if (mode == ArenaJoinMode.PLAYING && (hasStarted() || isEnding())) {
			Messenger.error(player, Messages.Commands.Errors.STATE_ERRORS.get(state));

			// Inform the player that they can spectate the arena instead
			if (hasStarted())
				broadcaster.tell(player, true, Replacer.replaceArray(Messages.Commands.CAN_SPECTATE_ARENA,
						"arena", name)
				);

			return false;

		} else if (mode == ArenaJoinMode.PLAYING && players.size() >= group.getTeamSize() * settings.getTeams().size()) {
			Messenger.error(player, Messages.Commands.Errors.FULL_LOBBY);

			return false;

		} else if (mode == ArenaJoinMode.SPECTATING && !hasStarted()) {
			Messenger.error(player, Messages.Commands.Errors.STATE_ERRORS.get(state));

			return false;

		} else if (mode == ArenaJoinMode.EDITING && !isBeingEdited() && !isWaiting() && !isStarting()) {
			Messenger.error(player, Messages.Commands.Errors.STATE_ERRORS.get(state));

			return false;

		} else if (mode == ArenaJoinMode.EDITING && editor != null && !cache.equals(editor)) {
			Messenger.error(player, Replacer.replaceArray(Messages.Commands.Errors.SOMEONE_ELSE_ALREADY_EDITING,
					"arena", name,
					"player", editor.getPlayer().getName())
			);

			return false;
		}

		return true;
	}

	/**
	 * Prepares the player for entering the lobby
	 *
	 * @param player
	 */
	protected void onLobbyJoin(final Player player) {
		player.setGameMode(GameMode.ADVENTURE);

		ToolLeaveLobby.getInstance().addItem(player);

		if (!scoreboard.isViewing(player))
			scoreboard.setupScoreboard(player, ArenaJoinMode.PLAYING);

		broadcaster.broadcast(player, Settings.PREFIX_GLOBAL_MESSAGES, Messages.Lobby.JOIN);
	}

	/**
	 * Prepares the player for editing the arena
	 *
	 * @param player
	 */
	protected void onEditStart(final Player player) {
		player.setGameMode(GameMode.CREATIVE);

		ToolEditorMenu.getInstance().give(player, 4);
		Common.runLater(8, () -> settings.startVisualizing());

		broadcaster.tell(player, true, Replacer.replaceArray(Messages.Commands.STARTED_EDITING,
				"arena", name));
	}

	/**
	 * Opens the setup menu to the given editor
	 *
	 * @param player
	 */
	public final void openEditorMenu(@NonNull final Player player) {
		Valid.checkBoolean(editor.getPlayer().getPlayer().getName().equals(player.getName()), "Player " + player.getName() + " is not editing arena " + name);

		editorMenu.displayTo(player);
	}

	/**
	 * Shortcut for {@link #leavePlayer(Player, boolean) leavePlayer(player, false)}
	 *
	 * @param player
	 */
	public final void leavePlayer(@NonNull final Player player) {
		leavePlayer(player, false);
	}

	/**
	 * Leaves the player from this arena
	 *
	 * @param player
	 * @param canSpectate can the player spectate the game instead of leaving?
	 */
	public final void leavePlayer(@NonNull final Player player, final boolean canSpectate) {
		final SGPlayer cache = SGPlayer.getCache(player);
		final Arena arena = cache.getArena();

		if (arena == null) {
			Messenger.error(player, Messages.Commands.Errors.NOT_PLAYING);

			return;
		}

		final ArenaPlayer ingameData = arena.getIngameData(player);
		final ArenaJoinMode mode = ingameData.getMode();
		final ArenaTeam team = ingameData.getAssignedTeam();

		Valid.checkBoolean(this.equals(arena), "Trying to leave player " + player.getName() + " from arena " + name + " while in arena " + arena.name);

		// Spectate the game if player has died
		if (canSpectate && hasStarted() && mode == ArenaJoinMode.PLAYING) {
			ingameData.setOneRoundKills(0);
			CompMetadata.removeTempMetadata(player, Constants.Metadata.LAST_ATTACKER_TAG);

			markAsSpectator(player);
			return;
		}

		if (mode != ArenaJoinMode.EDITING)
			players.remove(player.getUniqueId());
		if (team != null)
			team.removePlayer(player);

		scoreboard.hideScoreboard(player);

		// Reset player
		Remain.removeBossbar(player);
		PlayerUtil.normalize(player, true);

		player.getInventory().setHeldItemSlot(0);
		player.setPlayerListName(player.getName());

		cache.resetPlayer();

		if (mode == ArenaJoinMode.EDITING) {
			getWorld().setAutoSave(false);

			try {
				settings.stopVisualizing();

			} catch (final Throwable t) {
				Common.error(t, "Error while stopping visualizing arena " + name);
			}

			editorMenu = null;
			editor = null;

		} else if (mode == ArenaJoinMode.PLAYING) {
			if (isWaiting() || isStarting()) {
				broadcaster.broadcast(player, Settings.PREFIX_GLOBAL_MESSAGES, Messages.Lobby.LEAVE);

				// Stop counting down if there are too few players remaining
				if (isStarting() && players.size() < group.getMinPlayers())
					stopStartCountdown();

			} else if (hasStarted()) {
				if (group.isWarmupEnabled() && group.addBordersOnWarmup())
					COMP.resetWorldBorderFor(player, this);

				// Eliminate the team if all of its players have left
				if (team.getPlayers().isEmpty())
					eliminateTeam(team);

				// Reset the player's spectators
				for (final ArenaPlayer spectatorCache : getPlayers(ArenaJoinMode.SPECTATING)) {
					final Player spectator = spectatorCache.getPlayer().getPlayer();

					if (spectator.getSpectatorTarget() != null && spectator.getSpectatorTarget().getName().equals(player.getName())) {
						spectatorCache.resetSpectating();
						spectator.teleport(settings.getArenaLocation(ArenaLocationType.SPECTATOR));
					}
				}

				// Stop the game if there are too few players left
				if (getPlayers(ArenaJoinMode.PLAYING).size() < group.getMinPlayers())
					stopArena(false);
			}
		}
	}

	/*
	 * Prepares the player for spectating
	 */
	private void markAsSpectator(final Player player) {
		final ArenaPlayer ingameData = getIngameData(player);

		ingameData.setMode(ArenaJoinMode.SPECTATING);

		PlayerUtil.normalize(player, true);
		Remain.removeBossbar(player);

		SpectatorToolPlayerMenu.getInstance().addItem(player);
		SpectatorToolOptions.getInstance().addItem(player);
		SpectatorToolLeave.getInstance().addItem(player);

		// Tablist name
		String tabName = Messages.Ingame.Players.SPECTATOR_TABLIST_FORMAT[0] + player.getName();

		if (Messages.Ingame.Players.SPECTATOR_TABLIST_FORMAT.length > 1)
			tabName += Messages.Ingame.Players.SPECTATOR_TABLIST_FORMAT[1];

		player.setPlayerListName(broadcaster.replaceVariables(player, tabName));

		player.teleport(settings.getArenaLocation(ArenaLocationType.SPECTATOR));
		player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 999999, 1, true, false));
		player.setGameMode(GameMode.ADVENTURE);
		player.setAllowFlight(true);
		COMP.setFlying(player, true);

		if (!scoreboard.isViewing(player))
			scoreboard.setupScoreboard(player, ArenaJoinMode.SPECTATING);

		for (final Player otherPlayer : getPlayingPlayers())
			otherPlayer.hidePlayer(player);
	}

	/**
	 * Marks this arena as set up: saves the settings and prepares the world
	 *
	 * @param editor
	 */
	public final void markAsSetUp(final Player editor) {
		Valid.checkBoolean(isBeingEdited(), "Arena " + name + " has already been set up");

		leavePlayer(editor);

		try {
			SkyGiantsPlugin.getWorldManager().backupWorld(this, getWorld());

		} catch (final Exception e) {
			Common.error(e, "Error while backing up world for arena " + name);
			return;
		}

		setState(Arena.ArenaState.WAITING);
		settings.setSetup(true);

		worldController.scanAndFillOres(() -> {
			CompSound.ENTITY_PLAYER_LEVELUP.play(editor, 1, 1);
			Common.tell(editor, "&aArena &e&l" + name + " &r&ahas been set up!");
		});
	}

	// --------------------------------------------------------------------------------
	// Arena management
	// --------------------------------------------------------------------------------

	/**
	 * Launches the countdown for the game start
	 */
	protected void launchStartCountdown() {
		state = Arena.ArenaState.STARTING;
		scoreboard.updateRows(ArenaState.STARTING);

		taskScheduler.startLobbyCountdown();
	}

	/**
	 * Stops the currently running countdown for the game start
	 */
	protected void stopStartCountdown() {
		if (state != ArenaState.STARTING || taskScheduler.getStartCountdown() == null)
			return;

		broadcaster.broadcast(Messages.Lobby.CANCEL_COUNTDOWN, null);
		COMP.playSound(getPlayingPlayers(), Sounds.LOBBY_CANCEL_COUNTDOWN);

		state = ArenaState.WAITING;

		scoreboard.updateRows(ArenaState.WAITING);
		scoreboard.updateScoreboards();

		taskScheduler.stopStartCountdown();
	}

	/**
	 * Starts the game: prepares the players and the teams, starts the scoreboard and countdowns
	 */
	public final void startGame() {
		try {
			// Team assigning
			final int nTeams = teamStatistics.size();
			for (int i = 0; i < players.size() / nTeams + 1; i++) {
				final RandomNoRepeatPicker<ArenaTeam> teamPicker = RandomNoRepeatPicker.newPicker(ArenaTeam.class);
				// Store it in a Set to make it even more random
				final Set<Player> playerChunk = new HashSet<>(getPlayingPlayers().subList(i * nTeams, Math.min(players.size(), (i + 1) * nTeams)));

				teamPicker.setItems(teamStatistics.values());

				for (final Player player : playerChunk)
					teamPicker.pickRandom().assignTo(player, getIngameData(player));
			}

			for (final ArenaTeam ingameTeam : teamStatistics.values()) {
				final List<Player> teamPlayers = ingameTeam.getPlayers();
				final SGTeam team = ingameTeam.getTeam();

				// Eliminate the team if it's empty
				if (teamPlayers.isEmpty())
					eliminateTeam(ingameTeam);

				// Spawn the entities for this team
				try {
					setupTeam(ingameTeam);

				} catch (final Throwable t) {
					Common.error(t, "Error while preparing team " + team.getName() + " for arena " + name);

					eliminateTeam(ingameTeam);
					continue;
				}

				// Prepare players
				if (!ingameTeam.isEliminated()) {
					final RandomNoRepeatPicker<Location> spawnPicker = RandomNoRepeatPicker.newPicker(Location.class);

					spawnPicker.setItems(settings.getTeamSpawns(team));

					for (final Player player : teamPlayers) {
						// Make sure everyone will teleport to a different spawn
						player.teleport(spawnPicker.pickRandom());
						player.setGameMode(GameMode.SURVIVAL);

						CompAttribute.ATTACK_SPEED.set(player, 10);

						// Starter kit
						final PlayerInventory inventory = player.getInventory();

						inventory.clear();

						for (final ItemCreator item : group.getStartingKit())
							// Color the item with the team's color
							item.color(team.getColor()).give(player);
					}
				}
			}

			// Remove the lobby
			if (Settings.Lobby.REMOVE_WAITING_LOBBY && settings.getWaitingRegion().isWhole())
				for (final Block block : settings.getWaitingRegion().getBlocks())
					if (block.getType() != Material.AIR)
						block.setType(Material.AIR);

			// Start the scoreboard
			scoreboard.onArenaStart();

			// Start watching invisible players if enabled
			if (Settings.Ingame.Potions.HIDE_INVIS_PLAYER_ARMOR)
				taskScheduler.startWatcher(ArenaTaskScheduler.WatcherType.INVISIBLE_PLAYERS);

			// Start warmup or the fight if the arena group disabled warmup
			if (group.isWarmupEnabled()) {
				state = ArenaState.WARMUP;

				if (group.addBordersOnWarmup())
					COMP.setupWorldBorders(this);

				taskScheduler.startWarmupCountdown();

			} else
				beginFight();

		} catch (final Throwable t) {
			for (final Player player : getPlayingPlayers())
				Messenger.error(player, "There was an error trying to start the arena. Kicking you out for safety.");

			Common.error(t, "Failed to start arena " + name + "!");

			stopArena(true);
		}
	}

	/**
	 * Prepares the team for the game start
	 *
	 * @param ingameTeam
	 * @return
	 */
	protected void setupTeam(final ArenaTeam ingameTeam) {
		// Don't spawn any entity if the team is eliminated
		if (Settings.Shop.REMOVE_SHOP_ON_ELIMINATE && ingameTeam.isEliminated())
			return;

		// Spawn the shop villager and its hologram and store them
		final SGTeam team = ingameTeam.getTeam();
		final Location shopLocation = settings.getTeamLocation(team, TeamLocationType.SHOP);
		final LivingEntity villager = COMP.spawnShopVillager(ingameTeam, this);

		final Region shopRegion = new Region(shopLocation.clone().add(2, 2, 2), shopLocation.clone().subtract(2, 2, 2));

		ingameTeam.setShopVillager((Villager) villager);
		ingameTeam.setShopRegion(shopRegion);

		//final Hologram shopHologram = DHAPI.createHologram(name + "_" + team.getName() + "_Shop", settings.getTeamLocation(team, TeamLocationType.SHOP).clone().add(0, 2.7, 0), false,
		//		Common.convert(Messages.Shop.HOLOGRAM_LORE, line -> broadcaster.replaceVariables(team, null, line)));
		final ShopHologram hologram = new ShopHologram(this, ingameTeam);

		ingameTeam.setShopHologram(hologram);

		// Spawn the giant if this team is not eliminated and store it
		if (!ingameTeam.isEliminated()) {
			final Location giantLocation = settings.getTeamLocation(team, TeamLocationType.GIANT);
			final Giant giant = COMP.spawnGiant(ingameTeam, this);

			final Region giantRegion = new Region(giantLocation.clone().add(4, 20, 4), giantLocation.clone().subtract(4, 5, 4));

			ingameTeam.setGiant(giant);
			ingameTeam.setGiantRegion(giantRegion);

			// Display the giant bossbar
			broadcaster.tellTeamGiantHealth(ingameTeam, Messages.Ingame.Giant.GIANT_HEALTH_PROGRESS);
		}
	}

	/**
	 * Ends warmup, extends the borders and begins the fight for the players
	 */
	public final void beginFight() {
		state = ArenaState.INGAME;

		if (group.isWarmupEnabled() && group.addBordersOnWarmup())
			COMP.resetWorldBorders(this);

		// Start attacking players near their enemy giants
		taskScheduler.startWatcher(ArenaTaskScheduler.WatcherType.PLAYERS_AROUND_GIANTS);

		for (final Player player : getPlayingPlayers())
			new FightTitleAnimation(player).launch(false);

		// Start the main game heartbeat
		taskScheduler.startBeastCountdown();
		taskScheduler.startHeartbeat();
	}

	/**
	 * Ticks the game: updates the players' displays and counts down the beast timer
	 */
	public final void tickArena() {
		// Display statistics for players
		for (final ArenaTeam team : getAliveTeams()) {
			broadcaster.tellTeamGiantHealth(team, Messages.Ingame.Giant.GIANT_HEALTH_PROGRESS);

			for (final Player player : team.getPlayers()) {
				final ArenaPlayer ingameData = getIngameData(player);
				if (ingameData == null)
					continue;

				// Add gold to the players periodically
				ingameData.addGameGold(group.getGoldsPerSecond());

				/*final StringBuilder actionBar = new StringBuilder();

				// Build the actionbar from the elements
				for (final Iterator<ActionBarElement> iterator = ActionBar.PLAYER_BAR_ELEMENTS.iterator(); iterator.hasNext(); ) {
					final ActionBarElement element = iterator.next();

					actionBar.append(element.formatForPlayer(player, this));

					if (iterator.hasNext())
						actionBar.append(ActionBar.PLAYER_BAR_SEPARATOR);
				}*/

				Remain.sendActionBar(player, Variables.replace(Messages.Ingame.Players.ACTION_BAR, player));
			}
		}

		if (state == ArenaState.INGAME)
			// If the beast died, start the beast countdown
			if (currentBeast == null && taskScheduler.getBeastCountdown() == null) {
				taskScheduler.cancelWatcher(ArenaTaskScheduler.WatcherType.PLAYERS_AROUND_BEAST);
				taskScheduler.startBeastCountdown();
			}

		scoreboard.updateAllScoreboards();
	}

	/**
	 * Spawns a new beast for this game and announces it
	 */
	public final void spawnBeast() {
		// Remove the previous beast's reward from the players
		for (final ArenaTeam team : teamStatistics.values()) {
			final PotionEffect reward = team.getBeastReward();
			if (reward == null)
				continue;

			for (final Player player : team.getPlayers())
				player.removePotionEffect(reward.getType());

			team.setBeastReward(null);
		}

		taskScheduler.stopBeastCountdown();
		final Beast<?> beast = Beast.getRandomBeast();

		try {
			// Spawn the beast and start watching players around it
			final Creature entity = SkyGiantsPlugin.getCompatibility().spawnBeast(beast, this);
			this.currentBeast = new ActiveBeast(this, beast, entity);

			// Let subclasses further handle beast spawning
			onBeastSpawn();

		} catch (final Throwable t) {
			Common.error(t, "Error while spawning beast " + beast.getName() + " for arena " + name);

			this.currentBeast = null;
			taskScheduler.startBeastCountdown();

			return;
		}

		taskScheduler.startWatcher(ArenaTaskScheduler.WatcherType.PLAYERS_AROUND_BEAST);
	}

	/**
	 * Called when a new beast spawns for this game
	 */
	protected void onBeastSpawn() {
		broadcaster.broadcast(Settings.PREFIX_GLOBAL_MESSAGES, Replacer.replaceArray(Messages.Ingame.Beast.BEAST_SPAWNED,
				"name", currentBeast.getBeast().getName())
		);
	}

	/**
	 * Eliminates a team from the game completely.
	 *
	 * @param team the team to eliminate
	 */
	public final void eliminateTeam(final ArenaTeam team) {
		team.setEliminated(true);
		cleanUpTeam(team, Settings.Shop.REMOVE_SHOP_ON_ELIMINATE);
	}

	public final void endGame(final boolean shouldSomeoneWin) {
		if (state != ArenaState.INGAME)
			return;

		final List<ArenaTeam> aliveTeams = getAliveTeams();
		final ArenaTeam winnerTeam = shouldSomeoneWin && !aliveTeams.isEmpty()  ? aliveTeams.iterator().next() : null;

		try {
			final Map<UUID, Double> scores = scoreSystem.calculateScores();

			// TODO game end
			for (final ArenaPlayer cache : players.values()) {
				final Player player = cache.getPlayer().getPlayer();
				final ArenaTeam ingameTeam = cache.getAssignedTeam();
				final SGTeam team = ingameTeam.getTeam();

				if (ingameTeam.equals(winnerTeam))
					broadcaster.tell(player, true, "&f\n&aCongrats you won!\n&f");
				else if (winnerTeam != null)
					broadcaster.tell(player, true, "&f\n" + winnerTeam.getTeam().getColoredName() + " Team &awon!\n&f");

				broadcaster.tell(player, true, "Your score: &e" + scores.get(player.getUniqueId()));
				broadcaster.tell(player, true, "Team statistics for " + team.getColoredName() + "&r:");
				broadcaster.tell(player, true, " - Beast kills: &e" + ingameTeam.getBeastKills());
				broadcaster.tell(player, true, "Your statistics:");
				broadcaster.tell(player, true, " - Kills: &e" + cache.getKills());
				broadcaster.tell(player, true, " - Deaths: &e" + cache.getDeaths());
				broadcaster.tell(player, true, " - Final kills: &e" + cache.getFinalKills());
				broadcaster.tell(player, true, " - Wanted kills: &e" + cache.getWantedKills());
				broadcaster.tell(player, true, " - Giant damage: &e" + cache.getGiantDamage());
				broadcaster.tell(player, true, " - Beast damage: &e" + cache.getBeastDamage());
				broadcaster.tell(player, true, "");
			}

		} catch (final Throwable t) {
			Common.error(t, "Error during game end for arena " + name);
		}

		stopArena(false);
	}

	/**
	 * Ends the game after waiting 5 seconds if not forcing and there are players left
	 *
	 * @param instant if true, it will end the game instantly no matter how many players are playing
	 */
	public final void stopArena(final boolean instant) {
		switch (state) {
			case WARMUP:
				if (group.isWarmupEnabled() && group.addBordersOnWarmup())
					COMP.resetWorldBorders(this);

				taskScheduler.stopWarmupCountdown();
				break;

			case INGAME:
				taskScheduler.stopHeartbeat();
				taskScheduler.stopBeastCountdown();
				taskScheduler.cancelWatchers();
				break;

			case WAITING:
			case STARTING:
				taskScheduler.stopStartCountdown();
				break;
			default:
				return;
		}

		for (final Player player : getPlayingPlayers()) {
			player.setHealth(Remain.getMaxHealth(player));

			for (final PotionEffect effect : player.getActivePotionEffects())
				player.removePotionEffect(effect.getType());

			getIngameData(player).removeWantedHologram();
		}

		scoreboard.stopAllScoreboards();
		state = ArenaState.ENDING;

		if (instant || players.isEmpty())
			cleanUpArena(instant);
		else
			Common.runLater(5 * 20, () -> cleanUpArena(false));
	}

	/*
	 * Removes the giants, shop villagers, restores waiting lobby, placed/broken blocks
	 * and unregisters the health objectives.
	 */
	private void cleanUpArena(final boolean instant) {
		for (final ArenaTeam ingameTeam : teamStatistics.values()) {
			cleanUpTeam(ingameTeam, true);

			final SGTeam team = ingameTeam.getTeam();
			teamStatistics.override(team.getName(), new ArenaTeam(team));
		}

		// First, show other players to the arena players
		for (final Player player : getPlayingPlayers())
			for (final Player otherPlayer : getAllPlayers())
				player.showPlayer(otherPlayer);

		// Then leave the players
		for (final Player player : getAllPlayers())
			try {
				leavePlayer(player);

			} catch (final Exception e) {
				Common.error(e, "Error while trying to leave " + player.getName() + " from arena " + name);
			}

		players.clear();

		// Remove the beast
		if (currentBeast != null)
			removeBeast(null);

		// Reset scoreboard
		if (scoreboard.getTabHealth() != null)
			try {
				scoreboard.getTabHealth().unregister();
			} catch (final Exception ignored) {
			}

		if (scoreboard.getBelowNameHealth() != null)
			try {
				scoreboard.getBelowNameHealth().unregister();
			} catch (final Exception ignored) {
			}

		try {
			onStop();

		} catch (final Throwable t) {
			Common.error(t, "Error while stopping arena " + name);
		}

		worldController.clearBlocks();

		if (SkyGiantsPlugin.getInstance().isEnabled()) {
			scoreboard.updateRows(Arena.ArenaState.WAITING);
			scoreboard.updateScoreboards();

			try {
				resetWorld();
			} catch (final Exception e) {
				Common.error(e, "Error while resetting world for arena " + name + ", returning to editing state");
				state = ArenaState.EDITING;
				return;
			}

			state = ArenaState.WAITING;

		} else {
			// Plugin is being disabled, unload the world manually to avoid saving it
			Bukkit.unloadWorld(getWorld(), false);
		}
	}

	/*
	 * Resets the arena world and fills the ores again
	 */
	private void resetWorld() {
		// Restore blocks
		worldController.restoreWorld();

		// Reset ores
		if (!SkyGiantsPlugin.isReloading())
			worldController.fillOres(null);
	}

	/*
	 * Cleans the team's giant and shop
	 */
	private void cleanUpTeam(final ArenaTeam team, final boolean removeShop) {
		if (team.getGiant() != null) {
			final Giant giant = team.getGiant();

			if (!giant.isDead())
				giant.remove();
		}

		final Villager villager = team.getShopVillager();
		//final Hologram hologram = getTeamTag(team, "ShopHologram", Hologram.class);
		final ShopHologram hologram = team.getShopHologram();

		if (removeShop && villager != null)
			villager.remove();

		if (removeShop && hologram != null)
			hologram.remove();
	}

	/**
	 * Called when a game stops
	 */
	protected void onStop() {
	}

	// --------------------------------------------------------------------------------
	// Ingame events
	// --------------------------------------------------------------------------------

	/**
	 * Called when a player attacks another player, both in this arena
	 *
	 * @param victim
	 * @param attacker
	 * @param event
	 */
	protected void onPvP(final Player victim, final Player attacker, final EntityDamageByEntityEvent event) {
	}

	/**
	 * Called when a player attacks an unknown entity
	 *
	 * @param victim
	 * @param attacker
	 * @param event
	 */
	protected void onPlayerAttack(final Entity victim, final Player attacker, final EntityDamageByEntityEvent event) {
	}

	/**
	 * Called when a player gets damaged
	 *
	 * @param victim
	 * @param event
	 */
	protected void onPlayerDamage(final Player victim, final EntityDamageEvent event) {
	}

	/**
	 * Called when a player dies but can respawn, killer may be null
	 *
	 * @param victim
	 * @param killer
	 * @param event
	 */
	protected void onPlayerDeath(final Player victim, final Entity killer, final EntityDamageEvent event) {
	}

	/**
	 * Called when a player dies but can respawn, killer may be null
	 *
	 * @param victim
	 * @param killer
	 * @param event
	 */
	protected void onPlayerDeathCanRespawn(final Player victim, final Entity killer, final EntityDamageEvent event) {
	}

	/**
	 * Called when a player dies and will be eliminated, killer may be null
	 *
	 * @param victim
	 * @param killer
	 * @param event
	 */
	protected void onPlayerFinalDeath(final Player victim, final Entity killer, final EntityDamageEvent event) {
	}

	/**
	 * Called when a player attacks a giant
	 *
	 * @param victim
	 * @param attacker
	 * @param event
	 */
	protected void onGiantDamage(final Giant victim, final Player attacker, final EntityDamageByEntityEvent event) {
	}

	/**
	 * Called when a player kills another team's giant
	 *
	 * @param victim
	 * @param killer
	 * @param killerTeam
	 * @param event
	 */
	protected void onGiantDeath(final Giant victim, final Player killer, final ArenaTeam killerTeam, final EntityDeathEvent event) {
	}

	/**
	 * Called when a player attacks a beast
	 *
	 * @param victim
	 * @param attacker
	 * @param event
	 */
	protected void onBeastDamage(final Creature victim, final Player attacker, final EntityDamageByEntityEvent event) {
	}

	/**
	 * Called when a player kills another team's giant
	 *
	 * @param victim
	 * @param killer
	 * @param killerTeam
	 * @param event
	 */
	protected void onBeastDeath(final Creature victim, final Player killer, final ArenaTeam killerTeam, final EntityDamageByEntityEvent event) {
	}

	/**
	 * Called when a player clicks on a block or in the air
	 *
	 * @param player
	 * @param event
	 */
	protected void onClick(final Player player, final PlayerInteractEvent event) {
	}

	/**
	 * Called when a player right clicks on an entity
	 *
	 * @param player
	 * @param event
	 */
	protected void onEntityClick(final Player player, final Entity clicked, final PlayerInteractAtEntityEvent event) {
	}

	/**
	 * Called when a player places a block
	 *
	 * @param player
	 * @param block
	 * @param event
	 */
	protected void onBlockPlace(final Player player, final Block block, final BlockPlaceEvent event) {
	}

	/**
	 * Called when a player breaks a block
	 *
	 * @param player
	 * @param block
	 * @param event
	 */
	protected void onBlockBreak(final Player player, final Block block, final BlockBreakEvent event) {
	}

	/**
	 * Called when a player picks up an item
	 *
	 * @param player
	 * @param item
	 * @param event
	 */
	protected void onItemPickup(final Player player, final Item item, final PlayerPickupItemEvent event) {
	}

	/**
	 * Called when a player sends a chat message
	 *
	 * @param player
	 * @param message
	 * @param event
	 */
	protected void onChat(final Player player, final String message, final AsyncPlayerChatEvent event) {
	}

	/**
	 * Called when a player teleports for some reason in an arena
	 *
	 * @param player
	 * @param from
	 * @param to
	 * @param event
	 */
	protected void onTeleport(final Player player, final Location from, final Location to, final PlayerTeleportEvent event) {
	}

	/**
	 * Called when a player moves
	 *
	 * @param player
	 * @param from   the location before the player moved
	 * @param to     the location after the player moves
	 * @param event
	 */
	protected void onMove(final Player player, final Location from, final Location to, final PlayerMoveEvent event) {
	}

	/**
	 * Called when a block or entity explodes in the arena
	 *
	 * @param centerLocation
	 * @param blocks
	 * @param event
	 */
	protected void onExplosion(final Location centerLocation, final List<Block> blocks, final Cancellable event) {
	}

	/**
	 * Returns true if the player can respawn when they're killed again, or false
	 * if they will be eliminated
	 *
	 * @param player
	 * @return
	 */
	public boolean canPlayerRespawn(final ArenaPlayer player) {
		return player.getAssignedTeam() == null || !player.getAssignedTeam().isEliminated();
	}

	/**
	 * Marks the end of the event pipeline
	 */
	protected final void returnHandled() {
		throw new ArenaPipelineEndException();
	}

	// --------------------------------------------------------------------------------
	// Accesing players and teams
	// --------------------------------------------------------------------------------

	/**
	 * Attempts to find the cache for this player in this arena's playing, spectating
	 * and editing players, returning null if not found
	 *
	 * @param player
	 * @return
	 */
	public final ArenaPlayer getIngameData(final Player player) {
		if (editor != null && player.getUniqueId().equals(editor.getPlayer().getUuid()))
			return editor;

		return players.get(player.getUniqueId());
	}

	/**
	 * Returns a list of the players who have joined in the given mode.
	 * If the mode is null, all the arena's players will be returned
	 *
	 * @param mode
	 * @return A new list containing the players
	 */
	public final List<ArenaPlayer> getPlayers(final ArenaJoinMode mode) {
		final List<ArenaPlayer> list = new ArrayList<>(players.values());

		list.removeIf(player -> mode != null && player.getMode() != mode);

		return list;
	}

	/**
	 * Returns a list of the playing players
	 *
	 * @return
	 */
	public List<Player> getPlayingPlayers() {
		return Common.convert(getPlayers(ArenaJoinMode.PLAYING), p -> p.getPlayer().getPlayer());
	}

	/**
	 * Returns a list of only the alive players (not dead nor spectating)
	 *
	 * @return
	 */
	public List<Player> getAlivePlayers() {
		final List<ArenaPlayer> list = new ArrayList<>(players.values());
		list.removeIf(data -> data.getMode() == ArenaJoinMode.SPECTATING || data.isDead());

		return Common.convert(list, p -> p.getPlayer().getPlayer());
	}

	/**
	 * Returns a list containing the playing and spectating players
	 *
	 * @return
	 */
	public List<Player> getAllPlayers() {
		return Common.convert(players.values(), p -> p.getPlayer().getPlayer());
	}

	/**
	 * Returns a list of the spectating players
	 *
	 * @return
	 */
	public List<Player> getSpectators() {
		return Common.convert(getPlayers(ArenaJoinMode.SPECTATING), p -> p.getPlayer().getPlayer());
	}

	/**
	 * Tries to find the team the giant is in, returns null if it doesn't belong
	 * to any of the teams
	 *
	 * @param giant
	 * @return
	 */
	public ArenaTeam getGiantsTeam(@NonNull final Giant giant) {
		for (final ArenaTeam team : teamStatistics.values()) {
			final Giant teamGiant = team.getGiant();

			if (teamGiant != null && giant.getUniqueId().equals(teamGiant.getUniqueId()))
				return team;
		}

		return null;
	}

	/**
	 * Returns a list of the teams which have not been eliminated
	 *
	 * @return
	 */
	public List<ArenaTeam> getAliveTeams() {
		final List<ArenaTeam> list = new ArrayList<>();

		for (final ArenaTeam team : teamStatistics.values())
			if (!team.isEliminated())
				list.add(team);

		return list;
	}

	// --------------------------------------------------------------------------------
	// Team statistics
	// --------------------------------------------------------------------------------

	/**
	 * Returns the statistics for the given team
	 *
	 * @param team
	 * @return
	 */
	public ArenaTeam getTeamStatistics(final SGTeam team) {
		Valid.checkNotNull(team, "Team cannot be null");

		return teamStatistics.get(team.getName());
	}

	/**
	 * Adds the given arena's beast reward to this team, throwing an exception if
	 * the arena doesn't have a spawned beast
	 *
	 * @param team
	 */
	public final void addBeastReward(final ArenaTeam team, final Player attacker) {
		Valid.checkNotNull(currentBeast, "Arena " + name + " doesn't have a spawned beast");

		final PotionEffect potionReward = currentBeast.getBeast().getPotionReward();

		for (final Player player : team.getPlayers())
			potionReward.apply(player);

		team.setBeastReward(potionReward);

		// Broadcast the kill message
		final String replaced = Replacer.replaceArray(Messages.Ingame.Beast.BEAST_KILLED,
				"potionEffect", ItemUtil.bountifyCapitalized(potionReward.getType().getName()),
				"amplifier", potionReward.getAmplifier() + 1,
				"romanAmplifier", MathUtil.toRoman(potionReward.getAmplifier() + 1));

		if ("team".equals(Messages.Ingame.Beast.BEAST_KILL_MESSAGE_TARGET))
			broadcaster.tellTeam(team, Settings.PREFIX_GLOBAL_MESSAGES, replaced);

		else if ("all".equals(Messages.Ingame.Beast.BEAST_KILL_MESSAGE_TARGET))
			broadcaster.broadcast(attacker, Settings.PREFIX_GLOBAL_MESSAGES, replaced);
	}

	/**
	 * Removes this beast from the given arena
	 *
	 * @param killer
	 */
	public final void removeBeast(@Nullable final ArenaTeam killer) {
		currentBeast.onRemove(killer);
		currentBeast = null;
	}

	// --------------------------------------------------------------------------------
	// States
	// --------------------------------------------------------------------------------

	/**
	 * @return If the arena is being edited by someone
	 */
	public boolean isBeingEdited() {
		return state == ArenaState.EDITING;
	}

	/**
	 * @return If the lobby is waiting for players
	 */
	public boolean isWaiting() {
		return state == ArenaState.WAITING;
	}

	/**
	 * @return If the lobby is starting
	 */
	public boolean isStarting() {
		return state == ArenaState.STARTING;
	}

	/**
	 * @return If the arena is in warmup or ingame state
	 */
	public boolean hasStarted() {
		return state == ArenaState.WARMUP || state == ArenaState.INGAME;
	}

	/**
	 * @return If the arena is ending
	 */
	public boolean isEnding() {
		return state == ArenaState.ENDING;
	}

	// --------------------------------------------------------------------------------
	// Chat message broadcasting
	// --------------------------------------------------------------------------------

	/**
	 * Broadcasts how many seconds left until the game starts
	 */
	public void broadcastCountdown() {
		broadcaster.broadcast(Settings.PREFIX_GLOBAL_MESSAGES, Messages.Lobby.COUNTDOWN);

		COMP.playSound(getPlayingPlayers(), Sounds.LOBBY_COUNTDOWN);
	}

	/**
	 * Broadcasts a death message with the victim, attacker and the cause of the death
	 *
	 * @param victim
	 * @param killer
	 * @param cause
	 * @param isFinal if the victim can no longer respawn
	 */
	public void broadcastDeathMessage(final Player victim, final Entity killer, final EntityDamageEvent.DamageCause cause, final boolean isFinal) {
		ArenaDeathCause deathCause = killer != null ? ArenaDeathCause.KILL_BY_PLAYER : ArenaDeathCause.UNKNOWN;

		switch (cause) {
			case VOID:
				deathCause = killer != null ? ArenaDeathCause.VOID_BY_PLAYER : ArenaDeathCause.VOID;
				break;

			case FALL:
				deathCause = killer != null ? ArenaDeathCause.FALL_BY_PLAYER : ArenaDeathCause.FALL;
				break;

			case FIRE:
			case FIRE_TICK:
				deathCause = ArenaDeathCause.FIRE;
				break;

			case PROJECTILE:
				deathCause = killer != null ? ArenaDeathCause.SHOT_BY_PLAYER : deathCause;
				break;

			case ENTITY_EXPLOSION:
				deathCause = killer != null ? deathCause : ArenaDeathCause.EXPLOSION;
				break;

			case POISON:
				deathCause = ArenaDeathCause.POISON;
				break;

			default:
				// Cause is already UNKNOWN
				break;
		}

		String attackerName = killer != null ? killer instanceof Player ? killer.getName() : killer.getCustomName() : "";

		// Set death cause to beast if killer is a beast
		if (killer != null && CompMetadata.hasTempMetadata(killer, Constants.Metadata.ARENA_BEAST_TAG)) {
			deathCause = ArenaDeathCause.BEAST;
			attackerName = this.currentBeast.getBeast().getName();
		}

		final SGTeam team = killer instanceof Player ? Objects.requireNonNull(getIngameData((Player) killer).getAssignedTeam(),
				"Killer " + killer.getName() + " team is null").getTeam() : null;

		broadcaster.broadcast(victim, Settings.PREFIX_GLOBAL_MESSAGES,
				Replacer.replaceArray(Messages.Ingame.Death.DEATH_TYPES.get(deathCause),
						"attacker", attackerName,
						"attackerTeamName", team != null ? team.getName() : "",
						"attackerTeamLetter", team != null ? team.getName().charAt(0) : "",
						"attackerTeamColor", team != null ? team.getColor().getChatColor() : "",
						"finalKill", isFinal ? Messages.Ingame.Death.FINAL_KILL_SUFFIX : ""));
	}

	// -----------------------------------------------------------------------------------
	// Utility
	// -----------------------------------------------------------------------------------

	/**
	 * Stores the attacker's UUID in the victim and removes it after {@link Settings.Ingame#STORE_ATTACKER_TIME}
	 * time has passed
	 *
	 * @param entity
	 * @param attacker
	 */
	public final void storeAttacker(final Entity entity, final Entity attacker) {
		CompMetadata.setTempMetadata(entity, Constants.Metadata.LAST_ATTACKER_TAG, attacker.getUniqueId());
		CompMetadata.setTempMetadata(entity, Constants.Metadata.LAST_ATTACKER_SET_TAG, System.currentTimeMillis() - 100);

		Common.runLater(Settings.Ingame.STORE_ATTACKER_TIME.getTimeTicks(), () -> {
			// Check if the last attacker wasn't updated since
			if (System.currentTimeMillis() - CompMetadata.getTempMetadata(entity, Constants.Metadata.LAST_ATTACKER_SET_TAG).asLong() >= Settings.Ingame.STORE_ATTACKER_TIME.getTimeMilliseconds())
				CompMetadata.removeTempMetadata(entity, Constants.Metadata.LAST_ATTACKER_TAG);
		});
	}

	// -----------------------------------------------------------------------------------
	// Classes
	// -----------------------------------------------------------------------------------

	/**
	 * The possible states of an arena
	 */
	@RequiredArgsConstructor
	public enum ArenaState {
		EDITING("Editing"),
		WAITING("Waiting"),
		STARTING("Starting"),
		WARMUP("Warmup"),
		INGAME("Ingame"),
		ENDING("Ending");

		@Getter
		private final String name;
	}
}
