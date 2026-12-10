package me.lenjoy.skygiants.comp.v1_8_R3;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaTeam;
import net.minecraft.server.v1_8_R3.DamageSource;
import net.minecraft.server.v1_8_R3.Entity;
import net.minecraft.server.v1_8_R3.EntityVillager;
import net.minecraft.server.v1_8_R3.World;
import net.minecraft.server.v1_8_R3.WorldServer;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.entity.Villager;

public final class ShopVillager extends EntityVillager {

	private ShopVillager(final World world) {
		super(world);
	}

	// Prevent from moving
	@Override
	public void move(final double d0, final double d1, final double d2) {
	}

	// Disable collision check
	@Override
	protected void bL() {
	}

	// Disable collision
	@Override
	public void collide(final Entity entity) {
	}

	// Disable damage
	@Override
	public boolean damageEntity(final DamageSource damagesource, final float f) {
		return false;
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
