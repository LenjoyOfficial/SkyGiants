package me.lenjoy.skygiants.ore;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.mineacademy.fo.model.RangedRandomValue;
import org.mineacademy.fo.remain.CompMaterial;
import org.mineacademy.fo.remain.CompParticle;

/**
 * An emerald ore that gives experience levels and lapis lazuli for enchanting
 */
final class EmeraldOre extends Ore {
	/**
	 * The amount of levels a player can get
	 */
	private RangedRandomValue possibleLevels;

	private CompParticle particle;
	private String sound;

	EmeraldOre() {
		super("Emerald Ore");

		addMaterial(CompMaterial.EMERALD_ORE);
	}

	/**
	 * @see org.mineacademy.fo.settings.YamlConfig#onLoadFinish()
	 */
	@Override
	public void onLoadFinish() {
		super.onLoadFinish();

		possibleLevels = RangedRandomValue.parse(getString("PossibleLevels"));

		particle = CompParticle.valueOf(getString("Particle"));
		sound = getString("Sound");
	}

	/**
	 * @see me.lenjoy.skygiants.ore.Ore#onBreak(org.bukkit.entity.Player, org.bukkit.Location)
	 */
	@Override
	public void onBreak(final Player player, final Location location) {
		final int level = possibleLevels.getRandom();

		player.giveExpLevels(level);
		location.getWorld().dropItem(location, CompMaterial.LAPIS_LAZULI.toItem(level));

		particle.spawn(location, 0.5, 0.5, 0.5, 1, 20, 1, null);

		SkyGiantsPlugin.getCompatibility().playSound(null, location, sound);
	}

	/**
	 * @see Ore#getInitialMaterial()
	 */
	@Override
	public CompMaterial getInitialMaterial() {
		return CompMaterial.EMERALD_ORE;
	}
}
