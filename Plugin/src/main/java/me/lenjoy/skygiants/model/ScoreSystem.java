package me.lenjoy.skygiants.model;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaGroup;
import me.lenjoy.skygiants.model.arena.ArenaPlayer;
import me.lenjoy.skygiants.model.arena.ArenaTeam;
import org.bukkit.entity.Giant;
import org.bukkit.entity.Player;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.remain.Remain;

import lombok.NonNull;

/**
 * Calculates post-game rating point changes using a hybrid Multi-Team Elo and
 * lobby-normalized individual performance model.
 * <p>
 * The overall point delta for a player is:
 * <pre>
 * delta = clamp(round(volatility * (outcomeDelta + performanceDelta)), -35, +45)
 * </pre>
 * where:
 * <ul>
 *   <li>{@code outcomeDelta} (~65-70% weight) is a pairwise multi-team Elo change
 *       based on team placement and opponent team average ratings.</li>
 *   <li>{@code performanceDelta} (~30-35% weight) is the player's Match Performance
 *       Score (MPS) normalized against the lobby average and clamped to {@code [-12, +15]}.</li>
 *   <li>{@code volatility} scales rating changes by {@code 1.5x-2.0x} during a player's
 *       first 10 placement games so ratings converge quickly.</li>
 * </ul>
 * <p>
 * Extend this class and override {@link #calculateScore(SGPlayer, SGTeam, double, double)}
 * or any protected helper/data hook to customize weights, connect persisted ratings and
 * placement counts, or plug in elimination history and extra combat metrics.
 */
public class ScoreSystem {

	// -------------------------------------------------------------------------------
	// Rating, Elo & placement volatility constants
	// -------------------------------------------------------------------------------

	/**
	 * Starting rating assumed for players when no persisted rating is provided
	 */
	protected static final double DEFAULT_RATING = 0.0;

	/**
	 * Elo scaling divisor where a 400-point gap corresponds to a ~91% expected win rate
	 */
	protected static final double ELO_DIVISOR = 400.0;

	/**
	 * Team Elo K-factor controlling the maximum magnitude of the placement component
	 */
	protected static final double K_TEAM = 32.0;

	/**
	 * Number of initial placement games that receive boosted rating volatility
	 */
	protected static final int PLACEMENT_GAMES = 10;

	/**
	 * Volatility multiplier on a player's very first game
	 */
	protected static final double MAX_PLACEMENT_MULTIPLIER = 2.0;

	/**
	 * Volatility multiplier on a player's last placement game before settling at 1.0x
	 */
	protected static final double MIN_PLACEMENT_MULTIPLIER = 1.5;

	// -------------------------------------------------------------------------------
	// Individual Match Performance Score (MPS) weights
	// -------------------------------------------------------------------------------

	/**
	 * MPS awarded per full enemy giant health pool ({@link ArenaGroup#getGiantHealth()}) dealt
	 */
	protected static final double GIANT_DAMAGE_WEIGHT = 25.0;

	/**
	 * Small last-hit MPS bonus per enemy giant killed (kept modest so damage stays primary)
	 */
	protected static final double GIANT_KILL_WEIGHT = 5.0;

	/**
	 * MPS awarded per full beast health pool ({@link ArenaGroup#getBeastHealth()}) dealt
	 */
	protected static final double BEAST_DAMAGE_WEIGHT = 8.0;

	/**
	 * MPS bonus per beast killed
	 */
	protected static final double BEAST_KILL_WEIGHT = 3.0;

	/**
	 * MPS awarded per final kill (eliminating a player whose giant is dead)
	 */
	protected static final double FINAL_KILL_WEIGHT = 6.0;

	/**
	 * MPS awarded per non-final player kill
	 */
	protected static final double KILL_WEIGHT = 2.0;

	/**
	 * MPS awarded per kill assist
	 */
	protected static final double ASSIST_WEIGHT = 1.5;

