package me.lenjoy.skygiants.command.arguments;

import java.lang.reflect.Method;
import java.util.function.Consumer;

import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.ReflectionUtil;
import org.mineacademy.fo.command.SimpleSubCommand;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.model.PacketScoreboard;
import org.mineacademy.fo.remain.CompMaterial;
import org.mineacademy.fo.remain.Remain;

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

		try {
			final Class<?> nmsEntity = Remain.getNMSClass("Entity", "net.minecraft.world.entity.Entity");
			final Class<?> craftWorld = Remain.getOBCClass("CraftRegionAccessor");
			final Method addEntity = ReflectionUtil.getMethod(craftWorld, "addEntity", nmsEntity, CreatureSpawnEvent.SpawnReason.class, Consumer.class, boolean.class);
		} catch (final Exception e) {
			Common.error(e, "Failed to get NMS classes for testing");
		}

		player.getInventory().addItem(ItemCreator.of(CompMaterial.ENCHANTED_BOOK).enchant(Enchantment.SHARPNESS, 3).make());

		/*final ArenaPlayer cache = ArenaPlayer.getCache(player);
		final Arena arena = cache.getArena();
		if (arena == null)
			return;

		final int gamesPlayed = 100;
		final int kills1 = 0;
		final int finalKills1 = 0;
		final int deaths1 = 20;
		final int gold1 = 100;
		final int giantDamage1 = 0;
		final int beastDamage1 = 0;

		times(gamesPlayed, () -> cache.getStatistics().increaseGamesPlayed());
		times(kills1, () -> cache.increaseKills(false, false));
		times(finalKills1, () -> cache.increaseKills(true, false));
		times(deaths1, () -> cache.increaseDeaths());
		cache.getIngameStats().setGold(gold1);
		cache.addGiantDamage(giantDamage1);
		cache.addBeastDamage(beastDamage1);
		arena.endGame(false);*/

		/*tell(craftWorld + ", " + addEntity);
		tell(ArenaRegistry.getArenas().size() + " arenas loaded");
		tell("Held item: " + SerializeUtil.serialize(SerializeUtil.Mode.JSON, player.getInventory().getItemInMainHand()).toString());
		PlayerUtil.addItems(player.getInventory(), ItemCreator.of(CompMaterial.STONE_SWORD).make());*/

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

	private void times(final int i, final Runnable runnable) {
		for (int j = 0; j < i; j++)
			runnable.run();
	}
}
