package me.lenjoy.skygiants.comp.v1_16_R3;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaTeam;
import net.minecraft.server.v1_16_R3.Entity;
import net.minecraft.server.v1_16_R3.EntityGiantZombie;
import net.minecraft.server.v1_16_R3.EntityTypes;
import net.minecraft.server.v1_16_R3.World;
import net.minecraft.server.v1_16_R3.WorldServer;
import org.bukkit.craftbukkit.v1_16_R3.CraftWorld;
import org.bukkit.entity.Giant;

public class SkyGiant extends EntityGiantZombie {

	private SkyGiant(final World world) {
		super(EntityTypes.GIANT, world);
	}

	// Disable collision
	@Override
	public void collide(final Entity entity) {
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
