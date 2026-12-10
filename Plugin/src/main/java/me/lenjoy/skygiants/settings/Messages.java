package me.lenjoy.skygiants.settings;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import me.lenjoy.skygiants.model.ArenaDeathCause;
import me.lenjoy.skygiants.model.arena.Arena;
import org.apache.commons.lang3.StringUtils;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.Messenger;
import org.mineacademy.fo.model.ColoredRanges;
import org.mineacademy.fo.model.SimpleSound;
import org.mineacademy.fo.settings.FileConfig;
import org.mineacademy.fo.settings.SimpleLocalization;
import org.mineacademy.fo.settings.YamlStaticConfig;
import org.mineacademy.fo.settings.model.SimpleDisplay;
import org.mineacademy.fo.settings.model.SimpleProgressDisplay;

public final class Messages extends SimpleLocalization {

	public static FileConfig.AccusativeHelper SECOND_PLURAL;

	/**
	 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
	 */
	private static void init() {
		setPathPrefix(null);

		Messenger.setErrorPrefix(getString("Error_Prefix"));
		org.mineacademy.fo.menu.Menu.setSound(new SimpleSound(getString("Menu.Open_Sound")));

		setPathPrefix("Cases");

		SECOND_PLURAL = getCasus("Second");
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

			public static final Map<Arena.ArenaState, String> STATE_ERRORS = new HashMap<>();

			/**
			 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
			 */
			private static void init() {
				ARENA_ALREADY_EXISTS = getString("Arena_Already_Exists");
				GROUP_ALREADY_EXISTS = getString("Group_Already_Exists");
				NO_ARENA = getString("No_Arena");
				NO_GROUP = getString("No_Group");
				NOT_EDITING = getString("Not_Editing");
				ALREADY_EDITING = getString("Already_Editing");

				SOMEONE_ELSE_ALREADY_EDITING = getString("Arena_Already_Edited_By_Someone_Else");

				ALREADY_PLAYING = getString("Already_Playing");
				FULL_LOBBY = getString("Full_Lobby");
				NOT_PLAYING = getString("Not_Playing");
				NO_AVAILABLE_ARENA = getString("No_Available_Arena");
				KICKED_ARENA_MAINTENANCE = getString("Kicked_From_Maintenance");
				KICKED_FROM_STOPPING = getString("Kicked_From_Stopping");

				STATE_ERRORS.put(Arena.ArenaState.EDITING, getString("States.Editing"));
				STATE_ERRORS.put(Arena.ArenaState.WAITING, getString("States.Waiting"));
				STATE_ERRORS.put(Arena.ArenaState.STARTING, getString("States.Ingame"));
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
			setPathPrefix("Commands");

			ARENA_CREATED = getString("Arena_Created");
			GROUP_CREATED = getString("Group_Created");
			STARTED_EDITING = getString("Started_Editing");
			LEFT_EDITING = getString("Left_Editing");
			ARENA_DELETED = getString("Arena_Deleted");
			ARENA_STOPPED = getString("Arena_Stopped");
			SPECTATING_ARENA = getString("Spectating_Arena");
			CAN_SPECTATE_ARENA = getString("Can_Spectate_Arena");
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
			setPathPrefix("Arena.Lobby");

			JOIN = getString("Join_Message");
			LEAVE = getString("Leave_Message");
			MESSAGE_FORMAT = getString("Message_Format");

			COUNTDOWN = getString("Countdown.Message");
			TIMELEFT_RANGES = getColoredRanges("Countdown.Range_Colors");
			CANCEL_COUNTDOWN = getDisplay("Cancel_Countdown");

			LEAVE_WAITING = getString("Leave_Waiting");
			CANCEL_WAITING = getString("Cancel_Leaving");
		}
	}

	public static final class Ingame {

		public static final class Players {
			public static List<String> FIGHT_ANIMATION;

			public static String[] TABLIST_FORMAT;
			public static String[] SPECTATOR_TABLIST_FORMAT;
			public static String[] NAME_PREFIX_SUFFIX;
			public static String HEALTH_SUFFIX;

			public static String ACTION_BAR;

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
				setPathPrefix("Arena.Warmup");

				FIGHT_ANIMATION = getStringList("Fight_Title");

				setPathPrefix("Arena.Ingame.Players");

				TABLIST_FORMAT = StringUtils.split(Common.colorize(getString("Tablist_Format")), "|");
				SPECTATOR_TABLIST_FORMAT = StringUtils.split(Common.colorize(getString("Spectator_Tablist_Format")), "|");
				NAME_PREFIX_SUFFIX = StringUtils.split(Common.colorize(getString("Name_Format")), "|");
				HEALTH_SUFFIX = Common.colorize(getString("Health_Suffix"));

				TEAM_MESSAGE_FORMAT = getString("Team_Message_Format");
				SHOUT_MESSAGE_FORMAT = getString("Shout_Message_Format");
				SPECTATOR_MESSAGE_FORMAT = getString("Spectator_Message_Format");

				ACTION_BAR = getString("Action_Bar");