	/**
	 * MPS deducted per death
	 */
	protected static final double DEATH_PENALTY = 1.5;

	/**
	 * Maximum total MPS deducted from deaths so struggling players do not spiral
	 */
	protected static final double MAX_DEATH_PENALTY = 15.0;

	/**
	 * MPS bonus for shutting down a Wanted (Rampage) player
	 */
	protected static final double WANTED_SHUTDOWN_WEIGHT = 3.0;

	// -------------------------------------------------------------------------------
	// Normalization & clamping bounds
	// -------------------------------------------------------------------------------

	/**
	 * Divisor converting relative MPS ({@code playerMPS - lobbyAvgMPS}) into rating points
	 */
	protected static final double PERFORMANCE_SCALE = 3.0;

	/**
	 * Minimum individual performance modifier (penalizes AFK / zero-impact play)
	 */
	protected static final double MIN_PERFORMANCE_DELTA = -12.0;

	/**
	 * Maximum individual performance modifier (protects top carriers on losing teams)
	 */
	protected static final double MAX_PERFORMANCE_DELTA = 15.0;

	/**
	 * Lower bound on points lost in a single game
	 */
	protected static final double MIN_SCORE = -35.0;

	/**
	 * Upper bound on points gained in a single game
	 */
	protected static final double MAX_SCORE = 45.0;

	@NonNull
	private final Arena arena;

	public ScoreSystem(@NonNull final Arena arena) {
		this.arena = arena;
	}

	// -------------------------------------------------------------------------------
	// Primary entry point
	// -------------------------------------------------------------------------------

	/**
	 * Calculates the post-game rating deltas for all players in the arena.
	 * <p>
	 * The returned map contains the rounded and clamped point delta for each player,
	 * which may be positive or negative depending on team placement and individual performance.
	 *
	 * @return a map of player UUIDs to their post-game rating deltas
	 */
	public final Map<UUID, Double> calculateScores() {
		final Map<UUID, Double> scores = new HashMap<>();
		final double lobbyAvgMps = calculateLobbyAveragePerformance();

		for (final SGTeam team : arena.getSettings().getTeams()) {
			final ArenaTeam ingameTeam = arena.getTeamStatistics(team);

			// Team placement vs expected pairwise Elo outcome (~65-70% weight)
			final double teamOutcomeDelta = calculateTeamOutcomeDelta(ingameTeam);

			for (final Player player : ingameTeam.getPlayers()) {
				final ArenaPlayer cache = arena.getIngameData(player);
				final double score = calculateScore(cache, team, lobbyAvgMps, teamOutcomeDelta);

				scores.put(player.getUniqueId(), score);
			}
		}

		return scores;
	}

	/**
	 * Calculates the post-game rating delta (points gained or lost) for the given player.
	 *
	 * @param player the player whose score is being calculated
	 * @param team   the team the player played for during the match (passed explicitly
	 *               because {@link ArenaPlayer#getAssignedTeam()} is cleared on final death)
	 * @param lobbyAvgMps the average performance of all players in the lobby
	 * @param teamOutcomeDelta the team outcome delta
	 * @return the rounded and clamped point delta in {@code [MIN_SCORE, MAX_SCORE]}
	 */
	public double calculateScore(final ArenaPlayer player, final SGTeam team, final double lobbyAvgMps, final double teamOutcomeDelta) {
		Valid.checkNotNull(player, "ArenaPlayer cannot be null");
		Valid.checkNotNull(team, "ArenaTeam cannot be null");

		// Individual objective and combat impact normalized against the lobby mean (~30-35% weight)
		final double performanceDelta = calculatePerformanceDelta(player, lobbyAvgMps);

		// Boost early rating convergence for players still in placement matches
		final double volatility = calculateVolatilityMultiplier(player);

		final double rawDelta = Math.round(volatility * (teamOutcomeDelta + performanceDelta));

		return clampScore(rawDelta);
	}

