package me.lenjoy.skygiants.comp.v1_16_R3.beast;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.arena.Arena;
import net.minecraft.server.v1_16_R3.Entity;
import net.minecraft.server.v1_16_R3.EntityGuardianElder;
import net.minecraft.server.v1_16_R3.EntityTypes;
import net.minecraft.server.v1_16_R3.EnumMoveType;
import net.minecraft.server.v1_16_R3.SoundEffect;
import net.minecraft.server.v1_16_R3.Vec3D;
import net.minecraft.server.v1_16_R3.World;
import org.bukkit.entity.Creature;

public class EntityHydros extends EntityGuardianElder {

	private boolean isInArena = false;

	public EntityHydros(final World world) {
		super(EntityTypes.ELDER_GUARDIAN, world);
	}

	private EntityHydros(final Arena arena, final World world) {
		super(EntityTypes.ELDER_GUARDIAN, world);

		SkyGiantsPlugin.getCompatibility().clearGoals((Creature) getBukkitEntity());

		isInArena = true;
	}

	// Disable AI movement
	@Override
	public void movementTick() {
		if (!isInArena)
			super.movementTick();
	}

	@Override
	public void move(final EnumMoveType enummovetype, final Vec3D vec3d) {
		if (!isInArena)
			super.move(enummovetype, vec3d);
	}

	// Disable collision
	@Override
	public void collide(final Entity entity) {
		if (!isInArena)
			super.collide(entity);
	}

	// Disable ambient sound
	@Override
	protected SoundEffect getSoundAmbient() {
		return isInArena ? null : super.getSoundAmbient();
	}

	// Disable death sound
	@Override
	protected SoundEffect getSoundDeath() {
		return isInArena ? null : super.getSoundDeath();
	}

	// Disable guardian curse
	@Override
	protected void mobTick() {
		if (!isInArena)
			super.mobTick();
	}
}
