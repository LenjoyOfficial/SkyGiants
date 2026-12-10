package me.lenjoy.skygiants.comp.v1_18_R2;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaTeam;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.v1_18_R2.CraftWorld;
import org.bukkit.entity.Giant;

public final class SkyGiant extends net.minecraft.world.entity.monster.Giant {

	private SkyGiant(final Level world) {
		super(EntityType.GIANT, world);
	}

	// Disable movement
	@Override
	public void move(final MoverType movementType, final Vec3 movement) {
		super.move(movementType, movement);
	}

	public static SkyGiant createGiant(final Arena arena, final ArenaTeam team) {
		final Level world = ((CraftWorld) arena.getWorld()).getHandle();
		final SkyGiant giant = new SkyGiant(world);
		final Giant bukkit = (Giant) giant.getBukkitEntity();

		SkyGiantsPlugin.getCompatibility().clearGoals(bukkit);
		SkyGiantsPlugin.getCompatibility().addLookGoal(bukkit);

		return giant;
	}
}