	// -------------------------------------------------------------------------------
	// Team outcome (Multi-Team Pairwise Elo)
	// -------------------------------------------------------------------------------

	/**
	 * Calculates the team outcome component using multi-team pairwise Elo.
	 * <p>
	 * Compares the team's average rating against every other active team in the arena
	 * to determine its expected placement score {@code E_i}, then compares that against
	 * the actual placement score {@code S_i = (N - rank) / (N - 1)}.
	 *
	 * @param team  the player's team
	 * @return {@code K_TEAM * (S_i - E_i)}, or {@code 0.0} if fewer than 2 teams are active
	 */
	protected double calculateTeamOutcomeDelta(final ArenaTeam team) {
		final List<ArenaTeam> activeTeams = getActiveTeams();
		final int teamCount = activeTeams.size();

		if (teamCount <= 1)
			return 0.0;

		final double teamRating = getTeamAverageRating(team);
		double expectedSum = 0.0;
		int opponentCount = 0;

		// Average pairwise expected win probability against every other active team
		for (final ArenaTeam opponent : activeTeams) {
			if (opponent.equals(team))
				continue;

			final double opponentRating = getTeamAverageRating(opponent);
			expectedSum += 1.0 / (1.0 + Math.pow(10.0, (opponentRating - teamRating) / ELO_DIVISOR));
			opponentCount++;
		}

		if (opponentCount == 0)
			return 0.0;

		final double expectedScore = expectedSum / opponentCount;

		// Map 1-based placement rank to [0.0, 1.0]: for 4 teams -> 1.0, 0.67, 0.33, 0.0
		final double placement = getTeamPlacement(team, activeTeams);
		final double actualScore = Math.max(0.0, Math.min(1.0, (teamCount - placement) / (teamCount - 1)));

		return K_TEAM * (actualScore - expectedScore);
	}

	/**
	 * Determines the 1-based placement rank of the given team among the active teams.
	 * <p>
	 * Surviving teams are ranked ahead of eliminated teams by remaining Giant HP ratio,
	 * then by alive player count (handling time-limit endings). Eliminated teams share
	 * the average of the remaining bottom ranks so the outcome component stays zero-sum;
	 * override this method once elimination order is recorded to return exact 1st-4th ranks.
	 *
	 * @param team        the team being ranked
	 * @param activeTeams all teams participating in the match
	 * @return 1-based placement rank (fractional when teams tie)
	 */
	protected double getTeamPlacement(final ArenaTeam team, final List<ArenaTeam> activeTeams) {
		final List<ArenaTeam> aliveTeams = arena.getAliveTeams();

		if (!team.isEliminated()) {
			// Sole surviving team finished 1st
			if (aliveTeams.size() == 1)
				return 1.0;

			// Multiple surviving teams (e.g. game timer expired): rank by Giant HP %, then alive players
			final double teamHealthRatio = getGiantHealthRatio(team, arena);
			final int teamPlayerCount = team.getPlayers().size();

			int betterCount = 0;
			int tiedCount = 0;

			for (final ArenaTeam other : aliveTeams) {
				if (other.equals(team))
					continue;

				final double otherHealthRatio = getGiantHealthRatio(other, arena);
				final int otherPlayerCount = other.getPlayers().size();

				final int healthCompare = Double.compare(otherHealthRatio, teamHealthRatio);

				if (healthCompare > 0 || (healthCompare == 0 && otherPlayerCount > teamPlayerCount))
					betterCount++;
				else if (healthCompare == 0 && otherPlayerCount == teamPlayerCount)
					tiedCount++;
			}

			return 1.0 + betterCount + (tiedCount / 2.0);
		}

		// Without explicit elimination order, eliminated teams tie across the remaining bottom ranks
		final int firstEliminatedRank = aliveTeams.size() + 1;
		final int lastRank = Math.max(firstEliminatedRank, activeTeams.size());

		return (firstEliminatedRank + lastRank) / 2.0;
	}

