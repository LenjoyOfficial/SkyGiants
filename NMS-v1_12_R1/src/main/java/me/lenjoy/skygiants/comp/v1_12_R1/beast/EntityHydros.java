package me.lenjoy.skygiants.comp.v1_12_R1.beast;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.arena.Arena;
import net.minecraft.server.v1_12_R1.EntityGuardianElder;
import net.minecraft.server.v1_12_R1.EnumMoveType;
import net.minecraft.server.v1_12_R1.SoundEffect;
import net.minecraft.server.v1_12_R1.World;
import org.bukkit.entity.Creature;

public final class EntityHydros extends EntityGuardianElder {

	private boolean isInArena = false;

	public EntityHydros(final World world) {
		super(world);
	}

	private EntityHydros(final Arena arena, final World world) {
		super(world);

		SkyGiantsPlugin.getCompatibility().clearGoals((Creature) getBukkitEntity());

		isInArena = true;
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

	// Disable guardian curse
	@Override
	protected void M() {
		if (!isInArena)
			super.M();
	}
}
