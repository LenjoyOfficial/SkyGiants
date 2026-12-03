package me.lenjoy.skygiants.util;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.mineacademy.fo.Common;

import lombok.experimental.UtilityClass;

public final class Constants {

	@UtilityClass
	public class Metadata {

		/**
		 * Stores the scoreboard title animation
		 */
		public final String SCOREBOARD_TITLE_ANIMATION_TAG = "TitleAnimation";

		// ------------------------------------------------------------
		// Ingame tags
		// ------------------------------------------------------------

		/**
		 * Indicates that a player wants to leave a lobby
		 */
		public final String ARENA_LEAVING_TAG = "ArenaLeaving";

		/**
		 * Given when a player attacks another
		 */
		public final String LAST_ATTACKER_TAG = "LastAttacker";

		/**
		 * Stores the last time the last attacker was set for a player
		 */
		public final String LAST_ATTACKER_SET_TAG = "LastAttackerSet";

		/**
		 * Stores the number of kills from respawn to death of a player
		 */
		public final String ONE_ROUND_KILLS = "OneRoundKills";

		/**
		 * Stores the 'WANTED' hologram of a wanted player
		 */
		public final String WANTED_HOLOGRAM = "_Wanted";

		/**
		 * Given to a team giant
		 */
		public final String ARENA_GIANT_TAG = "ArenaGiant";

		/**
		 * Indicates that a team giant has the attack notification on cooldown
		 */
		public final String NOTIFY_COUNTDOWN_TAG = "NotifyCountdown";

		/**
		 * Given to a team shop villager
		 */
		public final String ARENA_SHOP_TAG = "ArenaShop";

		/**
		 * Given to a spawned beast entity
		 */
		public final String ARENA_BEAST_TAG = "ArenaBeast";

		/**
		 * Given to the creeper spawned from a gold ore
		 */
		public final String EXPLOSIVE_TAG = "ArenaExplosive";

		/**
		 * Given to the TNT of Talos beast to prevent block damage
		 */
		public final String BEAST_EXPLOSIVE_TAG = "BeastExplosive";

		/**
		 * Given to the lightning struck by Raven beast to prevent block igniting
		 */
		public final String BEAST_LIGHTNING_TAG = "BeastLightning";

		/**
		 * Given to a player who is stunned by the Centaur beast
		 */
		public final String STUNNED_TAG = "Stunned";
	}

	@UtilityClass
	public class State {
		/**
		 * The data of a player before joining a game
		 */
		public final String BEFORE_JOIN = "beforeJoin";

		/**
		 * The inventory of a player before dying ingame
		 */
		public final String BEFORE_DEATH = "beforeDeath";

		/**
		 * The location of a player before starting to spectate someone ingame
		 */
		public final String BEFORE_SPECTATING = "beforeSpectating";
	}

	@UtilityClass
	public class Scoreboard {
		/**
		 * The identifier of the team that disables collision
		 */
		public final String COLLISION_TEAM_NAME = "SGTeam";

		/**
		 * The identifier of the tablist health objective
		 */
		public final String TAB_HEALTH_OBJECTIVE = "SGTabHealth";

		/**
		 * The identifier of the tablist health objective
		 */
		public final String BELOW_NAME_HEALTH_OBJECTIVE = "SGBNHealth";
	}

	public static class CompVersions {
		public static final Map<List<String>, String> NMS_VERSION_TO_PACKAGE = new HashMap<>();

		static {
			NMS_VERSION_TO_PACKAGE.put(Common.toList("1.21", "1.21.1", "1.21.2", "1.21.3"), "v1_21_R1");
			NMS_VERSION_TO_PACKAGE.put(Common.toList("1.21.4", "1.21.5", "1.21.6", "1.21.7"), "v1_21_R2");
			NMS_VERSION_TO_PACKAGE.put(Common.toList("1.21.8", "1.21.9", "1.21.10"), "v1_21_R3");
			NMS_VERSION_TO_PACKAGE.put(Common.toList("1.21.11"), "v1_21_R4");
			NMS_VERSION_TO_PACKAGE.put(Common.toList("26.1.2"), "v26_1");
			NMS_VERSION_TO_PACKAGE.put(Common.toList("26.2"), "v26_2");
			NMS_VERSION_TO_PACKAGE.put(Common.toList("26.3"), "v26_3");
		}
	}
}
