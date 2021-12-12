package me.lenjoy.skygiants.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.UUID;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.beast.Beast;
import me.lenjoy.skygiants.comp.Compatibility;
import me.lenjoy.skygiants.menu.ArenaEditorMenu;
import me.lenjoy.skygiants.model.animation.FightTitleAnimation;
import me.lenjoy.skygiants.model.animation.RampageTitleAnimation;
import me.lenjoy.skygiants.model.animation.RespawnTitleAnimation;
import me.lenjoy.skygiants.model.countdown.ArenaBeastCountdown;
import me.lenjoy.skygiants.model.countdown.ArenaHeartbeat;
import me.lenjoy.skygiants.model.countdown.ArenaStartCountdown;
import me.lenjoy.skygiants.model.countdown.ArenaWarmupCountdown;
import me.lenjoy.skygiants.model.hologram.ShopHologram;
import me.lenjoy.skygiants.model.hologram.WantedHologram;
import me.lenjoy.skygiants.ore.Ore;
import me.lenjoy.skygiants.settings.Messages;
import me.lenjoy.skygiants.settings.Settings;
import me.lenjoy.skygiants.settings.Sounds;
import me.lenjoy.skygiants.settings.actionbar.ActionbarElement;
import me.lenjoy.skygiants.tool.SpectatorToolLeave;
import me.lenjoy.skygiants.tool.SpectatorToolOptions;
import me.lenjoy.skygiants.tool.SpectatorToolPlayerMenu;
import me.lenjoy.skygiants.tool.ToolEditorMenu;
import me.lenjoy.skygiants.tool.ToolLeaveLobby;
import me.lenjoy.skygiants.util.ArenaUtil;
import me.lenjoy.skygiants.util.Constants;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Giant;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.Villager;
import org.bukkit.event.Cancellable;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.ItemUtil;
import org.mineacademy.fo.MathUtil;
import org.mineacademy.fo.Messenger;
import org.mineacademy.fo.MinecraftVersion;
import org.mineacademy.fo.PlayerUtil;
import org.mineacademy.fo.RandomUtil;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.collection.StrictMap;
import org.mineacademy.fo.collection.StrictSet;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.model.ChunkedTask;
import org.mineacademy.fo.model.Countdown;
import org.mineacademy.fo.model.RandomNoRepeatPicker;
import org.mineacademy.fo.model.Replacer;
import org.mineacademy.fo.model.SimpleHologram;
import org.mineacademy.fo.region.Region;
import org.mineacademy.fo.remain.CompAttribute;
import org.mineacademy.fo.remain.CompMetadata;
import org.mineacademy.fo.remain.CompParticle;
import org.mineacademy.fo.remain.CompSound;
import org.mineacademy.fo.remain.Remain;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

public class Arena {

	private static final Compatibility COMP = SkyGiantsPlugin.getCompatibility();

	/**
	 * The display name of this arena
	 */
	@Getter
	private final String name;

	/**
	 * The arena group this arena belongs to
	 */
	@Getter
	@Setter
	private ArenaGroup group;

	/**
	 * A boolean indicating if this instance is being initialized
	 */
	@Getter
	private boolean resetting = false;

	/**
	 * The current state of this arena
	 */
	@Getter
	@Setter
	private ArenaState state;

	/**
	 * The player who is currently editing this arena, null when nobody is editing
	 */
	@Getter
	private ArenaPlayer editor;

	/**
	 * The permanent settings for this arena, including locations
	 */
	@Getter
	private final ArenaSettings settings;

	/**
	 * The broadcaster which is used to display game messages to players
	 */
	@Getter
	private final ArenaBroadcaster broadcaster;

	/**
	 * The scoreboard manager for this arena
	 */
	@Getter
	private final ArenaScoreboard scoreboard;

	/**
	 * The ore locations for the arena to fill with ores
	 */
	private final List<Location> oreLocations = new ArrayList<>();

	/**
	 * The playing and spectating players in this arena
	 */
	private final List<ArenaPlayer> players = new ArrayList<>();

	/**
	 * Editing tools
	 */
	private ArenaEditorMenu editorMenu;

	/**
	 * The countdown for starting the game
	 */
	@Getter
	private ArenaStartCountdown startCountdown;

	/**
	 * The countdown for the warmup until the fight begins
	 */
	@Getter
	private ArenaWarmupCountdown warmupCountdown;

	/**
	 * The main heartbeat of a game
	 */
	@Getter
	private ArenaHeartbeat heartbeat;

	/**
	 * The countdown for the next beast spawn
	 */
	@Getter
	private ArenaBeastCountdown beastCountdown;

	/**
	 * The temporary data for each team during a game
	 */
	private final StrictMap<String /* team name */, StrictMap<String, Object> /* tag key, value */> teamTags = new StrictMap<>();

	/**
	 * The beast in the center. It is null if it isn't spawned at the moment
	 */
	@Getter
	@Setter
	private Beast<?> beast = null;

	/**
	 * Blocks broken by players for validating block breaking
	 */
	@Getter
	private final Map<Location, BlockState> brokenBlocks = new HashMap<>();

	/**
	 * Blocks placed by players for validating block placing
	 */
	@Getter
	private final List<Location> placedBlocks = new ArrayList<>();

	/**
	 * Creates a new arena instance with the given name and world name.
	 *
	 * @param name the arena's name
	 */
	public Arena(final String name, final ArenaGroup group) {
		this.name = name;
		this.group = group;

		this.settings = new ArenaSettings(this);

		// Put after ArenaSettings because the teams are loaded in the settings
		for (final ArenaTeam team : settings.getTeams())
			teamTags.put(team.getName(), new StrictMap<>());

		this.broadcaster = new ArenaBroadcaster(this);
		this.scoreboard = new ArenaScoreboard(this);

		if (state != ArenaState.EDITING)
			scanAndFillOres(null);

		group.registerArena(this);
	}

	/**
	 * Checks if each of the settings for this arena is configured, including team settings
	 *
	 * @return
	 */
	public boolean isCompleted() {
		for (final ArenaLocationType type : ArenaLocationType.values())
			if (settings.getArenaLocation(type) == null)
				return false;

		for (final ArenaTeam team : settings.getTeams())
			if (!settings.isTeamCompleted(team))
				return false;

		return settings.isArenaRegionSet() && settings.isCenterRegionSet();
	}

	@Override
	public final boolean equals(final Object obj) {
		return this == obj || (obj instanceof Arena && ((Arena) obj).getName().equals(name));
	}

	// -----------------------------------------------------------------------------------
	// World
	// -----------------------------------------------------------------------------------

	/**
	 * Shortcut for {@code getSettings().getArenaRegion().getWorld()}
	 *
	 * @return
	 */
	public final World getWorld() {
		return settings.getArenaRegion().getWorld();
	}

	/*
	 * Scans the arena region for sponges and saves their location as an ore
	 */
	private void scanAndFillOres(final Runnable onComplete) {
		final Region region = settings.getArenaRegion();

		oreLocations.clear();

		new ChunkedTask(500_000) {
			final List<Block> blocks = region.getBlocks();

			{
				setWaitPeriodTicks(2);
			}

			@Override
			protected String getProcessMessage(final long initialTime, final int processed) {
				return null;
			}

			@Override
			protected void onProcess(final int index) {
				final Block block = blocks.get(index);

				if (block.getType() == Material.SPONGE)
					oreLocations.add(block.getLocation());
			}

			@Override
			protected boolean canContinue(final int index) {
				return index < blocks.size();
			}

			@Override
			protected void onFinish() {
				fillOres(onComplete);
			}

		}.startChain();
	}