	// -------------------------------------------------------------------------------
	// Individual performance (Lobby-Normalized MPS)
	// -------------------------------------------------------------------------------

	/**
	 * Calculates the player's individual performance modifier normalized against the lobby average.
	 * <p>
	 * Normalizing against the lobby mean prevents long or high-kill matches from causing
	 * rating inflation, while clamping to {@code [-12, +15]} grants carry protection on
	 * losing teams and limits gains for low-impact players on winning teams.
	 *
	 * @param player the player being evaluated
	 * @return the clamped performance delta in {@code [MIN_PERFORMANCE_DELTA, MAX_PERFORMANCE_DELTA]}
	 */
	protected double calculatePerformanceDelta(final ArenaPlayer player, final double lobbyAvgMps) {
		final double playerMps = calculateMatchPerformanceScore(player);
		final double rawPerformanceDelta = (playerMps - lobbyAvgMps) / PERFORMANCE_SCALE;

		return Math.max(MIN_PERFORMANCE_DELTA, Math.min(MAX_PERFORMANCE_DELTA, rawPerformanceDelta));
	}

	/**
	 * Computes the raw Match Performance Score (MPS) from SkyGiants objective and combat stats.
	 *
	 * @param ingamePlayer the ingamePlayer whose stats are scored
	 * @return the ingamePlayer's raw MPS for the match
	 */
	protected double calculateMatchPerformanceScore(final ArenaPlayer ingamePlayer) {
		final ArenaGroup group = arena.getGroup();
		if (ingamePlayer.getAssignedTeam() == null)
			return 0.0;

		// Giant objective: damage normalized by Giant max HP prevents last-hit stealing
		final int giantHealth = group.getGiantHealth();
		final double giantDamageScore = giantHealth > 0
				? ((double) ingamePlayer.getGiantDamage() / giantHealth) * GIANT_DAMAGE_WEIGHT
				: 0.0;

		// Beast objective: rewards contesting center buffs for the team
		final int beastHealth = group.getBeastHealth();
		final double beastDamageScore = beastHealth > 0
				? ((double) ingamePlayer.getBeastDamage() / beastHealth) * BEAST_DAMAGE_WEIGHT
				: 0.0;
		final double beastKillScore = ingamePlayer.getAssignedTeam().getBeastKills() * BEAST_KILL_WEIGHT;

		// PvP impact: final kills weigh more than regular kills; death penalty is capped
		final double killScore = (ingamePlayer.getFinalKills() * FINAL_KILL_WEIGHT)
				+ (ingamePlayer.getKills() * KILL_WEIGHT)
				+ (getAssists(ingamePlayer) * ASSIST_WEIGHT)
				+ (ingamePlayer.getWantedKills() * WANTED_SHUTDOWN_WEIGHT);
		final double deathPenalty = Math.min(MAX_DEATH_PENALTY, ingamePlayer.getDeaths() * DEATH_PENALTY);

		return giantDamageScore + beastDamageScore + beastKillScore + killScore - deathPenalty;
	}

	/**
	 * Computes the mean Match Performance Score across all participating players in the arena.
	 *
	 * @return the average MPS across the lobby
	 */
	protected double calculateLobbyAveragePerformance() {
		final Collection<ArenaPlayer> participants = getLobbyParticipants();

		double totalMps = 0.0;
		int count = 0;

		for (final ArenaPlayer participant : participants) {
			totalMps += calculateMatchPerformanceScore(participant);
			count++;
		}

		return count > 0 ? totalMps / count : 0.0;
	}

	// -------------------------------------------------------------------------------
	// Volatility & clamping
	// -------------------------------------------------------------------------------

