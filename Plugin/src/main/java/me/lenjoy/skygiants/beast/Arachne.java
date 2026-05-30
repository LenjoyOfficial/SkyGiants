package me.lenjoy.skygiants.beast;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.ArenaTeam;
import me.lenjoy.skygiants.util.ArenaUtil;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.Creature;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Spider;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionType;
import org.bukkit.util.Vector;
import org.mineacademy.fo.RandomUtil;
import org.mineacademy.fo.model.SimplePotionData;
import org.mineacademy.fo.remain.CompMaterial;
import org.mineacademy.fo.remain.CompParticle;
import org.mineacademy.fo.remain.CompSound;

/**
 * A spider beast that blinds the players and attacks with poison
 */
final class Arachne extends Beast<Spider> {

	private static final SimplePotionData POISON_EFFECT = new SimplePotionData(PotionType.POISON, true, false, true);

	Arachne() {
		super("Arachne", EntityType.SPIDER, "me.lenjoy.skygiants.comp.{version}.beast.EntityArachne");

		registerBeast(this);
	}

	/**
	 * @see me.lenjoy.skygiants.beast.Beast#onDeath(org.bukkit.entity.Creature, me.lenjoy.skygiants.model.ArenaTeam)
	 */
	@Override
	public void onDeath(final Creature entity, final ArenaTeam killer) {
		CompSound.ENTITY_SPIDER_DEATH.play(entity.getLocation());
	}

	/**
	 * @see me.lenjoy.skygiants.beast.Beast#attackPlayer(org.bukkit.entity.Creature, org.bukkit.entity.Player)
	 */
	@Override
	public void attackPlayer(final Creature entity, final Player player) {
		ArenaUtil.addBlindnessEffect(player);
		player.damage(3, entity);

		for (int i = 0; i < 40; i++) {
			final Location location = player.getLocation().clone().add(RandomUtil.nextBetweenDouble(-1, 1), RandomUtil.nextBetweenDouble(-0.5, 2), RandomUtil.nextBetweenDouble(-1, 1));

			CompParticle.REDSTONE.spawn(location, Color.RED, 1);
		}

		CompSound.ENTITY_SPIDER_AMBIENT.play(player);
	}

	/**
	 * @see me.lenjoy.skygiants.beast.Beast#onSuperTick(org.bukkit.Location, org.bukkit.entity.Creature)
	 */
	@Override
	protected void onSuperTick(final Location start, final Creature entity) {
		for (int i = 0; i < 30; i++) {
			final Location location = start.clone().add(RandomUtil.nextBetweenDouble(-1.5, 1.5), 0, RandomUtil.nextBetweenDouble(-1.5, 1.5));

			CompParticle.VILLAGER_HAPPY.spawn(location, 0D, 0D, 0D, 1D, 0, 1, null);
		}
	}

	/**
	 * @see me.lenjoy.skygiants.beast.Beast#getTickSound()
	 */
	@Override
	protected String getTickSound() {
		return "UI_BUTTON_CLICK 1 1.5";
	}

	/**
	 * @see me.lenjoy.skygiants.beast.Beast#onSuperEnd(org.bukkit.Location, org.bukkit.entity.Creature)
	 */
	@Override
	protected void onSuperEnd(final Location start, final Creature entity) {
		final Location loc = start.clone().add(0, 2, 0);
		final ItemStack poison = CompMaterial.SPLASH_POTION.toItem();

		POISON_EFFECT.apply(poison);

		final ThrownPotion item = SkyGiantsPlugin.getCompatibility().spawnThrownPotion(poison, loc);

		item.setVelocity(new Vector(0, 0, 0));
	}
}
