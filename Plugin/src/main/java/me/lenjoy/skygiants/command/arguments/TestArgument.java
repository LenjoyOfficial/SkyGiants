package me.lenjoy.skygiants.command.arguments;

import java.lang.reflect.Constructor;

import org.bukkit.entity.Player;
import org.mineacademy.fo.MinecraftVersion;
import org.mineacademy.fo.ReflectionUtil;
import org.mineacademy.fo.command.SimpleSubCommand;
import org.mineacademy.fo.model.PacketScoreboard;
import org.mineacademy.fo.remain.CompAttribute;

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

		final Class<?> nmsEntity = ReflectionUtil.getNMSClass("EntityLiving", "net.minecraft.world.entity.Entity");
		final Class<?> packetClass = ReflectionUtil.getNMSClass("PacketPlayOutSpawnEntityLiving",
				"net.minecraft.network.protocol.game.PacketPlayOutSpawnEntity" + (MinecraftVersion.atLeast(MinecraftVersion.V.v1_19) ? "" : "Living"));
		Constructor<?> spawnPacket = null;

		try {
			spawnPacket = packetClass.getDeclaredConstructor(nmsEntity);
			spawnPacket.setAccessible(true);

		} catch (final Exception e) {
			final Class<?> serverEntity = ReflectionUtil.lookupClass("net.minecraft.server.level.ServerEntity");
			spawnPacket = ReflectionUtil.getConstructor(packetClass, nmsEntity, serverEntity);
		}

		tell(spawnPacket + "");
		CompAttribute.MAX_HEALTH.set(player, 30);
		org.bukkit.Bukkit.unloadWorld("Evergreen", false);
		/*if (scoreboard != null) {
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
		}*/
	}
}