	/**
	 * Fills the arena with the custom ores
	 */
	protected final void fillOres() {
		fillOres(null);
	}

	/**
	 * Fills the arena with the custom ores
	 *
	 * @param onComplete a runnable that runs after the ores have been filled
	 */
	protected final void fillOres(final Runnable onComplete) {
		// Already resetting the world
		if (resetting)
			return;

		resetting = true;

		new ChunkedTask(10_000) {
			final World world = getWorld();

			{
				setWaitPeriodTicks(2);
			}

			@Override
			protected String getProcessMessage(final long initialTime, final int processed) {
				return null;
			}

			@Override
			protected void onProcess(final int index) {
				final Location location = oreLocations.get(index);
				final Ore newOre = Ore.getRandomOre();

				if (!world.equals(location.getWorld()))
					location.setWorld(world);

				if (MinecraftVersion.atLeast(MinecraftVersion.V.v1_13))
					location.getBlock().setType(newOre.getInitialMaterial().getMaterial());
				else
					// Apply block data (for example colors) too
					Remain.setTypeAndData(location.getBlock(), newOre.getInitialMaterial(), newOre.getInitialMaterial().getData());
			}

			@Override
			protected boolean canContinue(final int index) {
				return index < oreLocations.size();
			}

			@Override
			protected void onFinish() {
				if (onComplete != null)
					onComplete.run();
			}
		}.startChain();

		resetting = false;
	}

