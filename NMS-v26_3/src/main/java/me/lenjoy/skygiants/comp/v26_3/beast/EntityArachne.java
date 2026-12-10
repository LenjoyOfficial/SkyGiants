package me.lenjoy.skygiants.comp.v26_3.beast;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.arena.Arena;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.bukkit.entity.Creature;

public final class EntityArachne extends Spider {

	private boolean isInArena = false;

	public EntityArachne(final Level world) {
		super(EntityTypes.SPIDER, world);
	}

	private EntityArachne(final Arena arena, final Level world) {
		super(EntityTypes.SPIDER, world);

		isInArena = true;
		SkyGiantsPlugin.getCompatibility().clearGoals((Creature) getBukkitEntity());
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
	public SoundEvent getAmbientSound() {
		return isInArena ? null : super.getAmbientSound();
	}

	// Disable death sound
	@Override
	public SoundEvent getDeathSound() {
		return isInArena ? null : super.getDeathSound();
	}
}
