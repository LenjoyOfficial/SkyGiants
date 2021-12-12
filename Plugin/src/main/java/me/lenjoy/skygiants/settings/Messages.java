package me.lenjoy.skygiants.settings;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import me.lenjoy.skygiants.model.Arena;
import me.lenjoy.skygiants.model.ArenaDeathCause;
import me.lenjoy.skygiants.settings.actionbar.ActionbarElement;
import org.apache.commons.lang.StringUtils;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.Messenger;
import org.mineacademy.fo.collection.SerializedMap;
import org.mineacademy.fo.menu.button.ButtonReturnBack;
import org.mineacademy.fo.model.ColoredRanges;
import org.mineacademy.fo.model.SimpleSound;
import org.mineacademy.fo.settings.SimpleLocalization;
import org.mineacademy.fo.settings.YamlConfig;
import org.mineacademy.fo.settings.YamlStaticConfig;
import org.mineacademy.fo.settings.model.SimpleDisplay;
import org.mineacademy.fo.settings.model.SimpleProgressDisplay;

public final class Messages extends SimpleLocalization {

	public static YamlConfig.CasusHelper SECOND_PLURAL;

	/**
	 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
	 */
	private static void init() {
		pathPrefix(null);

		Messenger.setErrorPrefix(getString("ErrorPrefix"));
		org.mineacademy.fo.menu.Menu.setSound(new SimpleSound(getString("Menu.OpenSound")));
		ButtonReturnBack.setMaterial(getMaterial("Menu.Button_Return_Material"));

		pathPrefix("PluralForms");

		SECOND_PLURAL = getCasus("Seconds");
	}

	public static final class Commands {
		public static final class Errors {
			// Setup
			public static String ARENA_ALREADY_EXISTS;
			public static String GROUP_ALREADY_EXISTS;
			public static String NO_ARENA;
			public static String NO_GROUP;
			public static String NOT_EDITING;
			public static String ALREADY_EDITING;

			public static String SOMEONE_ELSE_ALREADY_EDITING;

			// Arena
			public static String ALREADY_PLAYING;
			public static String FULL_LOBBY;
			public static String NOT_PLAYING;
			public static String NO_AVAILABLE_ARENA;
			public static String KICKED_ARENA_MAINTENANCE;
			public static String KICKED_FROM_STOPPING;

			public static Map<Arena.ArenaState, String> STATE_ERRORS = new HashMap<>();

			/**
			 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
			 */
			private static void init() {
				ARENA_ALREADY_EXISTS = getString("ArenaAlreadyExists");
				GROUP_ALREADY_EXISTS = getString("GroupAlreadyExists");
				NO_ARENA = getString("NoArena");
				NO_GROUP = getString("NoGroup");
				NOT_EDITING = getString("NotEditing");
				ALREADY_EDITING = getString("AlreadyEditing");

				SOMEONE_ELSE_ALREADY_EDITING = getString("ArenaAlreadyEditedBySomeoneElse");

				ALREADY_PLAYING = getString("AlreadyPlaying");
				FULL_LOBBY = getString("FullLobby");
				NOT_PLAYING = getString("NotPlaying");
				NO_AVAILABLE_ARENA = getString("NoAvailableArena");
				KICKED_ARENA_MAINTENANCE = getString("KickedFromMaintenance");
				KICKED_FROM_STOPPING = getString("KickedFromStopping");

				STATE_ERRORS.put(Arena.ArenaState.EDITING, getString("States.Setuping"));
				STATE_ERRORS.put(Arena.ArenaState.WARMUP, getString("States.Ingame"));
				STATE_ERRORS.put(Arena.ArenaState.INGAME, getString("States.Ingame"));
				STATE_ERRORS.put(Arena.ArenaState.ENDING, getString("States.Ending"));
			}
		}

		// Setup
		public static String ARENA_CREATED;
		public static String GROUP_CREATED;
		public static String STARTED_EDITING;
		public static String LEFT_EDITING;
		public static String ARENA_DELETED;
		public static String ARENA_STOPPED;

