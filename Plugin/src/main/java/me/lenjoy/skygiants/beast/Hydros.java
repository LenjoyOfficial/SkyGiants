package me.lenjoy.skygiants.beast;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.Arena;
import me.lenjoy.skygiants.model.ArenaPlayer;
import me.lenjoy.skygiants.model.ArenaTeam;
import org.bukkit.Location;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Guardian;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.mineacademy.fo.RandomUtil;
import org.mineacademy.fo.ReflectionUtil;
import org.mineacademy.fo.remain.CompParticle;
import org.mineacademy.fo.remain.CompSound;

/**
 * An elder guardian beast that attacks with lasers and launches up players
 */
final class Hydros extends Beast<Guardian> {

	private static final boolean HAS_ELDER_GUARDIAN = ReflectionUtil.isClassAvailable("org.bukkit.entity.ElderGuardian");

	Hydros() {
		super("Hydros", HAS_ELDER_GUARDIAN ? EntityType.ELDER_GUARDIAN : EntityType.GUARDIAN, "me.lenjoy.skygiants.comp.{version}.beast.EntityHydros");

		registerBeast(this);
	}

	/**
	 * @see me.lenjoy.skygiants.beast.Beast#onDeath(org.bukkit.entity.Creature, me.lenjoy.skygiants.model.ArenaTeam)
	 */
	@Override
	public void onDeath(final Creature entity, final ArenaTeam killer) {
		SkyGiantsPlugin.getCompatibility().playSound(null, entity.getLocation(), "ENTITY_GUARDIAN_DEATH");
	}

	/**
	 * @see me.lenjoy.skygiants.beast.Beast#attackPlayer(org.bukkit.entity.Creature, org.bukkit.entity.Player)
	 */
	@Override
	public void attackPlayer(final Creature entity, final Player player) {
		final Guardian guardian = (Guardian) entity;
		final Arena arena = ArenaPlayer.getArena(player);

		guardian.setTarget(player);
		SkyGiantsPlugin.getCompatibility().setLaser(guardian, true);

		new BukkitRunnable() {
			int timer = 0;

			@Override
			public void run() {
				player.damage(2, entity);

				if (timer == 2 || entity.isDead() || !arena.getAlivePlayers().contains(player)) {
					guardian.setTarget(null);
					SkyGiantsPlugin.getCompatibility().setLaser(guardian, false);

					cancel();
					return;
				}

				timer++;
			}
		}.runTaskTimer(SkyGiantsPlugin.getInstance(), 2, 10);
	}

	/**
	 * @see me.lenjoy.skygiants.beast.Beast#onSuperTick(org.bukkit.Location, org.bukkit.entity.Creature)
	 */
	@Override
	protected void onSuperTick(final Location start, final Creature entity) {
		for (int i = 0; i < 30; i++) {
			final Location location = start.clone().add(RandomUtil.nextBetweenDouble(-1.5, 1.5), 0, RandomUtil.nextBetweenDouble(-1.5, 1.5));

			CompParticle.CLOUD.spawn(location, 0, 0, 0, 1, 0, 1, null);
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
		for (final Entity nearby : start.getWorld().getNearbyEntities(start, 1.5, 2, 1.5))
			if (nearby instanceof Player)
				nearby.setVelocity(new Vector(0, 1.7, 0));

		CompSound.ENTITY_GENERIC_SPLASH.play(start);
	}
}
