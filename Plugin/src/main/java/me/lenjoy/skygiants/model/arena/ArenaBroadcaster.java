package me.lenjoy.skygiants.model.arena;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

import javax.annotation.Nullable;

import me.lenjoy.skygiants.model.ArenaJoinMode;
import me.lenjoy.skygiants.model.SGTeam;
import me.lenjoy.skygiants.model.arena.countdown.ArenaStartCountdown;
import me.lenjoy.skygiants.settings.Messages;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.ChatColor;
import org.bukkit.entity.Giant;
import org.bukkit.entity.Player;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.MathUtil;
import org.mineacademy.fo.collection.SerializedMap;
import org.mineacademy.fo.model.BoxedMessage;
import org.mineacademy.fo.model.Replacer;
import org.mineacademy.fo.model.Variables;
import org.mineacademy.fo.remain.CompAttribute;
import org.mineacademy.fo.remain.CompColor;
import org.mineacademy.fo.remain.Remain;
import org.mineacademy.fo.settings.model.SimpleDisplay;
import org.mineacademy.fo.settings.model.SimpleProgressDisplay;

import lombok.NonNull;

/**
 * A broadcaster for an arena, broadcasting messages, telling people and teams messages,
 * and even showing SimpleDisplays and progress bars.
 * <p>
 * Also contains the main variable replacer methods.
 */
public final class ArenaBroadcaster {

	private final Arena arena;

	public ArenaBroadcaster(final Arena arena) {
		this.arena = arena;
	}

	/**
	 * Broadcasts the message to the arena's players
	 *
	 * @param addPrefix
	 * @param messages
	 */
	public void broadcast(final boolean addPrefix, @NonNull final String... messages) {
		for (final Player player : arena.getAllPlayers())
			for (final String message : messages)
				tell(player, addPrefix, replaceVariables(null, null, message));
	}

	/**
	 * Broadcasts the message to the arena's players, replacing {player} with the target
	 *
	 * @param target
	 * @param messages
	 */
	public void broadcast(final Player target, final boolean addPrefix, @NonNull final String... messages) {
		for (final Player player : arena.getAllPlayers())
			for (final String message : messages)
				tell(player, addPrefix, replaceVariables(target, message));
	}

	/**
	 * Broadcasts the display to the arena's players
	 *
	 * @param display
	 * @param replacer
	 */
	public void broadcast(@NonNull final SimpleDisplay display, final Function<String, String> replacer) {
		final Function<String, String> notNullReplacer = Common.getOrDefault(replacer, Function.identity());

		for (final Player player : arena.getAllPlayers())
			tell(player, display, message -> replaceVariables(null, null, notNullReplacer.apply(message)));
	}

	/**
	 * Broadcasts the display to the arena's players, replacing {player} with the target
	 *
	 * @param target
	 * @param display
	 * @param replacer
	 */
	public void broadcast(final Player target, @NonNull final SimpleDisplay display, final Function<String, String> replacer) {
		final Function<String, String> notNullReplacer = Common.getOrDefault(replacer, Function.identity());

		for (final Player player : arena.getAllPlayers())
			tell(player, display, message -> replaceVariables(target, notNullReplacer.apply(message)));
	}

	/**
	 * Broadcasts the message to the arena's players except the given player, replacing {player} with the target
	 *
	 * @param except
	 * @param target
	 * @param message
	 */
	public void broadcastExcept(final Player target, final Player except, final boolean addPrefix, @NonNull final String message) {
		final List<Player> players = arena.getAllPlayers();

		players.remove(except);

		for (final Player player : players)
			tell(player, addPrefix, replaceVariables(target, message));
	}

	/**
	 * Broadcasts the given message to the team's players, with the variables replaced
	 *
	 * @param team
	 * @param messages
	 */
	public void tellTeam(final ArenaTeam team, final boolean addPrefix, @NonNull final String... messages) {
		for (final Player player : team.getPlayers())
			for (final String message : messages)
				tell(player, addPrefix, message);
	}

	/**
	 * Broadcasts the display to the given team's players, with the variables replaced
	 *
	 * @param team
	 * @param display
	 */
	public void tellTeam(@NonNull final ArenaTeam team, @NonNull final SimpleDisplay display, final Function<String, String> replacer) {
		final Function<String, String> notNullReplacer = Common.getOrDefault(replacer, Function.identity());

		display.show(team.getPlayers(), message -> replaceVariables(team, null, notNullReplacer.apply(message)));
	}

	/**
	 * Broadcasts the given display to the team's players with the given progress
	 *
	 * @param team
	 * @param display
	 * @param progress the progress in percentage from 0 to 100
	 * @param replacer
	 */
	public void tellTeamProgress(@NonNull final ArenaTeam team, final SimpleProgressDisplay display, final int progress, final Function<String, String> replacer) {
		final Function<String, String> notNullReplacer = Common.getOrDefault(replacer, Function.identity());

		for (final Player player : team.getPlayers())
			tellProgress(player, display, progress, message -> replaceVariables(team, null, notNullReplacer.apply(message)));
	}

	/**
	 * Displays the team giant's health with the given progress display
	 *
	 * @param team
	 * @param display
	 */
	public void tellTeamGiantHealth(@NonNull final ArenaTeam team, @NonNull final SimpleProgressDisplay display) {
		final Giant giant = team.getGiant();
		final int maxHealth = giant != null ? CompAttribute.MAX_HEALTH.get(giant).intValue() : 0;
		final int progress = giant != null ? MathUtil.percent(Remain.getHealth(giant), maxHealth) : 0;

		tellTeamProgress(team, display, progress, null);
	}

