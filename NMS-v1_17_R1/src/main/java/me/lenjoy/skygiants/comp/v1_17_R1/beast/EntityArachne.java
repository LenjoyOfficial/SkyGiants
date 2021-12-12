package me.lenjoy.skygiants.comp.v1_17_R1.beast;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.Arena;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.bukkit.entity.Creature;

public class EntityArachne extends Spider {

	private boolean isInArena = false;

	public EntityArachne(final Level world) {
		super(EntityType.SPIDER, world);
	}

	private EntityArachne(final Arena arena, final Level world) {
		super(EntityType.SPIDER, world);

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

	// Disable collision
	@Override
	public void push(final Entity entity) {
		if (!isInArena)
			super.push(entity);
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
}
