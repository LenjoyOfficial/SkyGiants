package me.lenjoy.skygiants.comp.v1_16_R3;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaTeam;
import net.minecraft.server.v1_16_R3.Entity;
import net.minecraft.server.v1_16_R3.EntityTypes;
import net.minecraft.server.v1_16_R3.EntityVillager;
import net.minecraft.server.v1_16_R3.EnumMoveType;
import net.minecraft.server.v1_16_R3.Vec3D;
import net.minecraft.server.v1_16_R3.World;
import net.minecraft.server.v1_16_R3.WorldServer;
import org.bukkit.craftbukkit.v1_16_R3.CraftWorld;
import org.bukkit.entity.Villager;

public class ShopVillager extends EntityVillager {

	private ShopVillager(final World world) {
		super(EntityTypes.VILLAGER, world);
	}

	// Prevent from moving
	@Override
	public void move(final EnumMoveType enummovetype, final Vec3D vec3d) {
	}

	// Disable collision
	@Override
	public void collide(final Entity entity) {
	}

	public static ShopVillager spawnShop(final Arena arena, final ArenaTeam team) {
		final WorldServer world = ((CraftWorld) arena.getWorld()).getHandle();
		final ShopVillager villager = new ShopVillager(world);
		final Villager bukkit = (Villager) villager.getBukkitEntity();

		bukkit.setProfession(Villager.Profession.FARMER);
		SkyGiantsPlugin.getCompatibility().clearGoals(bukkit);
		SkyGiantsPlugin.getCompatibility().addLookGoal(bukkit);

		return villager;
	}
}