		// Arena
		public static String SPECTATING_ARENA;
		public static String CAN_SPECTATE_ARENA;


		/**
		 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
		 */
		private static void init() {
			pathPrefix("Commands");

			ARENA_CREATED = getString("ArenaCreated");
			GROUP_CREATED = getString("GroupCreated");
			STARTED_EDITING = getString("StartedEditing");
			LEFT_EDITING = getString("LeftEditing");
			ARENA_DELETED = getString("ArenaDeleted");
			ARENA_STOPPED = getString("ArenaStopped");
			SPECTATING_ARENA = getString("SpectatingArena");
			CAN_SPECTATE_ARENA = getString("CanSpectateArena");
		}
	}

	public static final class Lobby {
		public static String JOIN;
		public static String LEAVE;
		public static String MESSAGE_FORMAT;

		public static String COUNTDOWN;
		public static ColoredRanges TIMELEFT_RANGES;
		public static SimpleDisplay CANCEL_COUNTDOWN;

		public static String LEAVE_WAITING;
		public static String CANCEL_WAITING;

		/**
		 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
		 */
		private static void init() {
			pathPrefix("Arena.Lobby");

			JOIN = getString("JoinMessage");
			LEAVE = getString("LeaveMessage");
			MESSAGE_FORMAT = getString("MessageFormat");

			COUNTDOWN = getString("Countdown.Message");
			TIMELEFT_RANGES = getColoredRanges("Countdown.RangeColors");
			CANCEL_COUNTDOWN = getDisplay("CancelCountdown");

			LEAVE_WAITING = getString("LeaveWaiting");
			CANCEL_WAITING = getString("CancelLeaving");
		}
	}

	public static final class Ingame {

		public static final class Players {
			public static List<String> FIGHT_ANIMATION;

			public static String[] TABLIST_FORMAT;
			public static String[] SPECTATOR_TABLIST_FORMAT;
			public static String[] NAME_PREFIX_SUFFIX;
			public static String HEALTH_SUFFIX;

			public static String PLAYER_BAR_SEPARATOR;
			public static List<ActionbarElement> PLAYER_BAR_ELEMENTS = new ArrayList<>();

			public static String TEAM_MESSAGE_FORMAT;
			public static String SHOUT_MESSAGE_FORMAT;
			public static String SPECTATOR_MESSAGE_FORMAT;

			public static List<String> RAMPAGE_ANIMATION;
			public static List<String> WANTED_HOLOGRAM_LORE;

			public static String PLACE_OUTSIDE_ARENA;
			public static String PLACE_PROTECTED_AREA;

			public static String BREAK_OUTSIDE_ARENA;
			public static String BREAK_DEFAULT_BLOCK;
			public static String BREAK_PROTECTED_AREA;

			/**
			 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
			 */
			private static void init() {
				pathPrefix("Arena.Warmup");

				FIGHT_ANIMATION = getStringList("FightTitle");

				pathPrefix("Arena.Ingame.Players");

				TABLIST_FORMAT = StringUtils.split(Common.colorize(getString("TablistFormat")), "|");
				SPECTATOR_TABLIST_FORMAT = StringUtils.split(Common.colorize(getString("SpectatorTablistFormat")), "|");
				NAME_PREFIX_SUFFIX = StringUtils.split(Common.colorize(getString("NameFormat")), "|");
				HEALTH_SUFFIX = Common.colorize(getString("HealthSuffix"));

				TEAM_MESSAGE_FORMAT = getString("TeamMessageFormat");
				SHOUT_MESSAGE_FORMAT = getString("ShoutMessageFormat");
				SPECTATOR_MESSAGE_FORMAT = getString("SpectatorMessageFormat");

				RAMPAGE_ANIMATION = getStringList("Rampage.RampageTitle");
				WANTED_HOLOGRAM_LORE = getStringList("Rampage.Wanted_Hologram_Lore");

				PLACE_OUTSIDE_ARENA = getString("PlaceOutsideArena");
				PLACE_PROTECTED_AREA = getString("PlaceInProtectedArea");

				BREAK_OUTSIDE_ARENA = getString("BreakOutsideArena");
				BREAK_DEFAULT_BLOCK = getString("BreakDefaultBlock");
				BREAK_PROTECTED_AREA = getString("DestroyProtectedArea");

				pathPrefix("Arena.Ingame.Players.Player_Bar");

				PLAYER_BAR_SEPARATOR = Common.colorize(getString("Separator"));
				PLAYER_BAR_ELEMENTS.clear();

				for (final Map.Entry<String, Object> element : getMap("Elements").entrySet()) {
					final String identifier = element.getKey();
					final SerializedMap map = SerializedMap.of(element.getValue());

					PLAYER_BAR_ELEMENTS.add(ActionbarElement.getElement(identifier, map));
				}
			}
		}

