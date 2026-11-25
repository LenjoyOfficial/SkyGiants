package me.lenjoy.skygiants.beast;

import me.lenjoy.skygiants.model.Arena;
import me.lenjoy.skygiants.model.ArenaRegistry;
import me.lenjoy.skygiants.model.ArenaTeam;
import me.lenjoy.skygiants.util.Constants;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Creature;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LightningStrike;
import org.bukkit.entity.Player;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.entity.Witch;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionType;
import org.bukkit.util.Vector;
import org.mineacademy.fo.MinecraftVersion;
import org.mineacademy.fo.RandomUtil;
import org.mineacademy.fo.ReflectionUtil;
import org.mineacademy.fo.model.SimplePotionData;
import org.mineacademy.fo.remain.CompMaterial;
import org.mineacademy.fo.remain.CompMetadata;
import org.mineacademy.fo.remain.CompParticle;
import org.mineacademy.fo.remain.NmsEntity;

/**
 * A witch beast which throws potions and strikes lightnings as the super attack
 */
final class Raven extends Beast<Witch> {
	/**
	 * The potion types for the witch to choose from
	 */
	private static final PotionType[] TYPES = {ReflectionUtil.lookupLegacyEnum(PotionType.class, "HARM", "INSTANT_DAMAGE", "HARMING"), PotionType.WEAKNESS, PotionType.SLOWNESS, PotionType.POISON};

	Raven() {
		super("Raven", EntityType.WITCH, "me.lenjoy.skygiants.comp.{version}.beast.EntityRaven");

		registerBeast(this);
	}

	/**
	 * @see me.lenjoy.skygiants.beast.Beast#onDeath(org.bukkit.entity.Creature, me.lenjoy.skygiants.model.ArenaTeam)
	 */
	@Override
	public void onDeath(final Creature entity, final ArenaTeam killer) {
		if (MinecraftVersion.atLeast(MinecraftVersion.V.v1_9))
			entity.getWorld().playSound(entity.getLocation(), Sound.ENTITY_WITCH_DEATH, 1, 1);
	}

	/**
	 * @see me.lenjoy.skygiants.beast.Beast#attackPlayer(org.bukkit.entity.Creature, org.bukkit.entity.Player)
	 */
	@Override
	public void attackPlayer(final Creature entity, final Player player) {
		final Vector vector = player.getLocation().subtract(entity.getLocation()).toVector().multiply(0.05);
		final ItemStack item = CompMaterial.SPLASH_POTION.toItem();

		vector.setY(0.5);
		new SimplePotionData(RandomUtil.nextItem(TYPES), true, false, false).apply(item);

		//final ThrownPotion potion = SkyGiantsPlugin.getCompatibility().spawnThrownPotion(item, entity.getLocation().add(0, 2.5, 0));
		final NmsEntity nmsPotion = new NmsEntity(entity.getLocation().add(0, 2.5, 0), ThrownPotion.class);

		((ThrownPotion) nmsPotion.getBukkitEntity()).setItem(item);
		nmsPotion.addEntity(CreatureSpawnEvent.SpawnReason.CUSTOM);
		nmsPotion.getBukkitEntity().setVelocity(vector);
	}

	/**
	 * @see me.lenjoy.skygiants.beast.Beast#onSuperTick(org.bukkit.Location, org.bukkit.entity.Creature)
	 */
	@Override
	protected void onSuperTick(final Location start, final Creature entity) {
		for (int i = 0; i < 50; i++)
			CompParticle.SMOKE_NORMAL.spawn(start.clone().add(RandomUtil.nextBetweenDouble(-1.5, 1.5), 0, RandomUtil.nextBetweenDouble(-1.5, 1.5)),
					0, 0.1, 0, 1, 0, 1, null);
	}

	/**
	 * @see me.lenjoy.skygiants.beast.Beast#getTickSound()
	 */
	@Override
	protected String getTickSound() {
		return "BLOCK_FIRE_EXTINGUISH";
	}

	/**
	 * @see me.lenjoy.skygiants.beast.Beast#onSuperEnd(org.bukkit.Location, org.bukkit.entity.Creature)
	 */
	@Override
	protected void onSuperEnd(final Location start, final Creature entity) {
		for (int i = 0; i < 3; i++) {
			final LightningStrike strike = start.getWorld().strikeLightningEffect(start);

			CompMetadata.setTempMetadata(strike, Constants.Metadata.BEAST_LIGHTNING_TAG);

			if (MinecraftVersion.atLeast(MinecraftVersion.V.v1_9))
				start.getWorld().playSound(entity.getLocation().clone().add(RandomUtil.nextBetweenDouble(-5, 5), 0, RandomUtil.nextBetweenDouble(-5, 5)),
						Sound.ENTITY_WITCH_AMBIENT, 10, 1);
		}

		final Arena arena = ArenaRegistry.findArena(start);
		if (arena != null)
			for (final Player player : arena.getAlivePlayers())
				if (player.getLocation().distanceSquared(start) <= 9) { // 3-block radius like vanilla
					arena.storeAttacker(player, entity);
					player.damage(15, entity); // or 15 / loop per strike to match 3 bolts
				}
	}
}
