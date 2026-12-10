package me.lenjoy.skygiants.comp.v1_19_R3;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaTeam;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.v1_19_R3.CraftWorld;
import org.bukkit.entity.Villager;

public final class ShopVillager extends net.minecraft.world.entity.npc.Villager {

	public ShopVillager(final Level world) {
		super(EntityType.VILLAGER, world);
	}

	// Disable movement
	@Override
	public void move(final MoverType movementType, final Vec3 movement) {
	}

	public static ShopVillager createShop(final Arena arena, final ArenaTeam team) {
		final Level world = ((CraftWorld) arena.getWorld()).getHandle();
		final ShopVillager villager = new ShopVillager(world);
		final Villager bukkit = (Villager) villager.getBukkitEntity();

		bukkit.setProfession(Villager.Profession.FARMER);
		SkyGiantsPlugin.getCompatibility().clearGoals(bukkit);
		SkyGiantsPlugin.getCompatibility().addLookGoal(bukkit);

		return villager;
	}
}
