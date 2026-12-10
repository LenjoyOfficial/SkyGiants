package me.lenjoy.skygiants.comp.v1_8_R3.beast;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.arena.Arena;
import net.minecraft.server.v1_8_R3.Entity;
import net.minecraft.server.v1_8_R3.EntitySpider;
import net.minecraft.server.v1_8_R3.World;
import org.bukkit.entity.Creature;

public final class EntityArachne extends EntitySpider {

	private boolean isInArena = false;

	public EntityArachne(final World world) {
		super(world);
	}

	private EntityArachne(final Arena arena, final World world) {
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

	@Override
	public void collide(final Entity entity) {
		if (!isInArena)
			super.collide(entity);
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
