package me.lenjoy.skygiants.command.arguments;

import org.bukkit.entity.Player;
import org.mineacademy.fo.command.SimpleSubCommand;
import org.mineacademy.fo.model.PacketScoreboard;

public final class TestArgument extends SimpleSubCommand {

	private PacketScoreboard scoreboard;

	public TestArgument() {
		super("test");

		setPermission("skygiants.admin");
	}

	@Override
	protected void onCommand() {
		checkConsole();
		final Player player = getPlayer();

		if (scoreboard != null) {
			scoreboard.stop();
			scoreboard = null;
			tell("&cCleared scoreboard!");

		} else {
			scoreboard = new PacketScoreboard(true);

			scoreboard.show(player);
			scoreboard.setTitle("&bTest");
			scoreboard.addRows("&aAlma", "&ekurvaanyád");
			scoreboard.updateScoreboards();

			tell("&aShowing scoreboard");
		}
	}
}
