package me.lenjoy.skygiants.ore;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.mineacademy.fo.RandomUtil;
import org.mineacademy.fo.model.SimpleSound;
import org.mineacademy.fo.remain.CompAttribute;
import org.mineacademy.fo.remain.CompMaterial;
import org.mineacademy.fo.remain.CompParticle;
import org.mineacademy.fo.remain.Remain;

/**
 * A redstone ore that either adds or removes maximum health from the player
 */
// TODO dont let players have 0 max health
final class RedstoneOre extends Ore {
	/**
	 * The amount to add to the player's max health
	 */
	private int addAmount;

	private CompParticle addParticle;
	private SimpleSound addSound;

	/**
	 * The amount to remove from the player's max health
	 */
	private int removeAmount;

	private CompParticle removeParticle;
	private SimpleSound removeSound;

	RedstoneOre() {
		super("Redstone Ore");

		addMaterial(CompMaterial.REDSTONE_ORE);
	}

	/**
	 * @see org.mineacademy.fo.settings.YamlConfig#onLoadFinish()
	 */
	@Override
	public void onLoadFinish() {
		super.onLoadFinish();

		addAmount = getInteger("AddHealth.Amount");
		addParticle = CompParticle.valueOf(getString("AddHealth.Particle"));
		addSound = getSound("AddHealth.Sound");

		removeAmount = getInteger("RemoveHealth.Amount");
		removeParticle = CompParticle.valueOf(getString("RemoveHealth.Particle"));
		removeSound = getSound("RemoveHealth.Sound");
	}

	/**
	 * @see me.lenjoy.skygiants.ore.Ore#onBreak(org.bukkit.entity.Player, org.bukkit.Location)
	 */
	@Override
	public void onBreak(final Player player, final Location location) {
		final boolean addHealth = RandomUtil.nextBoolean();
		final double oldMaxHealth = Remain.getMaxHealth(player);

		CompAttribute.GENERIC_MAX_HEALTH.set(player, addHealth ? oldMaxHealth + addAmount : oldMaxHealth - removeAmount);

		if (Remain.getHealth(player) == oldMaxHealth)
			player.setHealth(Remain.getMaxHealth(player));

		if (addHealth) {
			addSound.play(location);
			addParticle.spawn(location, 0.5, 0.5, 0.5, 1, 15, 1, null);

		} else if (oldMaxHealth > removeAmount) {
			removeSound.play(location);
			removeParticle.spawn(location, 0.5, 0.5, 0.5, 1, 15, 1, null);
		}
	}

	/**
	 * @see Ore#getInitialMaterial()
	 */
	@Override
	public CompMaterial getInitialMaterial() {
		return CompMaterial.REDSTONE_ORE;
	}
}
