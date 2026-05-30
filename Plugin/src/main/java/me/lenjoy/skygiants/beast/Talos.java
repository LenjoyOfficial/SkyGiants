package me.lenjoy.skygiants.beast;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.ArenaTeam;
import me.lenjoy.skygiants.util.Constants;
import org.bukkit.Location;
import org.bukkit.entity.Creature;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.IronGolem;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.util.Vector;
import org.mineacademy.fo.RandomUtil;
import org.mineacademy.fo.remain.CompMetadata;
import org.mineacademy.fo.remain.CompParticle;
import org.mineacademy.fo.remain.CompSound;

/**
 * An iron golem beast that throws up players and spawns TNTs
 */
final class Talos extends Beast<IronGolem> {
	Talos() {
		super("Talos", EntityType.IRON_GOLEM, "me.lenjoy.skygiants.comp.{version}.beast.EntityTalos");

		registerBeast(this);
	}

	/**
	 * @see me.lenjoy.skygiants.beast.Beast#onDeath(org.bukkit.entity.Creature, me.lenjoy.skygiants.model.ArenaTeam)
	 */
	@Override
	public void onDeath(final Creature entity, final ArenaTeam killer) {
		CompSound.ENTITY_IRON_GOLEM_DEATH.play(entity.getLocation());
	}

	/**
	 * @see me.lenjoy.skygiants.beast.Beast#attackPlayer(org.bukkit.entity.Creature, org.bukkit.entity.Player)
	 */
	@Override
	public void attackPlayer(final Creature entity, final Player player) {
		SkyGiantsPlugin.getCompatibility().swingGolemArms((IronGolem) entity);

		CompSound.ENTITY_IRON_GOLEM_ATTACK.play(entity.getLocation());

		player.setVelocity(new Vector(0, 0, 0));
		player.setVelocity(new Vector(0, 1, 0));
	}

	/**
	 * @see me.lenjoy.skygiants.beast.Beast#onSuperTick(org.bukkit.Location, org.bukkit.entity.Creature)
	 */
	@Override
	protected void onSuperTick(final Location start, final Creature entity) {
		for (int i = 0; i < 30; i++) {
			final Location location = start.clone().add(RandomUtil.nextBetweenDouble(-1.5, 1.5), 0, RandomUtil.nextBetweenDouble(-1.5, 1.5));

			CompParticle.VILLAGER_ANGRY.spawn(location, 0, 0, 0, 1, 0, 1, null);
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
		final TNTPrimed tnt = start.getWorld().spawn(start.clone().add(0, 2, 0), TNTPrimed.class);

		tnt.setFuseTicks(10);
		tnt.setVelocity(new Vector(0, 0, 0));
		CompMetadata.setTempMetadata(tnt, Constants.Metadata.BEAST_EXPLOSIVE_TAG, true);
	}
}
