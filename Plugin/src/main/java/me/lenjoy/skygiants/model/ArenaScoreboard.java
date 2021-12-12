package me.lenjoy.skygiants.model;

import java.lang.ref.Reference;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.animation.ScoreboardTitleAnimation;
import me.lenjoy.skygiants.settings.Messages;
import me.lenjoy.skygiants.settings.Settings;
import me.lenjoy.skygiants.util.Constants;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.RenderType;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.mineacademy.fo.MinecraftVersion;
import org.mineacademy.fo.ReflectionUtil;
import org.mineacademy.fo.model.PacketScoreboard;
import org.mineacademy.fo.remain.CompMetadata;
import org.mineacademy.fo.remain.Remain;

import lombok.Getter;

/**
 * A scoreboard that displays information about the game for the players in an arena
 */
public class ArenaScoreboard extends PacketScoreboard {

	private static final Class<? extends Enum> RENDER_TYPE_ENUM;
	private static final Object RENDER_TYPE_INTEGER;

	static {
		RENDER_TYPE_ENUM = ReflectionUtil.getNMSClass("IScoreboardCriteria$EnumScoreboardHealthDisplay",
				"net.minecraft.world.scores.criteria.IScoreboardCriteria$EnumScoreboardHealthDisplay").asSubclass(Enum.class);
		RENDER_TYPE_INTEGER = ReflectionUtil.lookupEnumSilent(RENDER_TYPE_ENUM, "INTEGER");
	}

	private final Reference<Arena> arena;

	/**
	 * The scoreboard for spectators
	 */
	private final SpectatorScoreboard spectatorScoreboard;

	/**
	 * The primary scoreboard for registering the teams and objectives
	 */
	private final Scoreboard scoreboard;

	/**
	 * The main team that prevents collisions
	 */
	@Getter
	private final Team mainTeam;

	/**
	 * The arena teams' teams to display the team prefix
	 */
	private final Map<ArenaTeam, Team> teams = new HashMap<>();

	/**
	 * The objective to display a player's health in the tablist
	 */
	@Getter
	private Objective tabHealth;

	/**
	 * The objective to display a player's health below their name
	 */
	@Getter
	private Objective belowNameHealth;

	public ArenaScoreboard(final Arena arena) {
		super(true);

		setTitle(Messages.Scoreboard.TITLE);
		addRows(Messages.Scoreboard.SCOREBOARD_LINES.get(Arena.ArenaState.WAITING));

		this.arena = new WeakReference<>(arena);
		this.spectatorScoreboard = new SpectatorScoreboard();
		this.scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();

		mainTeam = scoreboard.registerNewTeam(Constants.Scoreboard.COLLISION_TEAM_NAME);
		mainTeam.setCanSeeFriendlyInvisibles(true);

		try {
			mainTeam.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
		} catch (final NoClassDefFoundError ignored) {
		}

		for (final ArenaTeam team : arena.getSettings().getTeams()) {
			final Team bukkitTeam = scoreboard.registerNewTeam("SG" + team.getName() + "Team");
			final String prefix = Messages.Ingame.Players.NAME_PREFIX_SUFFIX[0];

			try {
				bukkitTeam.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
			} catch (final NoClassDefFoundError ignored) {
			}

			bukkitTeam.setPrefix(arena.getBroadcaster().replaceVariables(team, null, prefix));

			if (Messages.Ingame.Players.NAME_PREFIX_SUFFIX.length > 1)
				bukkitTeam.setSuffix(arena.getBroadcaster().replaceVariables(team, null, Messages.Ingame.Players.NAME_PREFIX_SUFFIX[1]));

			teams.put(team, bukkitTeam);
		}
	}

	// -------------------------------------------------------------------
	// Line management
	// -------------------------------------------------------------------

