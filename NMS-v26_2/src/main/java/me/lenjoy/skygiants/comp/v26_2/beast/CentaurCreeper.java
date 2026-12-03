package me.lenjoy.skygiants.comp.v26_2.beast;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.Level;
import org.bukkit.Location;
import org.bukkit.entity.Creeper;

public final class CentaurCreeper extends net.minecraft.world.entity.monster.Creeper {

	public CentaurCreeper(final Level world) {
		super(EntityTypes.CREEPER, world);
	}

	// Disable death loot
	@Override
	protected void dropCustomDeathLoot(final ServerLevel world, final DamageSource source, final boolean causedByPlayer) {
	}

	// Prevent dropping experience on death
	@Override
	protected int getBaseExperienceReward(final ServerLevel level) {
		return 0;
	}

	public static CentaurCreeper create(final Level world, final Location location) {
		final CentaurCreeper creeper = new CentaurCreeper(world);
		final Creeper bukkit = (Creeper) creeper.getBukkitEntity();

		return creeper;
	}
}