	/**
	 * Sends the message to the given player, replacing {player} with their name
	 *
	 * @param player
	 * @param message
	 */
	public void tell(final Player player, final boolean addPrefix, @NonNull String message) {
		// Send it in frames if starts with <framed>
		if (message.startsWith("<framed>")) {
			final String[] split = StringUtils.splitByWholeSeparator(message.substring(8), "::");
			final CompColor frameColor = CompColor.fromName(split[0]);
			message = String.join("::", Arrays.copyOfRange(split, 1, split.length));

			BoxedMessage.tell(player, ChatColor.getByChar(frameColor.getChatColor().getCode()), replaceVariables(player, message));
			return;
		}

		// Send as chat message
		if (addPrefix)
			Common.tell(player, replaceVariables(player, message));
		else
			Common.tellNoPrefix(player, replaceVariables(player, message));
	}

	/**
	 * Displays the message to the given player, replacing {player} with their name
	 *
	 * @param player
	 * @param display
	 */
	public void tell(final Player player, @NonNull final SimpleDisplay display, final Function<String, String> replacer) {
		final Function<String, String> notNullReplacer = Common.getOrDefault(replacer, Function.identity());

		display.show(player, message -> replaceVariables(player, notNullReplacer.apply(message)));
	}

	/**
	 * Displays the progress bar to the player with the given progress and replacements
	 *
	 * @param player
	 * @param display
	 * @param percent  the percentage from 0 to 100
	 * @param replacer
	 */
	public void tellProgress(final Player player, @NonNull final SimpleProgressDisplay display, final int percent, final Function<String, String> replacer) {
		final Function<String, String> notNullReplacer = Common.getOrDefault(replacer, Function.identity());

		display.showProgress(player, percent, message -> replaceVariables(player, notNullReplacer.apply(message)));
	}

	// -----------------------------------------------------------------------------
	// Replacing variables
	// -----------------------------------------------------------------------------

	/**
	 * Replaces variables in the message with the arena's, given player's and their team's data
	 *
	 * @param player  doesn't need to be in a team
	 * @param message
	 * @return
	 */
	public String replaceVariables(@NonNull final Player player, @NonNull final String message) {
		final ArenaPlayer cache = arena.getIngameData(player);

		return replaceVariables(cache != null ? cache.getAssignedTeam() : null, player, message);
	}

	/**
	 * Replaces variables in the message with the arena's, given player's and team's data
	 *
	 * @param ingameTeam can be null
	 * @param player can be null
	 * @param message
	 * @return
	 */
	public String replaceVariables(@Nullable final ArenaTeam ingameTeam, @Nullable final Player player, @NonNull String message) {
		final Arena arena = this.arena;

		// Replace basic arena settings
		message = Replacer.replaceArray(message,
				"date", Messages.Scoreboard.DATE_FORMAT.format(System.currentTimeMillis()),
				"arenaName", arena.getName(),
				"players", arena.getPlayers(ArenaJoinMode.PLAYING).size(),
				"mode", arena.getGroup().getName(),
				"maxPlayers", arena.getGroup().getTeamSize() * arena.getSettings().getTeams().size());

		// Replace team variables
		if (ingameTeam != null) {
			final SGTeam team = ingameTeam.getTeam();
			final Giant giant = ingameTeam.getGiant();
			final int health = giant != null ? Remain.getHealth(giant) : 0;
			final int maxHealth = giant != null ? CompAttribute.MAX_HEALTH.get(giant).intValue() : 0;

			message = Replacer.replaceArray(message,
					"teamColor", team.getColor().getChatColor(),
					"teamName", team.getName(),
					"teamLetter", team.getName().charAt(0),
					"giantHealth", health,
					"maxGiantHealth", maxHealth,
					"giantHealthPercent", MathUtil.percent(health, maxHealth),
					"playersLeft", ingameTeam.getPlayers().size());
		}

		// Replace ingame data
		final SerializedMap replacements = new SerializedMap();

		switch (arena.getState()) {
			case STARTING:
				final ArenaStartCountdown countdown = arena.getTaskScheduler().getStartCountdown();
				final int timeLeft = countdown != null ? countdown.getTimeLeft() : 0;

				replacements.putArray(
						"timeLeft", timeLeft,
						"timeLeftColored", Messages.Lobby.TIMELEFT_RANGES.formatWithColor(timeLeft),
						"seconds", Messages.SECOND_PLURAL.formatWithoutCount(timeLeft));
				break;

			case WARMUP:
				replacements.putArray(
						"timeLeftText", Messages.Scoreboard.WARMUP_TIME_LEFT,
						"timeLeft", Messages.Scoreboard.TIME_FORMAT.format(arena.getTaskScheduler().getWarmupCountdown().getTimeLeft() * 1000));
				break;

			case INGAME:
				replacements.putArray(
						"timeLeftText", Messages.Scoreboard.INGAME_TIME_LEFT,
						"timeLeft", Messages.Scoreboard.TIME_FORMAT.format(arena.getTaskScheduler().getHeartbeat().getTimeLeft() * 1000));
				break;
		}

		return Variables.replace(message, player, replacements.asMap());
	}
}
