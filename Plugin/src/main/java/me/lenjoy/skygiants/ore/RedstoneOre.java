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
		super("Redstone_Ore");

		addMaterial(CompMaterial.REDSTONE_ORE);
	}

	/**
	 * @see Ore#onLoadOre()
	 */
	@Override
	public void onLoadOre() {
		addAmount = getInteger("Add_Health.Amount");
		addParticle = CompParticle.valueOf(getString("Add_Health.Particle"));
		addSound = getSound("Add_Health.Sound");

		removeAmount = getInteger("Remove_Health.Amount");
		removeParticle = CompParticle.valueOf(getString("Remove_Health.Particle"));
		removeSound = getSound("Remove_Health.Sound");
	}

	/**
	 * @see me.lenjoy.skygiants.ore.Ore#onBreak(org.bukkit.entity.Player, org.bukkit.Location)
	 */
	@Override
	public void onBreak(final Player player, final Location location) {
		final boolean addHealth = RandomUtil.nextBoolean();
		final double oldMaxHealth = Remain.getMaxHealth(player);

		if (Remain.getHealth(player) == oldMaxHealth)
			player.setHealth(Remain.getMaxHealth(player));

		if (addHealth) {
			CompAttribute.GENERIC_MAX_HEALTH.set(player, oldMaxHealth + addAmount);

			addSound.play(location);
			addParticle.spawn(location, 0.5, 0.5, 0.5, 1, 15, 1, null);

		} else if (oldMaxHealth > removeAmount) {
			CompAttribute.GENERIC_MAX_HEALTH.set(player, oldMaxHealth - removeAmount);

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
