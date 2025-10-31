package me.lenjoy.skygiants.settings;

import org.mineacademy.fo.settings.YamlStaticConfig;

public final class Sounds extends YamlStaticConfig {
	public static String LOBBY_COUNTDOWN;
	public static String LOBBY_CANCEL_COUNTDOWN;

	public static String INGAME_BEAST_SPAWN;
	public static String INGAME_GIANT_ATTACK_NOTIFY;
	public static String INGAME_GIANT_JUMP;
	public static String INGAME_GIANT_FALL;
	public static String INGAME_TEAM_ELIMINATE;

	public static String INGAME_DEATH;
	public static String INGAME_KILL;

	public static String SHOP_BUY;
	public static String SHOP_TOO_EXPENSIVE;

	private static void init() {
		LOBBY_COUNTDOWN = getString("Arena.Lobby.Countdown");
		LOBBY_CANCEL_COUNTDOWN = getString("Arena.Lobby.CancelCountdown");

		INGAME_BEAST_SPAWN = getString("Arena.Ingame.Beast_Spawn");
		INGAME_GIANT_ATTACK_NOTIFY = getString("Arena.Ingame.GiantAttackNotify");
		INGAME_GIANT_JUMP = getString("Arena.Ingame.GiantJump");
		INGAME_GIANT_FALL = getString("Arena.Ingame.GiantFall");
		INGAME_TEAM_ELIMINATE = getString("Arena.Ingame.TeamEliminate");

		INGAME_DEATH = getString("Arena.Ingame.Death");
		INGAME_KILL = getString("Arena.Ingame.Kill");

		SHOP_BUY = getString("Shop.Buying");
		SHOP_TOO_EXPENSIVE = getString("Shop.NotEnoughGold");
	}

	@Override
	protected void onLoad() {
		loadConfiguration("sounds.yml");
	}
}
