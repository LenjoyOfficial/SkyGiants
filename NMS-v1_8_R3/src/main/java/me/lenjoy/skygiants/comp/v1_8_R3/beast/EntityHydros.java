package me.lenjoy.skygiants.comp.v1_8_R3.beast;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.arena.Arena;
import net.minecraft.server.v1_8_R3.Entity;
import net.minecraft.server.v1_8_R3.EntityGuardian;
import net.minecraft.server.v1_8_R3.World;
import org.bukkit.entity.Creature;

public final class EntityHydros extends EntityGuardian {

	private boolean isInArena = false;

	public EntityHydros(final World world) {
		super(world);
	}

	private EntityHydros(final Arena arena, final World world) {
		super(world);

		SkyGiantsPlugin.getCompatibility().clearGoals((Creature) getBukkitEntity());

		isInArena = true;
		setElder(true);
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
			super.m();
	}

	@Override
	public void collide(final Entity entity) {
		if (!isInArena)
			super.collide(entity);
	}

	// Use guardian hit sound
	@Override
	protected String bo() {
		return "mob.guardian.hit";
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

	// Disable guardian curse
	@Override
	protected void E() {
		if (!isInArena)
			super.E();
	}
}