	/**
	 * @see org.mineacademy.fo.model.PacketScoreboard#replaceVariables(String, org.bukkit.entity.Player)
	 */
	@Override
	protected List<String> replaceVariables(final String line, final Player player) {
		final Arena arena = this.arena.get();
		final List<String> lines = new ArrayList<>();

		switch (arena.getState()) {
			case WAITING:
			case STARTING:
				lines.add(arena.getBroadcaster().replaceVariables(player, line));
				break;

			case WARMUP:
			case INGAME:
				if (line.equals("{teams}"))
					for (final ArenaTeam team : arena.getSettings().getTeams()) {
						final String teamLine = createTeamLine(team).replace("{you}", arena.getTeamPlayers(team).contains(player) ? Messages.Scoreboard.YOU_MARKER : "");

						lines.add(teamLine);
					}

				else if (line.contains("{nextBeast}")) {
					final String nextBeastText = arena.getBeast() != null && arena.getBeastCountdown() == null ?
							Messages.Scoreboard.BEAST_SPAWNED :
							Messages.Scoreboard.BEAST_TIME_LEFT.replace("{timeLeft}",
									Messages.Scoreboard.BEAST_TIME_FORMAT.format(arena.getBeastCountdown().getTimeLeft() * 1000));

					lines.add(arena.getBroadcaster().replaceVariables(player, line.replace("{nextBeast}", nextBeastText)));

				} else
					lines.add(arena.getBroadcaster().replaceVariables(player, line));
		}

		return lines;
	}

	/**
	 * Returns a new scoreboard line with the replaced team variables
	 */
	protected String createTeamLine(final ArenaTeam team) {
		final Arena arena = this.arena.get();
		String message = Messages.Scoreboard.TEAMS_TEMPLATE;

		if (!arena.isNotEliminated(team))
			if (arena.getTeamPlayers(team).size() > 0)
				message = message.replace("{giantHealth}", Messages.Scoreboard.PLAYERS_LEFT);
			else
				message = message.replace("{giantHealth}", Messages.Scoreboard.ELIMINATED_GIANT_HEALTH);

		else
			message = message.replace("{giantHealth}", Messages.Scoreboard.ALIVE_GIANT_HEALTH);

		return arena.getBroadcaster().replaceVariables(team, null, message);
	}

	/**
	 * Updates this scoreboard and the spectator scoreboard
	 */
	public final void updateAllScoreboards() {
		updateScoreboards();

		spectatorScoreboard.updateScoreboards();
	}

	/**
	 * Updates this scoreboard's rows based on the given state
	 */
	public final void updateRows(final Arena.ArenaState state) {
		clearRows();
		addRows(Messages.Scoreboard.SCOREBOARD_LINES.get(state));
	}

	// -------------------------------------------------------------------
	// Display
	// -------------------------------------------------------------------

	/**
	 * Setups this scoreboard for the player
	 *
	 * @param player
	 */
	public final void setupScoreboard(final Player player, final ArenaJoinMode mode) {
		PacketScoreboard board = this;

		// If the player is spectating, show them the spectator scoreboard
		if (mode == ArenaJoinMode.SPECTATING)
			board = spectatorScoreboard;

		player.setScoreboard(scoreboard);
		board.show(player);

		if (Settings.Ingame.ANIMATE_TITLE_INGAME || !arena.get().hasStarted())
			CompMetadata.setTempMetadata(player, Constants.Metadata.SCOREBOARD_TITLE_ANIMATION_TAG, new ScoreboardTitleAnimation(board, player).launch(true));

		// Display names
		mainTeam.addEntry(player.getName());

		if (arena.get().hasStarted())
			SkyGiantsPlugin.getCompatibility().updateHealthDisplay(player, arena.get());
	}

	/**
	 * Hides this scoreboard if the player was playing, or the spectator scoreboard
	 * if the player was spectating
	 *
	 * @param player
	 */
	public final void hideScoreboard(final Player player) {
		if (isViewing(player))
			hide(player);

		else if (spectatorScoreboard.isViewing(player))
			spectatorScoreboard.hide(player);
	}

