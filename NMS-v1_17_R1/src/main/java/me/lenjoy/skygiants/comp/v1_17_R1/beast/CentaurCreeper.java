package me.lenjoy.skygiants.comp.v1_17_R1.beast;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.bukkit.Location;
import org.bukkit.entity.Creeper;

public class CentaurCreeper extends net.minecraft.world.entity.monster.Creeper {

	public CentaurCreeper(final Level world) {
		super(EntityType.CREEPER, world);
	}

	// Disable death loot
	@Override
	protected void dropCustomDeathLoot(final DamageSource damagesource, final int i, final boolean flag) {
	}

	// Prevent dropping experience on death
	@Override
	public int getExpReward() {
		return 0;
	}

	// Disable collision
	@Override
	protected void doPush(final Entity entity) {
	}

	// Disable collision
	@Override
	public void push(final Entity entity) {
	}

	public static CentaurCreeper create(final Level world, final Location location) {
		final CentaurCreeper creeper = new CentaurCreeper(world);
		final Creeper bukkit = (Creeper) creeper.getBukkitEntity();

		return creeper;
	}
}
