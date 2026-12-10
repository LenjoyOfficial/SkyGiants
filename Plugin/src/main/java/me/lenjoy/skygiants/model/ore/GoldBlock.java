package me.lenjoy.skygiants.model.ore;

import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.model.arena.ArenaPlayer;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.RandomUtil;
import org.mineacademy.fo.model.RangedValue;
import org.mineacademy.fo.model.SimpleSound;
import org.mineacademy.fo.remain.CompMaterial;
import org.mineacademy.fo.remain.CompParticle;

/**
 * A gold block that gives currency to the players
 */
final class GoldBlock extends Ore {
	/**
	 * The amount of gold a player can get
	 */
	private RangedValue possibleGold;

	/**
	 * The message for when a player mines this block
	 */
	private String message;

	private CompParticle particle;
	private SimpleSound sound;

	GoldBlock() {
		super("Gold_Block");

		addMaterial(CompMaterial.GOLD_BLOCK);
	}

	/**
	 * @see Ore#onLoadOre()
	 */
	@Override
	public void onLoadOre() {
		possibleGold = RangedValue.parse(getString("Gold_Amount"));
		message = getString("Message");

		particle = CompParticle.valueOf(getString("Particle"));
		sound = getSound("Sound");
	}

	/**
	 * @see Ore#onBreak(org.bukkit.entity.Player, org.bukkit.Location)
	 */
	@Override
	public void onBreak(final Player player, final Location location) {
		final ArenaPlayer ingameData = SGPlayer.getIngameData(player);
		if (ingameData == null)
			return;

		final int gold = possibleGold.getRandomInt();
		final String message = this.message.replace("{gold}", String.valueOf(gold));

		ingameData.addGameGold(gold);
		Common.tell(player, message);

		for (int i = 0; i < 20; i++) {
			// Shoot the particles away at a random direction
			final double x = RandomUtil.nextBetweenDouble(-1, 1), y = RandomUtil.nextBetweenDouble(-1, 1), z = RandomUtil.nextBetweenDouble(-1, 1);

			particle.spawn(location, x, y, z, 1, 0, 1, null);
		}

		sound.play(location);
	}

	/**
	 * @see Ore#getInitialMaterial()
	 */
	@Override
	public CompMaterial getInitialMaterial() {
		return CompMaterial.GOLD_BLOCK;
	}
}
