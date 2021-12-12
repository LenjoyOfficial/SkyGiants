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
			pathPrefix("Arena.Waiting");

			INSTANT_LEAVE_WITH_ITEM = getBoolean("InstantLeaveWithItem");
			WAITING_TOOL = getItemCreator("WaitingLeaveItem");

			pathPrefix("Arena.Starting");

			COUNTDOWN_SECONDS = getInteger("CountdownSeconds");
			FULL_LOBBY_COUNTDOWN = getInteger("FullLobbyCountdown");
			REMOVE_WAITING_LOBBY = getBoolean("RemoveWaitingLobbyOnStart");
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
			pathPrefix("Arena.Ingame");

			BLINDNESS_EFFECT = getBoolean("BlindnessEffect");
			ELIMINATE_TEAM_INSTANTLY = getBoolean("EliminateGiantsTeamInstantly");

			CAN_DESTROY_MAP = getBoolean("CanDestroyMap");
			CAN_DESTROY_ORES_IN_CENTER = getBoolean("CanDestroyOresInCenter");
			AUTO_INGITE_TNT = getBoolean("AutoIgniteTNT");

			ANIMATE_TITLE_INGAME = getBoolean("AnimateScoreboardTitlesIngame");

			STORE_ATTACKER_TIME = getTime("StoreAttackerOfPlayerFor");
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
				pathPrefix("Arena.Ingame.Potions");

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
				pathPrefix("Arena.Ingame.Rampage");

				ENABLED = getBoolean("Enabled");
				KILLS_TO_GET_WANTED = getInteger("KillsToGetWanted");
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
				pathPrefix("Arena.Ingame.Death");

				STEAL_VICTIM_GOLD = getBoolean("StealKilledPlayerGold");

				DEFAULT_RESPAWN_TIME = getInteger("DefaultRespawnTime");
				INCREASE_RESPAWN_TIME_BY = getInteger("IncreaseRespawnTimeBy");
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
			pathPrefix("Shop");

			REMOVE_SHOP_ON_ELIMINATE = getBoolean("RemoveShopFromEliminatedTeam");
			RETURN_AFTER_RESETTING = getBoolean("ReturnAfterResetting");
			SEPARATE_CATEGORY_LIST = getBoolean("SeparateCategoryList");
			REMEMBER_LAST_CATEGORY = !SEPARATE_CATEGORY_LIST && getBoolean("RememberLastViewedCategory");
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
			pathPrefix("Arena.Ingame.Spectator");

			FOLLOW_TARGET = getBoolean("FollowTarget");
			STOP_FOLLOWING_DISTANCE = getInteger("StopFollowingDistance");
			SPECTATOR_MODE_ENABLED = getBoolean("EnableSpectatorMode");

			pathPrefix("SpectatorItems");

			PLAYER_VIEWER = getItemCreator("PlayerViewer");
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

	/**
	 * @see org.mineacademy.fo.settings.YamlStaticConfig#saveComments()
	 */
	@Override
	protected boolean saveComments() {
		return true;
	}
}
