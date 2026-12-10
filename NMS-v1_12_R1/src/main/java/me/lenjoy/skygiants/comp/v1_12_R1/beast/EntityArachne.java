package me.lenjoy.skygiants.comp.v1_12_R1.beast;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.arena.Arena;
import net.minecraft.server.v1_12_R1.EntitySpider;
import net.minecraft.server.v1_12_R1.EnumMoveType;
import net.minecraft.server.v1_12_R1.SoundEffect;
import net.minecraft.server.v1_12_R1.World;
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
	public void n() {
		if (!isInArena)
			super.n();
	}

	@Override
	public void move(final EnumMoveType enummovetype, final double d0, final double d1, final double d2) {
		if (!isInArena)
			super.move(enummovetype, d0, d1, d2);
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
