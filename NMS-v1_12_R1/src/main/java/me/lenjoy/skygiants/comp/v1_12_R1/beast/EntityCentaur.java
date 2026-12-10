package me.lenjoy.skygiants.comp.v1_12_R1.beast;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.arena.Arena;
import net.minecraft.server.v1_12_R1.DamageSource;
import net.minecraft.server.v1_12_R1.Entity;
import net.minecraft.server.v1_12_R1.EntityHorse;
import net.minecraft.server.v1_12_R1.EntityHuman;
import net.minecraft.server.v1_12_R1.EnumMoveType;
import net.minecraft.server.v1_12_R1.SoundEffect;
import net.minecraft.server.v1_12_R1.SoundEffects;
import net.minecraft.server.v1_12_R1.World;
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
	public void n() {
		if (!isInArena)
			super.n();
	}

	@Override
	public void move(final EnumMoveType enummovetype, final double d0, final double d1, final double d2) {
		if (!isInArena)
			super.move(enummovetype, d0, d1, d2);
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
	protected SoundEffect d(final DamageSource damageSource) {
		return SoundEffects.cM;
	}

	// Disable ambient sound
	@Override
	protected SoundEffect F() {
		return isInArena ? null : super.F();
	}

	// Disable death sound
	@Override
	protected SoundEffect cf() {
		return isInArena ? null : super.cf();
	}
}