	/**
	 * Calculates the placement volatility multiplier for a player.
	 * <p>
	 * Scales linearly from {@link #MAX_PLACEMENT_MULTIPLIER} ({@code 2.0x}) on game 0 down
	 * to {@link #MIN_PLACEMENT_MULTIPLIER} ({@code 1.5x}) on the final placement game, then
	 * settles at {@code 1.0x} once {@link #PLACEMENT_GAMES} matches have been completed.
	 *
	 * @param player the player being evaluated
	 * @return the volatility multiplier
	 */
	protected double calculateVolatilityMultiplier(final ArenaPlayer player) {
		final int gamesPlayed = Math.max(0, player.getPlayer().getStatistics().getGamesPlayed());

		if (gamesPlayed >= PLACEMENT_GAMES)
			return 1.0;

		if (PLACEMENT_GAMES <= 1)
			return MAX_PLACEMENT_MULTIPLIER;

		final double progress = (double) gamesPlayed / (PLACEMENT_GAMES - 1);

		return MAX_PLACEMENT_MULTIPLIER - ((MAX_PLACEMENT_MULTIPLIER - MIN_PLACEMENT_MULTIPLIER) * progress);
	}

	/**
	 * Clamps the final match score between {@link #MIN_SCORE} and {@link #MAX_SCORE}
	 * to prevent extreme rating swings from outlier games.
	 *
	 * @param score the unclamped match score
	 * @return the clamped score
	 */
	protected double clampScore(final double score) {
		return Math.max(MIN_SCORE, Math.min(MAX_SCORE, score));
	}

	// -------------------------------------------------------------------------------
	// Overridable data hooks for persisted ratings & extended match tracking
	// -------------------------------------------------------------------------------

	/**
	 * Returns all teams considered active for Elo and placement calculations.
	 * Override if matches can start with empty teams excluded from Elo.
	 *
	 * @return the list of active teams
	 */
	protected List<ArenaTeam> getActiveTeams() {
		return Common.convert(arena.getSettings().getTeams(), arena::getTeamStatistics);
	}

	/**
	 * Returns the players included when computing the lobby average MPS.
	 * Defaults to all players still tracked in the arena (playing and spectating).
	 * Override when using a start-of-match participant snapshot.
	 *
	 * @return the participating players
	 */
	protected Collection<ArenaPlayer> getLobbyParticipants() {
		return arena.getPlayers(null);
	}

	/**
	 * Returns the average rating of the players on the given team.
	 * Falls back to {@link #DEFAULT_RATING} if no players remain assigned to the team.
	 * Override when using a start-of-match team roster snapshot.
	 *
	 * @param team  the team
	 * @return the team's average rating
	 */
	protected double getTeamAverageRating(final ArenaTeam team) {
		final List<Player> teamPlayers = team.getPlayers();

		if (teamPlayers.isEmpty())
			return DEFAULT_RATING;

		double sum = 0.0;

		for (final Player member : teamPlayers)
			sum += SGPlayer.getCache(member).getStatistics().getRating();

		return sum / teamPlayers.size();
	}

	/**
	 * Returns the number of kill assists the player earned this match.
	 * Override once assist tracking is added to {@link ArenaPlayer}.
	 *
	 * @param player the player
	 * @return assist count (defaults to {@code 0})
	 */
	protected int getAssists(final ArenaPlayer player) {
		return 0;
	}

	/**
	 * Returns the remaining health ratio ({@code 0.0} to {@code 1.0}) of a team's Giant.
	 *
	 * @param team  the team
	 * @param arena the arena
	 * @return Giant health ratio, or {@code 0.0} if the Giant is dead or missing
	 */
	protected double getGiantHealthRatio(final ArenaTeam team, final Arena arena) {
		final Giant giant = team.getGiant();
		final int maxGiantHealth = arena.getGroup().getGiantHealth();

		if (giant == null || giant.isDead() || maxGiantHealth <= 0)
			return 0.0;

		return Math.max(0.0, Math.min(1.0, (double) Remain.getHealth(giant) / maxGiantHealth));
	}
}
