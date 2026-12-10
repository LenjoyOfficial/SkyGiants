package me.lenjoy.skygiants.comp.v1_12_R1;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaTeam;
import net.minecraft.server.v1_12_R1.Entity;
import net.minecraft.server.v1_12_R1.EntityGiantZombie;
import net.minecraft.server.v1_12_R1.World;
import net.minecraft.server.v1_12_R1.WorldServer;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.entity.Giant;

public final class SkyGiant extends EntityGiantZombie {

	private SkyGiant(final World world) {
		super(world);
	}

	// Disable collision check
	@Override
	protected void cB() {
	}

	// Disable collision
	@Override
	public void collide(final Entity entity) {
	}

	// Disable setting velocity by this method
	@Override
	public void f(final double d0, final double d1, final double d2) {
	}

	public static SkyGiant createGiant(final Arena arena, final ArenaTeam team) {
		final WorldServer world = ((CraftWorld) arena.getWorld()).getHandle();
		final SkyGiant giant = new SkyGiant(world);
		final Giant bukkit = (Giant) giant.getBukkitEntity();

		SkyGiantsPlugin.getCompatibility().clearGoals(bukkit);
		SkyGiantsPlugin.getCompatibility().addLookGoal(bukkit);

		return giant;
	}
}
