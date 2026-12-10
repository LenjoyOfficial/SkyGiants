package me.lenjoy.skygiants.comp.v1_21_R2.beast;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.arena.Arena;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.bukkit.entity.Creature;

public final class EntityHydros extends ElderGuardian {

	private boolean isInArena = false;

	public EntityHydros(final Level world) {
		super(EntityType.ELDER_GUARDIAN, world);
	}

	private EntityHydros(final Arena arena, final Level world) {
		super(EntityType.ELDER_GUARDIAN, world);

		SkyGiantsPlugin.getCompatibility().clearGoals((Creature) getBukkitEntity());

		isInArena = true;
	}

	// Disable AI movement
	@Override
	public void aiStep() {
		if (!isInArena)
			super.aiStep();
	}

	@Override
	public void move(final MoverType movementType, final Vec3 movement) {
		if (!isInArena)
			super.move(movementType, movement);
	}

	// Disable ambient sound
	@Override
	protected SoundEvent getAmbientSound() {
		return isInArena ? null : super.getAmbientSound();
	}

	// Disable death sound
	@Override
	public SoundEvent getDeathSound() {
		return isInArena ? null : super.getDeathSound();
	}

	// Disable guardian curse
	@Override
	protected void customServerAiStep(final ServerLevel level) {
		if (!isInArena)
			super.customServerAiStep(level);
	}
}
