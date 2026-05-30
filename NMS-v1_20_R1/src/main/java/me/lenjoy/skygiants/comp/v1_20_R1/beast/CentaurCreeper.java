package me.lenjoy.skygiants.comp.v1_20_R1.beast;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.bukkit.Location;
import org.bukkit.entity.Creeper;

public final class CentaurCreeper extends net.minecraft.world.entity.monster.Creeper {

	public CentaurCreeper(final Level world) {
		super(EntityType.CREEPER, world);
	}

	// Disable death loot
	@Override
	protected void dropCustomDeathLoot(final DamageSource source, final int lootingMultiplier, final boolean allowDrops) {
	}

	// Prevent dropping experience on death
	@Override
	public int getExpReward() {
		return 0;
	}

	public static CentaurCreeper create(final Level world, final Location location) {
		final CentaurCreeper creeper = new CentaurCreeper(world);
		final Creeper bukkit = (Creeper) creeper.getBukkitEntity();

		return creeper;
	}
}
