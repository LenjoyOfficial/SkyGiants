package me.lenjoy.skygiants.command;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaPlayer;
import me.lenjoy.skygiants.model.arena.ArenaTeam;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.mineacademy.fo.RandomUtil;
import org.mineacademy.fo.annotation.AutoRegister;
import org.mineacademy.fo.command.SimpleCommand;
import org.mineacademy.fo.remain.CompParticle;
import org.mineacademy.fo.remain.CompSound;

@AutoRegister
public final class RecallCommand extends SimpleCommand {

	public RecallCommand() {
		super("recall");

		setPermission(null);
		setDescription("Teleports the player to its team base.");
	}

	@Override
	protected void onCommand() {
		checkConsole();

		final Player player = getPlayer();
		final Arena arena = SGPlayer.getArena(player);
		if (arena == null)
			return;

		final ArenaPlayer ingameData = arena.getIngameData(player);
		final ArenaTeam team = ingameData.getAssignedTeam();
		if (team == null)
			return;

		arena.getBroadcaster().tell(player, false,
				"<framed>YELLOW::<center>&b&lYour recall has been started!" +
						"\n<center>&6Stand still for 5 seconds to teleport back to your base.");

		new BukkitRunnable() {
			private final Location startLocation = player.getLocation();
			private int timer = 20;

			@Override
			public void run() {
				if (timer == 0) {
					player.teleport(RandomUtil.nextItem(arena.getSettings().getTeamSpawns(team.getTeam())));

					cancel();
					return;
				}

				if (!player.getLocation().equals(startLocation)) {
					arena.getBroadcaster().tell(player, true,
							"&c&lYou moved so we cancelled your recall!");

					cancel();
					return;
				}

				for (int i = 0; i < 15; i++) {
					final Location particleLoc = startLocation.clone().add(RandomUtil.nextBetweenDouble(-1, 1), 2, RandomUtil.nextBetweenDouble(-1, 1));

					CompParticle.CLOUD.spawn(particleLoc, 0, -0.5, 0, 1, 0, 0, null);
				}

				CompSound.BLOCK_NOTE_BLOCK_BASS.play(player, 1, 0.5F);

				timer--;
			}
		}.runTaskTimer(SkyGiantsPlugin.getInstance(), 0, 5);
	}
}
