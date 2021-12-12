package me.lenjoy.skygiants.command.arguments;

import org.bukkit.entity.Player;
import org.mineacademy.fo.command.SimpleSubCommand;

public final class TestArgument extends SimpleSubCommand {

	public TestArgument() {
		super("test");

		setPermission("skygiants.admin");
	}

	@Override
	protected void onCommand() {
		checkConsole();
		final Player player = getPlayer();

		/*player.teleport(player.getLocation().add(0, 10, 0));
		player.setAllowFlight(true);

		Common.runTimer(1, new BukkitRunnable() {
			@Override
			public void run() {
				if (!player.getAllowFlight()) {
					cancel();
					return;
				}

				tell("fly");
				player.setFlying(true);
			}
		});

		Common.runLater(30, () -> player.setAllowFlight(false));*/
		

	}
}
