package me.lenjoy.skygiants.comp.v1_17_R1.beast;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.Arena;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.bukkit.entity.Creature;

public class EntityCentaur extends Horse {

	private boolean isInArena = false;

	public EntityCentaur(final Level world) {
		super(EntityType.HORSE, world);
	}

	private EntityCentaur(final Arena arena, final Level world) {
		super(EntityType.HORSE, world);

		isInArena = true;
		SkyGiantsPlugin.getCompatibility().clearGoals((Creature) getBukkitEntity());
	}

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

	@Override
	public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
		return isInArena ? InteractionResult.SUCCESS : super.mobInteract(player, hand);
	}

	@Override
	public InteractionResult fedFood(final Player player, final ItemStack stack) {
		return isInArena ? InteractionResult.SUCCESS : super.fedFood(player, stack);
	}

	// Getting the hit sound also makes the horse stand up sometimes
	@Override
	protected SoundEvent getHurtSound(final DamageSource var0) {
		return SoundEvents.HORSE_HURT;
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
