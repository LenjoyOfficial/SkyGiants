package me.lenjoy.skygiants.comp.v1_16_R3.beast;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.arena.Arena;
import net.minecraft.server.v1_16_R3.DamageSource;
import net.minecraft.server.v1_16_R3.Entity;
import net.minecraft.server.v1_16_R3.EntityHorse;
import net.minecraft.server.v1_16_R3.EntityHuman;
import net.minecraft.server.v1_16_R3.EntityTypes;
import net.minecraft.server.v1_16_R3.EnumHand;
import net.minecraft.server.v1_16_R3.EnumInteractionResult;
import net.minecraft.server.v1_16_R3.EnumMoveType;
import net.minecraft.server.v1_16_R3.ItemStack;
import net.minecraft.server.v1_16_R3.SoundEffect;
import net.minecraft.server.v1_16_R3.SoundEffects;
import net.minecraft.server.v1_16_R3.Vec3D;
import net.minecraft.server.v1_16_R3.World;
import org.bukkit.entity.Creature;

public class EntityCentaur extends EntityHorse {

	private boolean isInArena = false;

	public EntityCentaur(final World world) {
		super(EntityTypes.HORSE, world);
	}

	private EntityCentaur(final Arena arena, final World world) {
		super(EntityTypes.HORSE, world);

		isInArena = true;
		SkyGiantsPlugin.getCompatibility().clearGoals((Creature) getBukkitEntity());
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

	// Disable taming
	@Override
	public EnumInteractionResult b(final EntityHuman var0, final EnumHand var1) {
		return isInArena ? EnumInteractionResult.SUCCESS : super.b(var0, var1);
	}

	// Disable taming
	@Override
	public EnumInteractionResult b(final EntityHuman entityhuman, final ItemStack itemstack) {
		return isInArena ? EnumInteractionResult.SUCCESS : super.b(entityhuman, itemstack);
	}

	// Getting the hit sound also makes the horse stand up sometimes
	@Override
	protected SoundEffect getSoundHurt(final DamageSource var0) {
		return SoundEffects.ENTITY_HORSE_HURT;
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
}