		public static final class Giant {
			public static SimpleProgressDisplay GIANT_HEALTH_PROGRESS;
			public static SimpleProgressDisplay GIANT_ATTACKING_PROGRESS;

			public static SimpleDisplay GIANT_ATTACK_NOTIFY;
			public static SimpleDisplay GIANT_KILLED;
			public static SimpleDisplay GIANT_KILLED_FOR_TEAM;

			/**
			 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
			 */
			private static void init() {
				pathPrefix("Arena.Ingame.Giant");

				GIANT_HEALTH_PROGRESS = getProgressDisplay("HealthDisplay");
				GIANT_ATTACKING_PROGRESS = getProgressDisplay("AttackProgress");

				GIANT_ATTACK_NOTIFY = getDisplay("AttackNotify");
				GIANT_KILLED = getDisplay("Killed");
				GIANT_KILLED_FOR_TEAM = getDisplay("KilledForTeam");
			}
		}

		public static final class Beast {
			public static String DISPLAY_NAME;
			public static String BEAST_SPAWNED;
			public static String BEAST_KILLED;
			public static String BEAST_KILL_MESSAGE_TARGET;

			public static SimpleProgressDisplay BEAST_ATTACKING_PROGRESS;

			/**
			 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
			 */
			private static void init() {
				pathPrefix("Arena.Ingame.Beast");

				DISPLAY_NAME = getString("DisplayName");
				BEAST_SPAWNED = getString("BeastSpawned");
				BEAST_KILLED = getString("BeastKilled");
				BEAST_KILL_MESSAGE_TARGET = getString("ShowBeastKillMessageTo");

				BEAST_ATTACKING_PROGRESS = getProgressDisplay("AttackProgress");
			}
		}

		public static final class Death {
			public static final Map<ArenaDeathCause, String> DEATH_TYPES = new HashMap<>();
			public static String FINAL_KILL_SUFFIX;
			public static String GOT_GOLD;
			public static String GOT_GOLD_AS_WANTED;

			public static SimpleDisplay DEATH_COUNTER;
			public static List<String> RESPAWN_ANIMATION;

			/**
			 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
			 */
			private static void init() {
				pathPrefix("Arena.Ingame.Death");

				FINAL_KILL_SUFFIX = getString("FinalKill");
				for (final ArenaDeathCause cause : ArenaDeathCause.values())
					DEATH_TYPES.put(cause, getString("Types." + cause.getPath()));

				GOT_GOLD = getString("GotGold");
				GOT_GOLD_AS_WANTED = getString("GotGoldAsWanted");

				DEATH_COUNTER = getDisplay("RespawnCounter");
				RESPAWN_ANIMATION = getStringList("RespawnTitle");
			}
		}

		public static final class Spectator {
			public static SimpleDisplay START_FOLLOWING_DISPLAY;
			public static SimpleDisplay START_SPECTATING_DISPLAY;
			public static SimpleDisplay LEAVE_SPECTATING_DISPLAY;

			/**
			 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
			 */
			private static void init() {
				pathPrefix("Arena.Ingame.Spectator");

				START_FOLLOWING_DISPLAY = getDisplay("StartFollowing");
				START_SPECTATING_DISPLAY = getDisplay("StartSpectating");
				LEAVE_SPECTATING_DISPLAY = getDisplay("LeaveSpectating");
			}
		}
	}