	/**
	 * Resets the world of this arena into the default state
	 */
	public final void restoreWorld() {
		if (resetting)
			return;

		resetting = true;

		final Region region = settings.getArenaRegion();
		Valid.checkBoolean(region != null && region.isWhole(), "Attempt to restore unfinished arena " + name);

		// Teleport every player out of the arena
		for (final Player player : getWorld().getPlayers())
			player.teleport(Bukkit.getWorlds().get(0).getSpawnLocation());

		// Unload and load the world to restore it
		SkyGiantsPlugin.getWorldManager().restoreWorld(this);
		settings.reload();

		resetting = false;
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
		final ArenaPlayer cache = ArenaPlayer.getCache(player);

		if (!canJoin(player, mode))
			return;

		cache.setArena(name);
		cache.storeLastState(Constants.State.BEFORE_JOIN, new PlayerState(player));

		if (mode != ArenaJoinMode.EDITING)
			players.add(cache);

		if (mode == ArenaJoinMode.SPECTATING) {
			markAsSpectator(player);

		} else {
			PlayerUtil.normalize(player, true);
			player.setMaxHealth(20);
			player.setHealth(20);

			if (mode == ArenaJoinMode.PLAYING) {
				cache.setMode(mode);

				// Set up the player for lobby
				try {
					onLobbyJoin(player);

				} catch (final Throwable t) {
					Common.error(t, "Couldn't put player " + player.getName() + " into arena " + name);
					cache.setMode(null);

					return;
				}

				player.teleport(settings.getArenaLocation(ArenaLocationType.WAITING));

				if (isWaiting() && players.size() >= group.getMinPlayers())
					// If there are enough players, start the countdown
					launchStartCountdown();

				else if (isStarting() && players.size() >= group.getTeamSize() * 4 && startCountdown.getTimeLeft() > Settings.Lobby.FULL_LOBBY_COUNTDOWN) {
					// But if the lobby is full, start the countdown again with the full lobby countdown
					startCountdown.cancel();

					startCountdown = new ArenaStartCountdown(this, true);
					startCountdown.launch();

				} else
					scoreboard.updateScoreboards();

			} else {
				// Kick out waiting players from the lobby
				final List<Player> players = getAllPlayers();

				// Kick playing players from this arena
				if (players.size() > 0)
					for (final Player otherPlayer : players) {
						leavePlayer(otherPlayer);

						Messenger.error(otherPlayer, Replacer.replaceArray(Messages.Commands.Errors.KICKED_ARENA_MAINTENANCE,
								"arena", name));
					}

				// Enable modifying the world
				if (state != ArenaState.EDITING)
					restoreWorld();

				getWorld().setAutoSave(true);

				// Mark the arena as being edited
				editor = cache;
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
				cache.setMode(mode);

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
		final ArenaPlayer cache = ArenaPlayer.getCache(player);

		// Player wants join another arena, but they are already in one
		if (mode != ArenaJoinMode.SPECTATING && cache.getArena() != null) {
			Messenger.error(player, Replacer.replaceArray(cache.getMode() == ArenaJoinMode.EDITING ?
							Messages.Commands.Errors.ALREADY_EDITING :
							Messages.Commands.Errors.ALREADY_PLAYING,
					"arena", cache.getArena().name));

			return false;

		} else if (mode != ArenaJoinMode.EDITING && !settings.isSetup()) {
			Messenger.error(player, Messages.Commands.Errors.STATE_ERRORS.get(state));

			return false;

		} else if (mode == ArenaJoinMode.PLAYING && (hasStarted() || isEnding())) {
			Messenger.error(player, Messages.Commands.Errors.STATE_ERRORS.get(state));

			// Inform the player that they can spectate the arena instead
			if (hasStarted())
				broadcaster.tell(player, true, Replacer.replaceArray(Messages.Commands.CAN_SPECTATE_ARENA,
						"arena", name));

			return false;

		} else if (mode == ArenaJoinMode.PLAYING && players.size() >= group.getTeamSize() * 4) {
			Messenger.error(player, Messages.Commands.Errors.FULL_LOBBY);

			return false;

		} else if (mode == ArenaJoinMode.SPECTATING && !hasStarted()) {
			Messenger.error(player, Messages.Commands.Errors.STATE_ERRORS.get(state));

			return false;

		} else if (mode == ArenaJoinMode.EDITING && !isBeingEdited() && !isWaiting()) {
			Messenger.error(player, Messages.Commands.Errors.STATE_ERRORS.get(state));

			return false;

		} else if (mode == ArenaJoinMode.EDITING && editor != null && !cache.equals(editor)) {
			Messenger.error(player, Replacer.replaceArray(Messages.Commands.Errors.SOMEONE_ELSE_ALREADY_EDITING,
					"arena", name,
					"player", editor.getName()));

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
		Valid.checkBoolean(editor.getPlayer().getName().equals(player.getName()), "Player " + player.getName() + " is not editing arena " + name);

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
		final ArenaPlayer cache = ArenaPlayer.getCache(player);

		final ArenaJoinMode mode = cache.getMode();
		final ArenaTeam team = cache.getAssignedTeam();

		if (cache.getArena() == null) {
			Messenger.error(player, Messages.Commands.Errors.NOT_PLAYING);

			return;
		}

		Valid.checkBoolean(this.equals(cache.getArena()), "Player " + player.getName() + " is not in arena " + name + ", but should be");

		// Spectate the game if player has died
		if (canSpectate && hasStarted() && mode == ArenaJoinMode.PLAYING) {
			CompMetadata.removeTempMetadata(player, Constants.Metadata.ONE_ROUND_KILLS);
			CompMetadata.removeTempMetadata(player, Constants.Metadata.WANTED_HOLOGRAM);
			CompMetadata.removeTempMetadata(player, Constants.Metadata.LAST_ATTACKER_TAG);

			markAsSpectator(player);
			return;
		}

		if (mode != ArenaJoinMode.EDITING)
			players.remove(cache);

		scoreboard.hideScoreboard(player);

		// Reset player
		Remain.removeBar(player);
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
				if (getTeamPlayers(team).size() == 0)
					eliminateTeam(team);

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
		final ArenaPlayer cache = ArenaPlayer.getCache(player);

		cache.setMode(ArenaJoinMode.SPECTATING);

		PlayerUtil.normalize(player, true);
		Remain.removeBar(player);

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
		player.setFlying(true);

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
		setState(Arena.ArenaState.WAITING);

		settings.setSetup(true);
		settings.save();

		SkyGiantsPlugin.getWorldManager().backupWorld(this, getWorld());

		scanAndFillOres(() -> {
			CompSound.LEVEL_UP.play(editor, 1, 1);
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

		startCountdown = new ArenaStartCountdown(this, false);
		startCountdown.launch();
	}

	/**
	 * Stops the currently running countdown for the game start
	 */
	protected void stopStartCountdown() {
		Valid.checkBoolean(startCountdown.isRunning(), "No countdown task running for arena " + name);

		broadcaster.broadcast(Messages.Lobby.CANCEL_COUNTDOWN, null);
		COMP.playSound(getPlayingPlayers(), Sounds.LOBBY_CANCEL_COUNTDOWN);

		state = ArenaState.WAITING;

		scoreboard.updateRows(ArenaState.WAITING);
		scoreboard.updateScoreboards();

		if (startCountdown != null && startCountdown.isRunning())
			startCountdown.cancel();

		startCountdown = null;
	}

	/**
	 * Starts the game: prepares the players and the teams, starts the scoreboard and countdowns
	 */
	public final void startGame() {
		try {
			// Team assigning
			for (int i = 0; i < players.size() / 4 + 1; i++) {
				final RandomNoRepeatPicker<ArenaTeam> teamPicker = RandomNoRepeatPicker.newPicker(ArenaTeam.class);
				// We store it in a Set to make it even more random
				final Set<Player> playerChunk = new HashSet<>(getPlayingPlayers().subList(i * 4, Math.min(players.size(), (i + 1) * 4)));

				teamPicker.setItems(settings.getTeams());

				for (final Player player : playerChunk)
					teamPicker.pickRandom().assignTo(player);
			}

			for (final ArenaTeam team : settings.getTeams()) {
				final List<Player> teamPlayers = getTeamPlayers(team);

				setTeamTag(team, "Eliminated", false);

				// Eliminate the team if it's empty
				if (teamPlayers.size() == 0)
					eliminateTeam(team);

				// Spawn the entities for this team
				try {
					setupTeam(team);

				} catch (final Throwable t) {
					Common.error(t, "Error while preparing team " + team.getName() + " for arena " + name);

					eliminateTeam(team);
					continue;
				}

				// Prepare players
				if (isNotEliminated(team)) {
					final RandomNoRepeatPicker<Location> spawnPicker = RandomNoRepeatPicker.newPicker(Location.class);

					spawnPicker.setItems(settings.getTeamSpawns(team));

					for (final Player player : teamPlayers) {
						// Make sure everyone will teleport to a different spawn
						player.teleport(spawnPicker.pickRandom());
						player.setGameMode(GameMode.SURVIVAL);
						player.setRemoveWhenFarAway(false);

						CompAttribute.GENERIC_ATTACK_SPEED.set(player, 10);

						CompMetadata.setTempMetadata(player, Constants.Metadata.ONE_ROUND_KILLS, 0);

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

			// Start counting down to beast spawn
			beastCountdown = new ArenaBeastCountdown(this);

			// Start watching invisible players if enabled
			if (Settings.Ingame.Potions.HIDE_INVIS_PLAYER_ARMOR)
				new InvisiblePlayersWatcher().runTaskTimer(SkyGiantsPlugin.getInstance(), 0, 5);

			// Start warmup or the fight if the arena group disabled warmup
			if (group.isWarmupEnabled()) {
				state = ArenaState.WARMUP;

				if (group.addBordersOnWarmup())
					COMP.setupWorldBorders(this);

				warmupCountdown = new ArenaWarmupCountdown(this);
				warmupCountdown.launch();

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
	 * @param team
	 * @return
	 */
	protected void setupTeam(final ArenaTeam team) {
		// Don't spawn any entity if the team is eliminated
		if (Settings.Shop.REMOVE_SHOP_ON_ELIMINATE && !isNotEliminated(team))
			return;

		// Spawn the shop villager and its hologram and store them
		final Location shopLocation = settings.getTeamLocation(team, TeamLocationType.SHOP);
		final LivingEntity villager = COMP.spawnShopVillager(team, this);

		final Region shopRegion = new Region(shopLocation.clone().add(2, 2, 2), shopLocation.clone().subtract(2, 2, 2));

		// Disable collision
		if (MinecraftVersion.atLeast(MinecraftVersion.V.v1_9))
			villager.setCollidable(false);

		setTeamTag(team, "ShopVillager", villager);
		setTeamTag(team, "ShopRegion", shopRegion);

		final ShopHologram shopHologram = new ShopHologram(this, team);

		setTeamTag(team, "ShopHologram", shopHologram);

		// Spawn the giant if this team is not eliminated and store it
		if (isNotEliminated(team)) {
			final Location giantLocation = settings.getTeamLocation(team, TeamLocationType.GIANT);
			final Giant giant = COMP.spawnGiant(team, this);

			final Region giantRegion = new Region(giantLocation.clone().add(4, 20, 4), giantLocation.clone().subtract(4, 5, 4));

			// Disable collision
			if (MinecraftVersion.atLeast(MinecraftVersion.V.v1_9))
				giant.setCollidable(false);

			setTeamTag(team, "Giant", giant);
			setTeamTag(team, "GiantRegion", giantRegion);

			// Display the giant bossbar
			broadcaster.tellTeamGiantHealth(team, Messages.Ingame.Giant.GIANT_HEALTH_PROGRESS);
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
		new PlayersAroundGiantsWatcher().runTaskTimer(SkyGiantsPlugin.getInstance(), 0, 5 * 20);

		for (final Player player : getPlayingPlayers())
			new FightTitleAnimation(player).launch(false);

		// Start the main game heartbeat
		heartbeat = new ArenaHeartbeat(this);
		heartbeat.launch();

		if (beastCountdown != null)
			beastCountdown.launch();
	}

	/**
	 * Ticks the game: updates the players' displays and counts down the beast timer
	 */
	public final void tickArena() {
		// Display statistics for players
		for (final ArenaTeam team : getAliveTeams()) {
			broadcaster.tellTeamGiantHealth(team, Messages.Ingame.Giant.GIANT_HEALTH_PROGRESS);

			for (final Player player : getTeamPlayers(team)) {
				final ArenaPlayer cache = getCache(player);

				// Add gold to the players periodically
				cache.addGameGold(group.getGoldsPerSecond());

				final StringBuilder actionBar = new StringBuilder();

				// Build the actionbar from the elements
				for (final Iterator<ActionbarElement> iterator = Messages.Ingame.Players.PLAYER_BAR_ELEMENTS.iterator(); iterator.hasNext(); ) {
					final ActionbarElement element = iterator.next();

					actionBar.append(element.getForPlayer(player, this));

					if (iterator.hasNext())
						actionBar.append(Messages.Ingame.Players.PLAYER_BAR_SEPARATOR);
				}

				Remain.sendActionBar(player, actionBar.toString());
			}
		}

		if (state == ArenaState.INGAME)
			// If the beast died, start the beast countdown
			if (beast == null && beastCountdown == null) {
				beastCountdown = new ArenaBeastCountdown(this);
				beastCountdown.launch();
			}

		scoreboard.updateAllScoreboards();
	}

	/**
	 * Spawns a new beast for this game and announces it
	 */
	public final void spawnBeast() {
		final Beast<?> beast = Beast.getRandomBeast();

		// Remove potion reward from previous killer team
		for (final ArenaTeam team : settings.getTeams()) {
			final PotionEffect reward = team.getBeastReward(this);

			if (reward != null) {
				team.removeBeastReward(this);

				break;
			}
		}

		this.beast = beast;
		beastCountdown = null;

		try {
			// Spawn the beast and start watching players around it
			SkyGiantsPlugin.getCompatibility().spawnBeast(beast, this);

			// Let subclasses further handle beast spawning
			onBeastSpawn();

		} catch (final Throwable t) {
			Common.error(t, "Error while spawning beast " + beast.getName() + " for arena " + name);

			this.beast = null;
			beastCountdown = new ArenaBeastCountdown(this);
			beastCountdown.launch();

			return;
		}

		new PlayersAroundBeastWatcher().runTaskTimer(SkyGiantsPlugin.getInstance(), beast.getTimeBetweenAttacks(), beast.getTimeBetweenAttacks());
	}

	/**
	 * Called when a new beast spawns for this game
	 */
	protected void onBeastSpawn() {
		broadcaster.broadcast(Settings.PREFIX_GLOBAL_MESSAGES, Replacer.replaceArray(Messages.Ingame.Beast.BEAST_SPAWNED,
				"name", beast.getName()));
	}

	/**
	 * Eliminates a team from the game completely.
	 *
	 * @param team the team to eliminate
	 */
	public final void eliminateTeam(final ArenaTeam team) {
		setTeamTag(team, "Eliminated", true);

		cleanUpTeam(team, Settings.Shop.REMOVE_SHOP_ON_ELIMINATE);
	}

	/**
	 * Ends the game after waiting 5 seconds if not forcing and there are players left
	 *
	 * @param force if true, it will end the game instantly no matter how many players are playing
	 */
	public final void stopArena(final boolean force) {
		switch (state) {
			case WARMUP:
				if (group.isWarmupEnabled() && group.addBordersOnWarmup())
					COMP.resetWorldBorders(this);

				if (warmupCountdown != null && warmupCountdown.isRunning())
					warmupCountdown.cancel();

				warmupCountdown = null;
				break;

			case INGAME:
				if (heartbeat != null && heartbeat.isRunning())
					heartbeat.cancel();

				heartbeat = null;
				break;
		}

		for (final Player player : getPlayingPlayers()) {
			player.setHealth(Remain.getMaxHealth(player));

			for (final PotionEffect effect : player.getActivePotionEffects())
				player.removePotionEffect(effect.getType());

			// Remove wanted hologram
			if (CompMetadata.hasTempMetadata(player, Constants.Metadata.WANTED_HOLOGRAM)) {
				final WantedHologram wantedHolo = (WantedHologram) CompMetadata.getTempMetadata(player, Constants.Metadata.WANTED_HOLOGRAM).value();

				wantedHolo.remove();
				CompMetadata.removeTempMetadata(player, Constants.Metadata.WANTED_HOLOGRAM);
			}
		}

		scoreboard.updateAllScoreboards();
		state = ArenaState.ENDING;

		if (force || players.size() == 0)
			cleanUpArena(force);
		else
			Common.runLater(5 * 20, () -> cleanUpArena(false));
	}

	/*
	 * Removes the giants, shop villagers, restores waiting lobby, placed/broken blocks
	 * and unregisters the health objectives.
	 */
	private void cleanUpArena(final boolean force) {
		for (final ArenaTeam team : settings.getTeams()) {
			cleanUpTeam(team, true);

			removeTeamTag(team, "Eliminated");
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
		if (beast != null) {
			beast.remove(this, null);
			beast = null;
		}

		// Reset scoreboard
		if (scoreboard.getTabHealth() != null)
			scoreboard.getTabHealth().unregister();

		if (scoreboard.getBelowNameHealth() != null)
			scoreboard.getBelowNameHealth().unregister();

		scoreboard.updateRows(Arena.ArenaState.WAITING);
		scoreboard.updateScoreboards();

		try {
			onStop();

		} catch (final Throwable t) {
			Common.error(t, "Error while stopping arena " + name);
		}

		placedBlocks.clear();
		brokenBlocks.clear();

		resetWorld();

		state = ArenaState.WAITING;
	}

	/*
	 * Resets the arena world and fills the ores again
	 */
	private void resetWorld() {
		// Restore blocks
		restoreWorld();

		// Reset ores
		fillOres();
	}

	/*
	 * Cleans the team's giant and shop
	 */
	private void cleanUpTeam(final ArenaTeam team, final boolean removeShop) {
		if (hasTeamTag(team, "Giant")) {
			final Giant giant = getGiant(team);

			if (!giant.isDead())
				giant.remove();
		}

		final Villager villager = getTeamTag(team, "ShopVillager", Villager.class);
		final SimpleHologram hologram = getTeamTag(team, "ShopHologram", SimpleHologram.class);

		if (removeShop && villager != null)
			villager.remove();

		if (removeShop && hologram != null)
			hologram.remove();

		teamTags.override(team.getName(), new StrictMap<>());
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
		// Play a ding sound when the attacker shot the victim
		if (event.getDamager() instanceof Arrow)
			SkyGiantsPlugin.getCompatibility().playSound(attacker, "ENTITY_EXPERIENCE_ORB_PICKUP");

		storeAttacker(victim, attacker);

		// Remove invisibility from the victim
		if (Settings.Ingame.Potions.HIDE_INVIS_PLAYER_ARMOR && victim.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
			final ArenaTeam team = getCache(attacker).getAssignedTeam();
			final ArenaPlayer cache = getCache(victim);

			// Reveal the player only for the attacker's team
			if (Settings.Ingame.Potions.SHOW_HIT_INVIS_ONLY_TO_TEAM) {
				for (final Player teamPlayer : getTeamPlayers(team)) {
					final ArenaPlayer teamCache = getCache(teamPlayer);
					teamCache.showArmor(victim);
				}
			}
			// Reveal the player for everybody
			else
				for (final ArenaPlayer player : getPlayers(null))
					player.showArmor(victim);

			// Show the player to spectators in every case
			for (final ArenaPlayer spectator : getPlayers(ArenaJoinMode.SPECTATING))
				spectator.showArmor(victim);
		}
	}

	/**
	 * Called when a player attacks an unknown entity
	 *
	 * @param victim
	 * @param attacker
	 * @param event
	 */
	protected void onPlayerAttack(final Entity victim, final Player attacker, final EntityDamageByEntityEvent event) {
		// Cancel if player tried to attack the shop NPC
		if (CompMetadata.hasTempMetadata(victim, Constants.Metadata.ARENA_SHOP_TAG))
			event.setCancelled(true);
	}

	/**
	 * Called when a player gets damaged
	 *
	 * @param victim
	 * @param event
	 */
	protected void onPlayerDamage(final Player victim, final EntityDamageEvent event) {
		final ArenaPlayer cache = getCache(victim);

		if (cache.getMode() == ArenaJoinMode.SPECTATING) {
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
	}

	/**
	 * Called when a player dies but can respawn, killer may be null
	 *
	 * @param victim
	 * @param killer
	 * @param event
	 */
	protected void onPlayerDeath(final Player victim, final Entity killer, final EntityDamageEvent event) {
		final ArenaPlayer victimCache = ArenaPlayer.getCache(victim);

		final boolean canRespawn = canPlayerRespawn(victimCache);

		// Reset the victim's spectator
		for (final ArenaPlayer spectatorCache : getPlayers(ArenaJoinMode.SPECTATING)) {
			final Player spectator = spectatorCache.getPlayer();

			if (spectator.getSpectatorTarget() != null && spectator.getSpectatorTarget().getName().equals(victim.getName())) {
				spectatorCache.resetSpectating();
				spectator.teleport(settings.getArenaLocation(ArenaLocationType.SPECTATOR));
			}
		}

		// Give rewards to the killer if it was a player
		if (killer instanceof Player) {
			final Player playerKiller = (Player) killer;
			final ArenaPlayer killerCache = ArenaPlayer.getCache(playerKiller);

			final int kills = CompMetadata.getTempMetadata(playerKiller, Constants.Metadata.ONE_ROUND_KILLS).asInt() + 1;
			final boolean isWanted = Settings.Ingame.Rampage.ENABLED && kills == Settings.Ingame.Rampage.KILLS_TO_GET_WANTED;

			// Increase kills in the whole game and since last respawn
			killerCache.increaseKills(!canRespawn);
			CompMetadata.setTempMetadata(playerKiller, Constants.Metadata.ONE_ROUND_KILLS, kills);

			COMP.playSound(playerKiller, Sounds.INGAME_KILL);

			// Make killer wanted if they have reached the required kills
			if (isWanted) {
				final WantedHologram wantedHolo = new WantedHologram(playerKiller);

				// Add hologram above the killer and store it
				wantedHolo.spawn();
				wantedHolo.hideFrom(playerKiller);
				CompMetadata.setTempMetadata(playerKiller, Constants.Metadata.WANTED_HOLOGRAM, wantedHolo);

				// Fancy effects
				CompSound.ENDERDRAGON_GROWL.play(playerKiller, 1, 1);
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
			broadcaster.tell(playerKiller, true,
					broadcaster.replaceVariables(victim,
							Replacer.replaceArray(isWanted ? Messages.Ingame.Death.GOT_GOLD_AS_WANTED : Messages.Ingame.Death.GOT_GOLD,
									"victim", victim.getName(),
									"gold", removed)));
		}

		// Reset the kills the victim gained from their last respawn
		CompMetadata.setTempMetadata(victim, Constants.Metadata.ONE_ROUND_KILLS, 0);

		final MetadataValue hologramData = CompMetadata.getTempMetadata(victim, Constants.Metadata.WANTED_HOLOGRAM);

		// Remove wanted hologram from victim
		if (hologramData != null) {
			final WantedHologram wantedHolo = (WantedHologram) hologramData.value();

			wantedHolo.remove();
			CompMetadata.removeTempMetadata(victim, Constants.Metadata.WANTED_HOLOGRAM);
		}

		// Handle respawns and final deaths
		if (canRespawn)
			onPlayerDeathCanRespawn(victim, killer, event);
		else
			onPlayerFinalDeath(victim, killer, event);
	}

	/**
	 * Called when a player dies but can respawn, killer may be null
	 *
	 * @param victim
	 * @param killer
	 * @param event
	 */
	protected void onPlayerDeathCanRespawn(final Player victim, final Entity killer, final EntityDamageEvent event) {
		final ArenaPlayer victimCache = ArenaPlayer.getCache(victim);

		// Don't let victims carry items on their cursor when they die
		victim.getInventory().addItem(victim.getItemOnCursor());
		victim.setItemOnCursor(null);

		victim.teleport(settings.getArenaLocation(ArenaLocationType.SPECTATOR));

		victimCache.storeLastState(Constants.State.BEFORE_DEATH, new PlayerState(victim));
		victimCache.getIngameStats().setDead(true);

		broadcastDeathMessage(victim, killer, event.getCause(), false);

		for (final Player otherPlayer : getAllPlayers())
			otherPlayer.hidePlayer(victim);

		PlayerUtil.normalize(victim, true);
		victim.setGameMode(GameMode.ADVENTURE);
		victim.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 999999, 1, false, true));
		victim.setAllowFlight(true);
		victim.setVelocity(new Vector(0, 0, 0));
		victim.updateInventory();
		victim.closeInventory();

		ArenaUtil.addBlindnessEffect(victim);
		COMP.playSound(victim, Sounds.INGAME_DEATH);

		int respawnTime = Settings.Ingame.Death.DEFAULT_RESPAWN_TIME;

		// Increase respawn time
		if (Settings.Ingame.Death.INCREASE_RESPAWN_TIME_BY != -1) {
			final int bonus = victimCache.getIngameStats().getBonusRespawnTime();

			respawnTime += bonus;
			victimCache.increaseRespawnTime();
		}

		final int finalRespawnTime = respawnTime;

		Common.runLater(10, () -> new RespawnTimer(state == Arena.ArenaState.WARMUP ? 0 : finalRespawnTime, victim).launch());
	}

	/**
	 * Called when a player dies and will be eliminated, killer may be null
	 *
	 * @param victim
	 * @param killer
	 * @param event
	 */
	protected void onPlayerFinalDeath(final Player victim, final Entity killer, final EntityDamageEvent event) {
		final ArenaPlayer victimCache = ArenaPlayer.getCache(victim);
		final ArenaTeam team = victimCache.getAssignedTeam();

		broadcastDeathMessage(victim, killer, event.getCause(), true);

		victimCache.getIngameStats().setArenaTeam(null);
		leavePlayer(victim, true);

		if (getTeamPlayers(team).size() == 0)
			eliminateTeam(team);

		// End the game if there's only one team left alive
		final List<ArenaTeam> aliveTeams = getAliveTeams();

		if (aliveTeams.size() == 1) {
			final ArenaTeam winnerTeam = aliveTeams.iterator().next();

			// TODO game end
			for (final Player otherPlayer : getAllPlayers())
				if (winnerTeam.equals(ArenaPlayer.getAssignedTeam(otherPlayer)))
					broadcaster.tell(otherPlayer, true, "&f\n&aCongrats you won!\n&f");

				else
					broadcaster.tell(otherPlayer, true, "&f\n" + winnerTeam.getColoredName() + " Team &awon!\n&f");

			stopArena(false);
		}
	}

	/**
	 * Called when a player attacks a giant
	 *
	 * @param victim
	 * @param attacker
	 * @param event
	 */
	protected void onGiantDamage(final Giant victim, final Player attacker, final EntityDamageByEntityEvent event) {
		final ArenaTeam giantTeam = getGiantsTeam(victim);

		// Prevent players attacking their own giants
		if (giantTeam.equals(getCache(attacker).getAssignedTeam())) {
			event.setCancelled(true);

			returnHandled();
		}

		final int health = (int) (Remain.getHealth(victim) - event.getFinalDamage());
		final int maxHealth = CompAttribute.GENERIC_MAX_HEALTH.get(victim).intValue();

		// Display the giant's health to the attacker
		broadcaster.tellProgress(attacker, Messages.Ingame.Giant.GIANT_ATTACKING_PROGRESS, MathUtil.percent(health, maxHealth),
				message -> Replacer.replaceArray(message,
						"giantHealth", health,
						"maxGiantHealth", maxHealth));
		//Remain.sendTitle(attacker, 0, 40, 0, "ADDWDW", "aWDWAWDA");

		storeAttacker(victim, attacker);

		// Notify the giant's team about the attack
		if (!CompMetadata.hasTempMetadata(victim, Constants.Metadata.NOTIFY_COUNTDOWN_TAG)) {
			CompMetadata.setTempMetadata(victim, Constants.Metadata.NOTIFY_COUNTDOWN_TAG, true);

			Common.runLater(5 * 20, () -> CompMetadata.removeTempMetadata(victim, Constants.Metadata.NOTIFY_COUNTDOWN_TAG));

			for (final Player otherPlayer : getTeamPlayers(giantTeam)) {
				COMP.playSound(otherPlayer, Sounds.INGAME_GIANT_ATTACK_NOTIFY);
				ArenaUtil.addBlindnessEffect(otherPlayer);

				broadcaster.tell(otherPlayer, Messages.Ingame.Giant.GIANT_ATTACK_NOTIFY, null);
			}
		}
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
		final ArenaTeam giantTeam = getGiantsTeam(victim);
		final ArenaPlayer killerCache = ArenaPlayer.getCache(killer);

		killerCache.increaseGiantKills();

		// Eliminate the team instantly
		if (Settings.Ingame.ELIMINATE_TEAM_INSTANTLY) {
			for (final Player teamPlayer : getTeamPlayers(giantTeam)) {
				final ArenaPlayer cache = ArenaPlayer.getCache(teamPlayer);
				final Location location = teamPlayer.getLocation();

				for (int i = 0; i < 15; i++)
					CompParticle.CLOUD.spawn(location.clone().add(RandomUtil.nextBetweenDouble(-0.5, 0.5), RandomUtil.nextBetweenDouble(-0.5, 0.5), RandomUtil.nextBetweenDouble(-0.5, 0.5)),
							0, 0.5, 0, 1, 0, 1, null);

				cache.getIngameStats().setArenaTeam(null);
				leavePlayer(teamPlayer, true);
			}

			eliminateTeam(giantTeam);
		}

		// Mark the team as eliminated
		else {
			broadcaster.tellTeamGiantHealth(giantTeam, Messages.Ingame.Giant.GIANT_HEALTH_PROGRESS);

			setTeamTag(giantTeam, "Eliminated", true);
			removeTeamTag(giantTeam, "Giant");
		}

		broadcaster.tellTeam(giantTeam, Messages.Ingame.Giant.GIANT_KILLED_FOR_TEAM, null);

		// Notify other players in the arena
		COMP.playSound(getAllPlayers(), Sounds.INGAME_TEAM_ELIMINATE);

		broadcaster.broadcast(Messages.Ingame.Giant.GIANT_KILLED,
				message -> Replacer.replaceArray(message,
						"killedTeam", giantTeam.getColoredName(),
						"killerTeam", killerTeam.getColoredName(),
						"killerPlayer", killerTeam.getColor().getChatColor() + killer.getName()));
	}

	/**
	 * Called when a player attacks a beast
	 *
	 * @param victim
	 * @param attacker
	 * @param event
	 */
	protected void onBeastDamage(final Creature victim, final Player attacker, final EntityDamageByEntityEvent event) {
		// Notify the attacker about the beast's health
		final int health = (int) (Remain.getHealth(victim) - event.getFinalDamage());
		final double maxHealth = CompAttribute.GENERIC_MAX_HEALTH.get(victim);

		broadcaster.tellProgress(attacker, Messages.Ingame.Beast.BEAST_ATTACKING_PROGRESS, MathUtil.percent(health, maxHealth),
				message -> Replacer.replaceArray(message,
						"beastHealth", health,
						"maxBeastHealth", maxHealth));

		storeAttacker(victim, attacker);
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
		final PotionEffect potionReward = beast.getPotionReward();

		// Give rewards
		killerTeam.addBeastReward(this);

		// Remove the beast
		beast.remove(this, killerTeam);

		// Broadcast the kill message
		final String replaced = Replacer.replaceArray(Messages.Ingame.Beast.BEAST_KILLED,
				"potionEffect", ItemUtil.bountifyCapitalized(potionReward.getType().getName()),
				"amplifier", potionReward.getAmplifier() + 1,
				"romanAmplifier", MathUtil.toRoman(potionReward.getAmplifier() + 1));

		if ("team".equals(Messages.Ingame.Beast.BEAST_KILL_MESSAGE_TARGET))
			broadcaster.tellTeam(killerTeam, Settings.PREFIX_GLOBAL_MESSAGES, replaced);

		else if ("all".equals(Messages.Ingame.Beast.BEAST_KILL_MESSAGE_TARGET))
			broadcaster.broadcast(killer, Settings.PREFIX_GLOBAL_MESSAGES, replaced);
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
		final ArenaPlayer cache = getCache(player);

		if (CompMetadata.hasTempMetadata(clicked, Constants.Metadata.ARENA_SHOP_TAG)) {
			event.setCancelled(true);

			if (cache.getMode() == ArenaJoinMode.PLAYING)
				cache.openShop();

		} else if (clicked instanceof Player) {
			final Player clickedPlayer = (Player) clicked;
			final ArenaPlayer clickedCache = getCache(clickedPlayer);

			// Spectate clicked player
			if (Settings.Spectator.SPECTATOR_MODE_ENABLED && cache.getMode() == ArenaJoinMode.SPECTATING && clickedCache != null && clickedCache.getMode() != ArenaJoinMode.SPECTATING)
				cache.spectatePlayer(clickedPlayer);
		}
	}

	/**
	 * Called when a player places a block
	 *
	 * @param player
	 * @param block
	 * @param event
	 */
	protected void onBlockPlace(final Player player, final Block block, final BlockPlaceEvent event) {
		final Location location = block.getLocation();
		final ArenaTeam team = getCache(player).getAssignedTeam();

		// Cancel if player tries to place blocks around the giant or the shop
		if (getGiantRegion(team).isWithin(location) || getShopRegion(team).isWithin(location)) {
			Common.tellTimed(1, player, Messages.Ingame.Players.PLACE_PROTECTED_AREA);

			event.setCancelled(true);
			returnHandled();
		}

		// Auto-ignite TNTs
		if (Settings.Ingame.AUTO_INGITE_TNT && block.getType() == Material.TNT) {
			event.getBlockPlaced().setType(Material.AIR);

			final TNTPrimed tnt = location.getWorld().spawn(location.add(0.5, 0, 0.5), TNTPrimed.class);

			CompMetadata.setTempMetadata(tnt, Constants.Metadata.EXPLOSIVE_TAG, name);
		}
	}

	/**
	 * Called when a player breaks a block
	 *
	 * @param player
	 * @param block
	 * @param event
	 */
	protected void onBlockBreak(final Player player, final Block block, final BlockBreakEvent event) {
		final Location location = block.getLocation();

		// First check if the block is an ore
		final Ore ore = Ore.findOre(block);

		if (ore != null) {
			// Cancel if players can't break ores in the center
			if (!Settings.Ingame.CAN_DESTROY_ORES_IN_CENTER && settings.getCenterRegion().isWithin(location)) {
				event.setCancelled(true);

				returnHandled();
			}

			try {
				ore.onBreak(player, block.getLocation().clone().add(0.5, 0.5, 0.5));

				block.setType(Material.AIR);

			} catch (final Throwable t) {
				// Prevent the block break if an error occured
				Common.error(t, "Error while trying to break " + ore.getName());
			}

			event.setCancelled(true);
			returnHandled();
		}

		// Then check if broken block is in protected area
		boolean isProtected = false;
		String protectedMessage = "";

		protectedCheck:
		{
			for (final ArenaTeam team : getAliveTeams())
				// Cancel if the block is around the giant
				if (getGiantRegion(team).isWithin(location) || getShopRegion(team).isWithin(location)) {
					isProtected = true;
					protectedMessage = Messages.Ingame.Players.BREAK_PROTECTED_AREA;

					break protectedCheck;
				}

			// Cancel if it's a default block and it's in the center or players can't break default blocks
			if (!placedBlocks.contains(location)) {
				if (settings.getCenterRegion().isWithin(location)) {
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
			returnHandled();
		}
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
		final ArenaPlayer cache = getCache(player);

		if (isWaiting() || isStarting())
			broadcaster.broadcast(player, false, Replacer.replaceArray(Messages.Lobby.MESSAGE_FORMAT,
					"message", message));

		else if (hasStarted() || isEnding()) {
			if (cache.getMode() == ArenaJoinMode.PLAYING) {
				final ArenaTeam team = cache.getAssignedTeam();

				// Broadcast the message if it starts with '!'
				if (message.startsWith("!"))
					broadcaster.broadcast(player, false, Replacer.replaceArray(Messages.Ingame.Players.SHOUT_MESSAGE_FORMAT,
							"message", message.substring(1)));

				else
					broadcaster.tellTeam(team, false, broadcaster.replaceVariables(player,
							Replacer.replaceArray(Messages.Ingame.Players.TEAM_MESSAGE_FORMAT,
									"message", message)));

			} else
				// Spectarors can only chat with each other
				for (final Player spectator : getSpectators())
					broadcaster.tell(spectator.getPlayer(), false, Replacer.replaceArray(Messages.Ingame.Players.SPECTATOR_MESSAGE_FORMAT,
							"message", message));
		}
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
		final ArenaPlayer cache = getCache(player);

		if (!Settings.Spectator.SPECTATOR_MODE_ENABLED || (event.getCause() != PlayerTeleportEvent.TeleportCause.SPECTATE && event.getCause() != PlayerTeleportEvent.TeleportCause.UNKNOWN))
			returnHandled();

		// Handle leaving from spectating a player
		if (player.getGameMode() == GameMode.SPECTATOR && cache.getIngameStats().getSpectatorTarget() != null)
			cache.resetSpectating();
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
		final ArenaPlayer cache = getCache(player);
		final boolean hasInvisibility = player.hasPotionEffect(PotionEffectType.INVISIBILITY);

		if (!from.getChunk().equals(to.getChunk())) {
			if (Settings.Ingame.Potions.HIDE_INVIS_PLAYER_ARMOR)
				for (final Player otherPlayer : getAllPlayers()) {
					final ArenaPlayer otherCache = getCache(otherPlayer);

					if (hasInvisibility && !otherCache.canSeeArmor(cache))
						COMP.updateInvisibility(otherPlayer, player, false);

					if (otherPlayer.hasPotionEffect(PotionEffectType.INVISIBILITY) && !cache.canSeeArmor(otherCache))
						COMP.updateInvisibility(player, otherPlayer, false);
				}

			// Other refresh stuff?
		}

		// Make the wanted hologram follow the player
		final MetadataValue hologram = CompMetadata.getTempMetadata(player, Constants.Metadata.WANTED_HOLOGRAM);

		if (hologram != null)
			((WantedHologram) hologram.value()).teleport(to.clone().add(0, 0.4, 0));
	}

	/**
	 * Called when a block or entity explodes in the arena
	 *
	 * @param centerLocation
	 * @param blocks
	 * @param event
	 */
	protected void onExplosion(final Location centerLocation, final List<Block> blocks, final Cancellable event) {
		if (event instanceof EntityExplodeEvent) {
			final EntityExplodeEvent explodeEvent = (EntityExplodeEvent) event;
			final Entity entity = explodeEvent.getEntity();

			if (CompMetadata.hasTempMetadata(entity, Constants.Metadata.BEAST_EXPLOSIVE_TAG))
				blocks.clear();

			else if (CompMetadata.hasTempMetadata(entity, Constants.Metadata.EXPLOSIVE_TAG)) {
				for (final ArenaTeam team : settings.getTeams()) {
					// Ignore blocks around giant and shop
					final Region giantRegion = getGiantRegion(team);
					final Region shopRegion = getShopRegion(team);

					blocks.removeIf(block -> isNotEliminated(team) && (giantRegion.isWithin(block.getLocation()) || shopRegion.isWithin(block.getLocation())));
				}

				// Ignore default blocks if explosions can't destroy the map
				if (!Settings.Ingame.CAN_DESTROY_MAP)
					blocks.removeIf(block -> !placedBlocks.contains(block.getLocation()));
			}
		}
	}

	/**
	 * Returns true if the player can respawn when they're killed again, or false
	 * if they will be eliminated
	 *
	 * @param player
	 * @return
	 */
	protected boolean canPlayerRespawn(final ArenaPlayer player) {
		return isNotEliminated(player.getAssignedTeam());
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
	public final ArenaPlayer getCache(final Player player) {
		for (final ArenaPlayer cache : players)
			if (player.getUniqueId().equals(cache.getUuid()))
				return cache;

		return editor != null && player.getUniqueId().equals(editor.getUuid()) ? editor : null;
	}

	/**
	 * Returns a list of the players who are in the given team
	 *
	 * @param team
	 * @return
	 */
	public final List<Player> getTeamPlayers(final ArenaTeam team) {
		final List<Player> teamPlayers = new ArrayList<>();

		for (final ArenaPlayer player : this.players)
			if (team.equals(player.getAssignedTeam()))
				teamPlayers.add(player.getPlayer());

		return teamPlayers;
	}

	/**
	 * Returns a list of the players who have joined in the given mode.
	 * If the mode is null, all the arena's players will be returned
	 *
	 * @param mode
	 * @return A new list containing the players
	 */
	public final List<ArenaPlayer> getPlayers(final ArenaJoinMode mode) {
		final List<ArenaPlayer> list = new ArrayList<>(players);

		list.removeIf(player -> mode != null && player.getMode() != mode);

		return list;
	}

	/**
	 * Returns a list of the playing players
	 *
	 * @return
	 */
	public List<Player> getPlayingPlayers() {
		return Common.convert(getPlayers(ArenaJoinMode.PLAYING), ArenaPlayer::getPlayer);
	}

	/**
	 * Returns a list of only the alive players (not dead nor spectating)
	 *
	 * @return
	 */
	public List<Player> getAlivePlayers() {
		final List<ArenaPlayer> list = Common.toList(players);

		list.removeIf(data -> data.getMode() == ArenaJoinMode.SPECTATING || data.getIngameStats().isDead());

		return Common.convert(list, ArenaPlayer::getPlayer);
	}

	/**
	 * Returns a list containing the playing and spectating players
	 *
	 * @return
	 */
	public List<Player> getAllPlayers() {
		return Common.convert(players, ArenaPlayer::getPlayer);
	}

	/**
	 * Returns a list of the spectating players
	 *
	 * @return
	 */
	public List<Player> getSpectators() {
		return Common.convert(getPlayers(ArenaJoinMode.SPECTATING), ArenaPlayer::getPlayer);
	}

	/**
	 * Tries to find the team the giant is in, returns null if it doesn't belong
	 * to any of the teams
	 *
	 * @param giant
	 * @return
	 */
	public ArenaTeam getGiantsTeam(@NonNull final Giant giant) {
		for (final ArenaTeam team : settings.getTeams()) {
			final Giant teamGiant = getGiant(team);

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

		for (final ArenaTeam team : settings.getTeams())
			if (isNotEliminated(team))
				list.add(team);

		return list;
	}

	// --------------------------------------------------------------------------------
	// Team tags
	// --------------------------------------------------------------------------------

	/**
	 * Gets the giant for the given team, returns null if the team has no giant
	 *
	 * @param team
	 * @return
	 */
	public Giant getGiant(final ArenaTeam team) {
		return getTeamTag(team, "Giant", Giant.class);
	}

	/**
	 * Gets the giant for the given team, null or not
	 *
	 * @param team
	 * @return
	 */
	public boolean isNotEliminated(final ArenaTeam team) {
		return hasTeamTag(team, "Eliminated") && !getTeamTag(team, "Eliminated", Boolean.class);
	}

	/**
	 * Updates the team's tag of the given key to the new value
	 *
	 * @param team
	 * @param key
	 * @param value
	 */
	public void setTeamTag(final ArenaTeam team, final String key, final Object value) {
		teamTags.get(team.getName()).override(key, value);
	}

	/**
	 * Does this team have the given tag?
	 *
	 * @param team
	 * @param key
	 * @return
	 */
	public boolean hasTeamTag(final ArenaTeam team, final String key) {
		return getTeamTag(team, key, Object.class) != null;
	}

	/**
	 * Gets a team tag from the given key, casting it to the given type
	 *
	 * @param team
	 * @param key
	 * @param <T>  the type of the tag value
	 * @return
	 */
	public <T> T getTeamTag(final ArenaTeam team, final String key, final Class<T> type) {
		return type.cast(teamTags.get(team.getName()).get(key));
	}

	/**
	 * Returns the region around the given team's giant
	 *
	 * @param team
	 * @return
	 */
	public Region getGiantRegion(final ArenaTeam team) {
		return getTeamTag(team, "GiantRegion", Region.class);
	}

	/**
	 * Returns the region around the given team's shop entity
	 *
	 * @param team
	 * @return
	 */
	public Region getShopRegion(final ArenaTeam team) {
		return getTeamTag(team, "ShopRegion", Region.class);
	}

	/**
	 * Removes the given tag from the team
	 *
	 * @param team
	 * @param key
	 */
	public void removeTeamTag(final ArenaTeam team, final String key) {
		teamTags.get(team.getName()).removeWeak(key);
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

		// Set death cause to beast if killer is a beast
		if (killer != null && CompMetadata.hasTempMetadata(killer, Constants.Metadata.ARENA_BEAST_TAG))
			deathCause = ArenaDeathCause.BEAST;

		final ArenaTeam team = killer instanceof Player ? getCache((Player) killer).getAssignedTeam() : null;

		broadcaster.broadcast(victim, Settings.PREFIX_GLOBAL_MESSAGES,
				Replacer.replaceArray(Messages.Ingame.Death.DEATH_TYPES.get(deathCause),
						"attacker", killer != null ? killer instanceof Player ? killer.getName() : killer.getCustomName() : "",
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

		Common.runLater(Settings.Ingame.STORE_ATTACKER_TIME.getTimeTicks(), () -> CompMetadata.removeTempMetadata(entity, Constants.Metadata.LAST_ATTACKER_TAG));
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

	/**
	 * A repeating task that watches players around the beast
	 */
	private final class PlayersAroundBeastWatcher extends BukkitRunnable {

		private final Creature beastEntity = beast.getEntityFor(Arena.this);
		private final Location location = beastEntity.getLocation();
		private int attacked = 0;

		@Override
		public void run() {
			if (beast == null || beastEntity == null || !hasStarted()) {
				cancel();

				return;
			}

			final SortedSet<Player> sorted = new TreeSet<>((first, second) -> {
				final Double firstDistance = first.getLocation().distanceSquared(location);
				final Double secondDistance = second.getLocation().distanceSquared(location);

				return firstDistance.compareTo(secondDistance);
			});

			// Select alive players out of nearby entities
			for (final Player player : getAlivePlayers())
				if (player.getLocation().distanceSquared(location) <= beast.getAttackDistance() * beast.getAttackDistance())
					sorted.add(player);

			if (!sorted.isEmpty() && beast != null) {
				// The TreeSet automatically sorts the players by their distance to the beast
				final Player nearest = sorted.first();

				storeAttacker(nearest, beastEntity);
				COMP.turnTowards(beastEntity, nearest);

				if (attacked++ == beast.getAttacksBeforeSuper()) {
					beast.superAttack(beastEntity, nearest);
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
			if (!hasStarted()) {
				cancel();

				return;
			}

			teamLoop:
			for (final ArenaTeam team : settings.getTeams()) {
				final Giant giant = getGiant(team);

				if (isNotEliminated(team) && giant != null) {
					final List<Entity> nearbyEntities = getGiantRegion(team).getEntities();
					final List<Player> teamPlayers = getTeamPlayers(team);

					for (final Player player : getAlivePlayers()) {
						if (nearbyEntities.contains(player) && !teamPlayers.contains(player)) {

							// Make the giant jump
							giant.setVelocity(new Vector(0, 1.3, 0));
							COMP.playSound(null, giant.getLocation(), Sounds.INGAME_GIANT_JUMP);

							for (int i = 0; i < 40; i++) {
								final Location location = settings.getTeamLocation(team, TeamLocationType.GIANT).clone()
										.add(RandomUtil.nextBetweenDouble(-5, 5), 0, RandomUtil.nextBetweenDouble(-5, 5));

								CompParticle.CLOUD.spawn(location, 0, 0, 0, 0D, 0, 0, null);
							}

							// Damage nearby players after a little delay
							Common.runLater(30, () -> damageNearbyPlayers(team, giant));

							continue teamLoop;
						}
					}
				}
			}
		}

		private void damageNearbyPlayers(final ArenaTeam team, final Giant giant) {
			if (!isEnding()) {
				final List<Player> teamPlayers = getTeamPlayers(team);
				final List<Entity> nearbyEntities = getGiantRegion(team).getEntities();

				for (final Player otherPlayer : getAlivePlayers())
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
			if (!hasStarted()) {
				cancel();

				return;
			}

			for (final Player player : getAlivePlayers()) {
				final ArenaPlayer cache = getCache(player);

				if (player.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
					if (!invisiblePlayers.contains(player.getUniqueId())) {
						invisiblePlayers.add(player.getUniqueId());

						// Hide player's armor from others
						final List<ArenaTeam> teams = settings.getTeams();

						teams.remove(cache.getAssignedTeam());

						for (final ArenaTeam team : teams)
							for (final Player teamPlayer : getTeamPlayers(team))
								getCache(teamPlayer).hideArmor(player);
					}

					// Spawn footsteps to indicate where they are
					if (player.isOnGround())
						CompParticle.FOOTSTEP.spawn(player.getLocation(), 0.1, 0, 0.1, 1, 1, 0, null);

				} else if (invisiblePlayers.contains(player.getUniqueId())) {
					// Show the player's armor again
					for (final Player otherPlayer : getAllPlayers())
						getCache(otherPlayer).showArmor(player);

					invisiblePlayers.remove(player.getUniqueId());
				}
			}
		}
	}

	/**
	 * A respawn timer countdown for dead players
	 */
	private final class RespawnTimer extends Countdown {

		private final Player player;

		/**
		 * Create a new respawn timer for a player with the given countdown seconds
		 *
		 * @param countdownSeconds
		 * @param player
		 */
		private RespawnTimer(final int countdownSeconds, final Player player) {
			super(countdownSeconds);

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
				player.setFlying(true);

				onTick();
			}
		}

		/**
		 * @see org.mineacademy.fo.model.Countdown#onTick()
		 */
		@Override
		protected void onTick() {
			if (getPlayingPlayers().contains(player))
				broadcaster.tell(player, Messages.Ingame.Death.DEATH_COUNTER, message -> Replacer.replaceArray(message,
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
			final PotionEffect reward = cache.getAssignedTeam().getBeastReward(Arena.this);
			player.setFlying(false);
			player.setAllowFlight(false);

			player.teleport(RandomUtil.nextItem(settings.getTeamSpawns(cache.getAssignedTeam())));
			player.setFallDistance(0);

			if (reward != null)
				reward.apply(player);

			ArenaUtil.addBlindnessEffect(player);
			new RespawnTitleAnimation(player).launch(false);

			cache.getIngameStats().setDead(false);

			for (final Player otherPlayer : getAllPlayers())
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
			player.setHealth(CompAttribute.GENERIC_MAX_HEALTH.get(player));
		}
	}
}
