package me.lenjoy.skygiants.comp.v1_8_R3.beast;

import net.minecraft.server.v1_8_R3.Entity;
import net.minecraft.server.v1_8_R3.EntityCreeper;
import net.minecraft.server.v1_8_R3.World;
import org.bukkit.Location;
import org.bukkit.entity.Creeper;

public final class CentaurCreeper extends EntityCreeper {

	private CentaurCreeper(final World world) {
		super(world);
	}

	// Disable death loot
	@Override
	protected void dropDeathLoot(final boolean flag, final int i) {
	}

	// Prevent dropping experience on death
	@Override
	public int getExpReward() {
		return 0;
	}

	// Disable collision
	@Override
	protected void s(final Entity entity) {
	}

	// Disable collision
	@Override
	public void collide(final Entity entity) {
	}

	public static CentaurCreeper create(final World world, final Location location) {
		final CentaurCreeper creeper = new CentaurCreeper(world);
		final Creeper bukkit = (Creeper) creeper.getBukkitEntity();

		return creeper;
	}
}