	public static final class Shop {
		public static List<String> HOLOGRAM_LORE;

		public static String SUCCESSFUL_BUY;
		public static Integer SUCCESS_DELAY;

		public static String TOO_EXPENSIVE;
		public static Integer NOT_ENOUGH_DELAY;

		/**
		 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
		 */
		private static void init() {
			pathPrefix("Shop");

			HOLOGRAM_LORE = getStringList("Hologram_Lore");

			SUCCESSFUL_BUY = getString("SuccessfulBuy");
			SUCCESS_DELAY = getInteger("SuccessDelay");

			TOO_EXPENSIVE = getString("NotEnoughGold");
			NOT_ENOUGH_DELAY = getInteger("NotEnoughDelay");
		}
	}

	public static final class Scoreboard {
		public static SimpleDateFormat DATE_FORMAT;
		public static SimpleDateFormat TIME_FORMAT;
		public static SimpleDateFormat BEAST_TIME_FORMAT;

		public static String TITLE;
		public static List<String> TITLE_ANIMATION;

		public static Map<Arena.ArenaState, List<String>> SCOREBOARD_LINES = new HashMap<>();
		public static List<String> SPECTATOR_LINES;

		public static String WARMUP_TIME_LEFT;
		public static String INGAME_TIME_LEFT;

		// Teams
		public static String TEAMS_TEMPLATE;
		public static String YOU_MARKER;

		public static String ALIVE_GIANT_HEALTH;
		public static String PLAYERS_LEFT;
		public static String ELIMINATED_GIANT_HEALTH;

		public static String BEAST_TIME_LEFT;
		public static String BEAST_SPAWNED;

		public static String SPECTATOR_HAS_TARGET;
		public static String SPECTATOR_NO_TARGET;

		/**
		 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
		 */
		private static void init() {
			pathPrefix("Scoreboard");

			DATE_FORMAT = new SimpleDateFormat(getString("DateFormat"));
			TIME_FORMAT = new SimpleDateFormat(getString("TimeFormat"));
			BEAST_TIME_FORMAT = new SimpleDateFormat(getString("BeastTimeFormat"));

			TITLE = getString("Title.Static");
			TITLE_ANIMATION = getStringList("Title.Animated");

			SCOREBOARD_LINES.put(Arena.ArenaState.WAITING, getStringList("Waiting"));
			SCOREBOARD_LINES.put(Arena.ArenaState.STARTING, getStringList("Starting"));
			SCOREBOARD_LINES.put(Arena.ArenaState.WARMUP, getStringList("Ingame"));
			SCOREBOARD_LINES.put(Arena.ArenaState.INGAME, getStringList("Ingame"));

			SPECTATOR_LINES = getStringList("Spectator");

			WARMUP_TIME_LEFT = getString("WarmupTimeLeft");
			INGAME_TIME_LEFT = getString("IngameTimeLeft");

			TEAMS_TEMPLATE = getString("Teams.Template");
			YOU_MARKER = getString("Teams.YouMarker");

			ALIVE_GIANT_HEALTH = getString("Teams.GiantHealth.Alive");
			PLAYERS_LEFT = getString("Teams.GiantHealth.PlayersLeft");
			ELIMINATED_GIANT_HEALTH = getString("Teams.GiantHealth.Eliminated");

			BEAST_TIME_LEFT = getString("NextBeast.Timer");
			BEAST_SPAWNED = getString("NextBeast.WhenAlive");

			SPECTATOR_HAS_TARGET = getString("HasTarget");
			SPECTATOR_NO_TARGET = getString("NoTarget");
		}
	}

	/**
	 * @see org.mineacademy.fo.settings.YamlConfig#saveComments()
	 */
	@Override
	protected boolean saveComments() {
		return true;
	}

	/**
	 * @see org.mineacademy.fo.settings.SimpleLocalization#getConfigVersion()
	 */
	@Override
	protected int getConfigVersion() {
		return 1;
	}
}

