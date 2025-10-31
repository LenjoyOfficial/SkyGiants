package me.lenjoy.skygiants.settings;

import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.model.SimpleTime;
import org.mineacademy.fo.settings.SimpleSettings;
import org.mineacademy.fo.settings.YamlStaticConfig;

public final class Settings extends SimpleSettings {

	public static Boolean PREFIX_GLOBAL_MESSAGES;

	/**
	 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
	 */
	private static void init() {
		PREFIX_GLOBAL_MESSAGES = getBoolean("Arena.Add_Prefix_To_Global_Messages");
	}

	public static final class Lobby {
		public static Boolean INSTANT_LEAVE_WITH_ITEM;
		public static ItemCreator WAITING_TOOL;

		public static Integer COUNTDOWN_SECONDS;
		public static Integer FULL_LOBBY_COUNTDOWN;
		public static Boolean REMOVE_WAITING_LOBBY;

		/**
		 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
		 */
		private static void init() {
			setPathPrefix("Arena.Waiting");

			INSTANT_LEAVE_WITH_ITEM = getBoolean("Instant_Leave_With_Item");
			WAITING_TOOL = getItemCreator("Waiting_Leave_Item");

			setPathPrefix("Arena.Starting");

			COUNTDOWN_SECONDS = getInteger("Countdown_Seconds");
			FULL_LOBBY_COUNTDOWN = getInteger("Full_Lobby_Countdown");
			REMOVE_WAITING_LOBBY = getBoolean("Remove_Waiting_Lobby_On_Start");
		}
	}

	public static final class Ingame {
		public static Boolean BLINDNESS_EFFECT;
		public static Boolean ELIMINATE_TEAM_INSTANTLY;

		public static Boolean CAN_DESTROY_MAP;
		public static Boolean CAN_DESTROY_ORES_IN_CENTER;
		public static Boolean AUTO_INGITE_TNT;

		public static Boolean ANIMATE_TITLE_INGAME;

		public static SimpleTime STORE_ATTACKER_TIME;

		/**
		 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
		 */
		private static void init() {
			setPathPrefix("Arena.Ingame");

			BLINDNESS_EFFECT = getBoolean("Blindness_Effect");
			ELIMINATE_TEAM_INSTANTLY = getBoolean("Eliminate_Giants_Team_Instantly");

			CAN_DESTROY_MAP = getBoolean("Can_Destroy_Map");
			CAN_DESTROY_ORES_IN_CENTER = getBoolean("Can_Destroy_Ores_In_Center");
			AUTO_INGITE_TNT = getBoolean("Auto_Ignite_TNT");

			ANIMATE_TITLE_INGAME = getBoolean("Animate_Scoreboard_Title_Ingame");

			STORE_ATTACKER_TIME = getTime("Store_Attacker_Of_Player_For");
		}

		public static final class Potions {
			public static Boolean HIDE_INVIS_PLAYER_ARMOR;
			public static Boolean SHOW_HIT_INVIS_ONLY_TO_TEAM;

			public static Boolean IGNORE_POTION_SPLASH_DISTANCE;
			public static Boolean GIVE_SPLASHED_POTION_TO_ENEMY;

			/**
			 * Load the values -- this method is called automatically by reflection in the {@link org.mineacademy.fo.settings.YamlStaticConfig} class!
			 */
			private static void init() {
				setPathPrefix("Arena.Ingame.Potions");

				HIDE_INVIS_PLAYER_ARMOR = getBoolean("Hide_Invisible_Player_Armor");
				SHOW_HIT_INVIS_ONLY_TO_TEAM = getBoolean("Show_Hit_Invisible_Player_Only_To_Team");

				IGNORE_POTION_SPLASH_DISTANCE = getBoolean("Ignore_Potion_Splash_Distance");
				GIVE_SPLASHED_POTION_TO_ENEMY = getBoolean("Give_Splashed_Potion_To_Enemy");
			}
		}

		public static final class Rampage {
			public static Boolean ENABLED;
			public static Integer KILLS_TO_GET_WANTED;

			/**
			 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
			 */
			private static void init() {
				setPathPrefix("Arena.Ingame.Rampage");

				ENABLED = getBoolean("Enabled");
				KILLS_TO_GET_WANTED = getInteger("Kills_To_Get_Wanted");
			}
		}

		public static final class Death {
			public static Boolean STEAL_VICTIM_GOLD;

			public static Integer DEFAULT_RESPAWN_TIME;
			public static Integer INCREASE_RESPAWN_TIME_BY;

			/**
			 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
			 */
			private static void init() {
				setPathPrefix("Arena.Ingame.Death");

				STEAL_VICTIM_GOLD = getBoolean("Steal_Killed_Player_Gold");

				DEFAULT_RESPAWN_TIME = getInteger("Default_Respawn_Time");
				INCREASE_RESPAWN_TIME_BY = getInteger("Increase_Respawn_Time_By");
			}
		}
	}

	public static final class Shop {
		public static Boolean REMOVE_SHOP_ON_ELIMINATE;
		public static Boolean RETURN_AFTER_RESETTING;
		public static Boolean SEPARATE_CATEGORY_LIST;
		public static Boolean REMEMBER_LAST_CATEGORY;

		/**
		 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
		 */
		private static void init() {
			setPathPrefix("Shop");

			REMOVE_SHOP_ON_ELIMINATE = getBoolean("Remove_Shop_From_Eliminated_Team");
			RETURN_AFTER_RESETTING = getBoolean("Return_After_Resetting");
			SEPARATE_CATEGORY_LIST = getBoolean("Separate_Category_List");
			REMEMBER_LAST_CATEGORY = !SEPARATE_CATEGORY_LIST && getBoolean("Remember_Last_Viewed_Category");
		}
	}

	public static final class Spectator {
		public static Boolean FOLLOW_TARGET;
		public static Integer STOP_FOLLOWING_DISTANCE;
		public static Boolean SPECTATOR_MODE_ENABLED;

		public static ItemCreator PLAYER_VIEWER;
		public static ItemCreator OPTIONS;
		public static ItemCreator LEAVE_GAME;

		/**
		 * Load the values -- this method is called automatically by reflection in the {@link YamlStaticConfig} class!
		 */
		private static void init() {
			setPathPrefix("Arena.Ingame.Spectator");

			FOLLOW_TARGET = getBoolean("Follow_Target");
			STOP_FOLLOWING_DISTANCE = getInteger("Stop_Following_Distance");
			SPECTATOR_MODE_ENABLED = getBoolean("Enable_Spectator_Mode");

			setPathPrefix("Spectator_Items");

			PLAYER_VIEWER = getItemCreator("Player_Viewer");
			OPTIONS = getItemCreator("Settings");
			LEAVE_GAME = getItemCreator("Leave");
		}
	}

	/**
	 * @see org.mineacademy.fo.settings.SimpleSettings#getConfigVersion()
	 */
	@Override
	protected int getConfigVersion() {
		return 1;
	}
}