				RAMPAGE_ANIMATION = getStringList("Rampage.Rampage_Title");
				WANTED_HOLOGRAM_LORE = getStringList("Rampage.Wanted_Hologram_Lore");

				PLACE_OUTSIDE_ARENA = getString("Place_Outside_Arena");
				PLACE_PROTECTED_AREA = getString("Place_In_Protected_Area");

				BREAK_OUTSIDE_ARENA = getString("Break_Outside_Arena");
				BREAK_DEFAULT_BLOCK = getString("Break_Default_Block");
				BREAK_PROTECTED_AREA = getString("Destroy_Protected_Area");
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
				setPathPrefix("Arena.Ingame.Giant");

				GIANT_HEALTH_PROGRESS = getProgressDisplay("Health_Display");
				GIANT_ATTACKING_PROGRESS = getProgressDisplay("Attack_Progress");

				GIANT_ATTACK_NOTIFY = getDisplay("Attack_Notify");
				GIANT_KILLED = getDisplay("Killed");
				GIANT_KILLED_FOR_TEAM = getDisplay("Killed_For_Team");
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
				setPathPrefix("Arena.Ingame.Beast");

				DISPLAY_NAME = getString("Display_Name");
				BEAST_SPAWNED = getString("Beast_Spawned");
				BEAST_KILLED = getString("Beast_Killed");
				BEAST_KILL_MESSAGE_TARGET = getString("Show_Beast_Kill_Message_To");

				BEAST_ATTACKING_PROGRESS = getProgressDisplay("Attack_Progress");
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
				setPathPrefix("Arena.Ingame.Death");

				FINAL_KILL_SUFFIX = getString("Final_Kill");

				for (final ArenaDeathCause cause : ArenaDeathCause.values())
					DEATH_TYPES.put(cause, getString("Types." + cause.getPath()));

				GOT_GOLD = getString("Got_Gold");
				GOT_GOLD_AS_WANTED = getString("Got_Gold_As_Wanted");

				DEATH_COUNTER = getDisplay("Respawn_Counter");
				RESPAWN_ANIMATION = getStringList("Respawn_Title");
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
				setPathPrefix("Arena.Ingame.Spectator");

				START_FOLLOWING_DISPLAY = getDisplay("Start_Following");
				START_SPECTATING_DISPLAY = getDisplay("Start_Spectating");
				LEAVE_SPECTATING_DISPLAY = getDisplay("Leave_Spectating");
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
			setPathPrefix("Shop");

			HOLOGRAM_LORE = getStringList("Hologram_Lore");

			SUCCESSFUL_BUY = getString("Successful_Buy");
			SUCCESS_DELAY = getInteger("Success_Delay");

			TOO_EXPENSIVE = getString("Not_Enough_Gold");
			NOT_ENOUGH_DELAY = getInteger("Not_Enough_Delay");
		}
	}

	public static final class Scoreboard {
		public static SimpleDateFormat DATE_FORMAT;
		public static SimpleDateFormat TIME_FORMAT;
		public static SimpleDateFormat BEAST_TIME_FORMAT;

		public static String TITLE;
		public static List<String> TITLE_ANIMATION;

		public static final Map<Arena.ArenaState, List<String>> SCOREBOARD_LINES = new HashMap<>();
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
			setPathPrefix("Scoreboard");

			DATE_FORMAT = new SimpleDateFormat(getString("Date_Format"));
			TIME_FORMAT = new SimpleDateFormat(getString("Time_Format"));
			BEAST_TIME_FORMAT = new SimpleDateFormat(getString("Beast_Time_Format"));

			TITLE = getString("Title.Static");
			TITLE_ANIMATION = getStringList("Title.Animated");

			SCOREBOARD_LINES.put(Arena.ArenaState.WAITING, getStringList("Waiting"));
			SCOREBOARD_LINES.put(Arena.ArenaState.STARTING, getStringList("Starting"));
			SCOREBOARD_LINES.put(Arena.ArenaState.WARMUP, getStringList("Ingame"));
			SCOREBOARD_LINES.put(Arena.ArenaState.INGAME, getStringList("Ingame"));

			SPECTATOR_LINES = getStringList("Spectator");

			WARMUP_TIME_LEFT = getString("Warmup_Time_Left");
			INGAME_TIME_LEFT = getString("Ingame_Time_Left");

			TEAMS_TEMPLATE = getString("Teams.Template");
			YOU_MARKER = getString("Teams.You_Marker");

			ALIVE_GIANT_HEALTH = getString("Teams.Giant_Health.Alive");
			PLAYERS_LEFT = getString("Teams.Giant_Health.Players_Left");
			ELIMINATED_GIANT_HEALTH = getString("Teams.Giant_Health.Eliminated");

			BEAST_TIME_LEFT = getString("Next_Beast.Timer");
			BEAST_SPAWNED = getString("Next_Beast.When_Alive");

			SPECTATOR_HAS_TARGET = getString("Has_Target");
			SPECTATOR_NO_TARGET = getString("No_Target");
		}
	}

	/**
	 * @see org.mineacademy.fo.settings.SimpleLocalization#getConfigVersion()
	 */
	@Override
	protected int getConfigVersion() {
		return 1;
	}
}
