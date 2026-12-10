package me.lenjoy.skygiants.comp.v1_8_R3.beast;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.arena.Arena;
import net.minecraft.server.v1_8_R3.Entity;
import net.minecraft.server.v1_8_R3.EntityHorse;
import net.minecraft.server.v1_8_R3.EntityHuman;
import net.minecraft.server.v1_8_R3.World;
import org.bukkit.entity.Creature;

public final class EntityCentaur extends EntityHorse {

	private boolean isInArena = false;

	public EntityCentaur(final World world) {
		super(world);
	}

	private EntityCentaur(final Arena arena, final World world) {
		super(world);

		isInArena = true;
		SkyGiantsPlugin.getCompatibility().clearGoals((Creature) getBukkitEntity());
	}

	// Disable AI movement
	@Override
	public void m() {
		if (!isInArena)
			super.m();
	}

	@Override
	public void move(final double d0, final double d1, final double d2) {
		if (!isInArena)
			super.move(d0, d1, d2);
	}

	// Disable taming
	@Override
	public boolean a(final EntityHuman entityhuman) {
		return true;
	}



	// Disable collision
	@Override
	public void collide(final Entity entity) {
		if (!isInArena)
			super.collide(entity);
	}

	// Getting the hit sound also makes the horse stand up sometimes
	@Override
	protected String bo() {
		return "mob.horse.hit";
	}

	// Disable ambient sound
	@Override
	protected String z() {
		return isInArena ? null : super.z();
	}

	// Disable death sound
	@Override
	protected String bp() {
		return isInArena ? null : super.bp();
	}
}