	/**
	 * Setups the scoreboard for the start of a game
	 */
	public void onArenaStart() {
		final Arena arena = this.arena.get();

		tabHealth = scoreboard.registerNewObjective(Constants.Scoreboard.TAB_HEALTH_OBJECTIVE, "health");
		tabHealth.setDisplaySlot(DisplaySlot.PLAYER_LIST);

		if (MinecraftVersion.atLeast(MinecraftVersion.V.v1_13))
			tabHealth.setRenderType(RenderType.INTEGER);

		belowNameHealth = scoreboard.registerNewObjective(Constants.Scoreboard.BELOW_NAME_HEALTH_OBJECTIVE, "health");
		belowNameHealth.setDisplayName(Messages.Ingame.Players.HEALTH_SUFFIX);
		belowNameHealth.setDisplaySlot(DisplaySlot.BELOW_NAME);

		for (final ArenaTeam team : arena.getSettings().getTeams())
			for (final Player player : arena.getTeamPlayers(team)) {

				// Update health display
				if (MinecraftVersion.olderThan(MinecraftVersion.V.v1_13))
					SkyGiantsPlugin.getCompatibility().updateHealthDisplay(player, arena);

				// Team prefix
				teams.get(team).addEntry(player.getName());

				// Tablist name
				String tabName = Messages.Ingame.Players.TABLIST_FORMAT[0] + player.getName();

				if (Messages.Ingame.Players.TABLIST_FORMAT.length > 1)
					tabName += Messages.Ingame.Players.TABLIST_FORMAT[1];

				player.setPlayerListName(arena.getBroadcaster().replaceVariables(team, null, tabName));

				// Cancel title animation
				if (!Settings.Ingame.ANIMATE_TITLE_INGAME && CompMetadata.hasTempMetadata(player, Constants.Metadata.SCOREBOARD_TITLE_ANIMATION_TAG)) {
					final BukkitTask animation = (BukkitTask) CompMetadata.getTempMetadata(player, Constants.Metadata.SCOREBOARD_TITLE_ANIMATION_TAG).value();

					if (animation != null)
						animation.cancel();

					CompMetadata.removeTempMetadata(player, Constants.Metadata.SCOREBOARD_TITLE_ANIMATION_TAG);
				}
			}

		// Force static title on scoreboards
		if (!Settings.Ingame.ANIMATE_TITLE_INGAME)
			setTitle(Messages.Scoreboard.TITLE);

		updateRows(Arena.ArenaState.INGAME);
	}

	/**
	 * Unregisters the main team and the arena teams' scoreboard teams
	 */
	public final void unregisterTeams() {
		mainTeam.unregister();

		for (final Team team : teams.values())
			team.unregister();
	}

	/**
	 * The scoreboard for spectators
	 * <p>
	 * It doesn't show the ingame stats the normal scoreboard shows, such as kills and gold
	 */
	public class SpectatorScoreboard extends PacketScoreboard {
		SpectatorScoreboard() {
			super(true);

			setTitle(Messages.Scoreboard.TITLE);
			addRows(Messages.Scoreboard.SPECTATOR_LINES);
		}

		/**
		 * @see org.mineacademy.fo.model.PacketScoreboard#replaceVariables(String, org.bukkit.entity.Player)
		 */
		@Override
		protected List<String> replaceVariables(final String row, final Player player) {
			final Arena arena = ArenaScoreboard.this.arena.get();
			final List<String> lines = new ArrayList<>();

			if (row.equals("{teams}"))
				for (final ArenaTeam team : arena.getSettings().getTeams()) {
					final String teamLine = createTeamLine(team).replace("{you}", arena.getTeamPlayers(team).contains(player) ? Messages.Scoreboard.YOU_MARKER : "");

					lines.add(teamLine);
				}

			else if (row.contains("{nextBeast}")) {
				final String nextBeastText = arena.getBeast() != null ?
						Messages.Scoreboard.BEAST_SPAWNED :
						Messages.Scoreboard.BEAST_TIME_LEFT.replace("{timeLeft}",
								Messages.Scoreboard.BEAST_TIME_FORMAT.format(arena.getBeastCountdown().getTimeLeft() * 1000));

				lines.add(arena.getBroadcaster().replaceVariables(player, row.replace("{nextBeast}", nextBeastText)));

			} else if (row.contains("{target}")) {
				final UUID target = arena.getCache(player).getIngameStats().getSpectatorTarget();

				lines.add(arena.getBroadcaster().replaceVariables(player, row.replace("{target}",
						target != null ? Messages.Scoreboard.SPECTATOR_HAS_TARGET.replace("{name}", Remain.getPlayerByUUID(target).getName()) :
								Messages.Scoreboard.SPECTATOR_NO_TARGET)));

			} else
				lines.add(arena.getBroadcaster().replaceVariables(player, row));

			return lines;
		}
	}
}
