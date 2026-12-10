package me.lenjoy.skygiants.model.arena;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.ArenaJoinMode;
import me.lenjoy.skygiants.model.SGTeam;
import me.lenjoy.skygiants.model.arena.animation.ScoreboardTitleAnimation;
import me.lenjoy.skygiants.settings.Messages;
import me.lenjoy.skygiants.settings.Settings;
import me.lenjoy.skygiants.util.Constants;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.mineacademy.fo.model.PacketScoreboard;
import org.mineacademy.fo.remain.Remain;

import lombok.Getter;

/**
 * A scoreboard that displays information about the game for the players in an arena
 */
public class ArenaScoreboard extends PacketScoreboard {

	private final Arena arena;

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
	private final Map<SGTeam, Team> teams = new HashMap<>();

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

		this.arena = arena;
		this.spectatorScoreboard = new SpectatorScoreboard();
		this.scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();

		mainTeam = scoreboard.registerNewTeam(Constants.Scoreboard.COLLISION_TEAM_NAME);
		mainTeam.setCanSeeFriendlyInvisibles(true);

		try {
			mainTeam.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
		} catch (final NoClassDefFoundError ignored) {
		}

		for (final SGTeam team : arena.getSettings().getTeams()) {
			final ArenaTeam ingameTeam = arena.getTeamStatistics(team);
			final Team bukkitTeam = scoreboard.registerNewTeam("SG" + team.getName() + "Team");
			final String prefix = Messages.Ingame.Players.NAME_PREFIX_SUFFIX[0];

			try {
				bukkitTeam.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
				bukkitTeam.setColor(ChatColor.getByChar(team.getColor().getChatColor().getCode()));
			} catch (final NoClassDefFoundError | NoSuchMethodError ignored) {
			}

			bukkitTeam.setPrefix(arena.getBroadcaster().replaceVariables(ingameTeam, null, prefix));

			if (Messages.Ingame.Players.NAME_PREFIX_SUFFIX.length > 1)
				bukkitTeam.setSuffix(arena.getBroadcaster().replaceVariables(ingameTeam, null, Messages.Ingame.Players.NAME_PREFIX_SUFFIX[1]));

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
	protected List<String> replaceVariables(final String row, final Player player) {
		final List<String> rows = new ArrayList<>();

		if (arena != null)
			switch (arena.getState()) {
				case WAITING:
				case STARTING:
					rows.add(arena.getBroadcaster().replaceVariables(player, row));
					break;

				case WARMUP:
				case INGAME:
					if (row.equals("{teams}"))
						for (final SGTeam team : arena.getSettings().getTeams()) {
							final ArenaTeam ingameTeam = arena.getTeamStatistics(team);
							final String teamLine = createTeamLine(ingameTeam).replace("{you}", ingameTeam.getPlayers().contains(player) ? Messages.Scoreboard.YOU_MARKER : "");

							rows.add(teamLine);
						}

					else if (row.contains("{nextBeast}")) {
						final String nextBeastText = arena.getTaskScheduler().getBeastCountdown() == null ?
								Messages.Scoreboard.BEAST_SPAWNED :
								Messages.Scoreboard.BEAST_TIME_LEFT.replace("{timeLeft}",
										Messages.Scoreboard.BEAST_TIME_FORMAT.format(arena.getTaskScheduler().getBeastCountdown().getTimeLeft() * 1000));

						rows.add(arena.getBroadcaster().replaceVariables(player, row.replace("{nextBeast}", nextBeastText)));

					} else
						rows.add(arena.getBroadcaster().replaceVariables(player, row));
			}

		return rows;
	}

	/**
	 * Returns a new scoreboard line with the replaced team variables
	 */
	protected String createTeamLine(final ArenaTeam team) {
		String message = Messages.Scoreboard.TEAMS_TEMPLATE;

		if (arena != null && team.isEliminated())
			if (!team.getPlayers().isEmpty())
				message = message.replace("{giantHealth}", Messages.Scoreboard.PLAYERS_LEFT);
			else
				message = message.replace("{giantHealth}", Messages.Scoreboard.ELIMINATED_GIANT_HEALTH);

		else
			message = message.replace("{giantHealth}", Messages.Scoreboard.ALIVE_GIANT_HEALTH);

		return arena != null ? arena.getBroadcaster().replaceVariables(team, null, message) : "";
	}

	/**
	 * Updates this scoreboard and the spectator scoreboard
	 */
	public final void updateAllScoreboards() {
		updateScoreboards();
		spectatorScoreboard.updateScoreboards();
	}

	/**
	 * Stops this scoreboard and the spectator scoreboard
	 */
	public final void stopAllScoreboards() {
		stop();
		spectatorScoreboard.stop();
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
	 * Sets this scoreboard up for the player
	 *
	 * @param player
	 */
	public final void setupScoreboard(final Player player, final ArenaJoinMode mode) {
		final PacketScoreboard board = mode == ArenaJoinMode.SPECTATING ? spectatorScoreboard : this; // If the player is spectating, show them the spectator scoreboard

		if (arena == null)
			return;

		player.setScoreboard(scoreboard);
		board.show(player);

		final ArenaPlayer ingameData = arena.getIngameData(player);
		if (Settings.Ingame.ANIMATE_TITLE_INGAME || !arena.hasStarted())
			ingameData.setScoreboardTitleAnimation(new ScoreboardTitleAnimation(board, player).launch(true));

		// Display names
		mainTeam.addEntry(player.getName());

		if (arena.hasStarted())
			SkyGiantsPlugin.getCompatibility().updateHealthDisplay(player, arena);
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
		tabHealth = scoreboard.registerNewObjective(Constants.Scoreboard.TAB_HEALTH_OBJECTIVE, "health");
		tabHealth.setDisplaySlot(DisplaySlot.PLAYER_LIST);

		belowNameHealth = scoreboard.registerNewObjective(Constants.Scoreboard.BELOW_NAME_HEALTH_OBJECTIVE, "health");
		belowNameHealth.setDisplayName(Messages.Ingame.Players.HEALTH_SUFFIX);
		belowNameHealth.setDisplaySlot(DisplaySlot.BELOW_NAME);

		for (final SGTeam team : arena.getSettings().getTeams()) {
			final ArenaTeam ingameTeam = arena.getTeamStatistics(team);

			for (final Player player : ingameTeam.getPlayers()) {

				// Update health display
				SkyGiantsPlugin.getCompatibility().updateHealthDisplay(player, arena);

				// Team prefix
				teams.get(team).addEntry(player.getName());

				// Tablist name
				String tabName = Messages.Ingame.Players.TABLIST_FORMAT[0] + player.getName();

				if (Messages.Ingame.Players.TABLIST_FORMAT.length > 1)
					tabName += Messages.Ingame.Players.TABLIST_FORMAT[1];

				player.setPlayerListName(arena.getBroadcaster().replaceVariables(ingameTeam, null, tabName));

				// Cancel title animation
				final ArenaPlayer ingameData = arena.getIngameData(player);
				final BukkitTask animation = ingameData.getScoreboardTitleAnimation();

				if (!Settings.Ingame.ANIMATE_TITLE_INGAME && animation != null) {
					animation.cancel();
					ingameData.setScoreboardTitleAnimation(null);
				}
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
			final List<String> lines = new ArrayList<>();

			if (arena == null)
				return lines;

			if (row.equals("{teams}"))
				for (final SGTeam team : arena.getSettings().getTeams()) {
					final ArenaTeam ingameTeam = arena.getTeamStatistics(team);
					final String teamLine = createTeamLine(ingameTeam).replace("{you}", ingameTeam.getPlayers().contains(player) ? Messages.Scoreboard.YOU_MARKER : "");

					lines.add(teamLine);
				}

			else if (row.contains("{nextBeast}")) {
				final String nextBeastText = arena.getCurrentBeast() != null ?
						Messages.Scoreboard.BEAST_SPAWNED :
						Messages.Scoreboard.BEAST_TIME_LEFT.replace(
								"{timeLeft}", Messages.Scoreboard.BEAST_TIME_FORMAT.format(arena.getTaskScheduler().getBeastCountdown().getTimeLeft() * 1000)
						);

				lines.add(arena.getBroadcaster().replaceVariables(player, row.replace("{nextBeast}", nextBeastText)));

			} else if (row.contains("{target}")) {
				final ArenaPlayer cache = arena.getIngameData(player);
				final UUID target = cache != null ? cache.getSpectatorTarget() : null;

				lines.add(arena.getBroadcaster().replaceVariables(player, row.replace(
						"{target}", target != null ?
								Messages.Scoreboard.SPECTATOR_HAS_TARGET.replace("{name}", Remain.getPlayerByUUID(target).getName()) :
								Messages.Scoreboard.SPECTATOR_NO_TARGET))
				);

			} else
				lines.add(arena.getBroadcaster().replaceVariables(player, row));

			return lines;
		}
	}
}
