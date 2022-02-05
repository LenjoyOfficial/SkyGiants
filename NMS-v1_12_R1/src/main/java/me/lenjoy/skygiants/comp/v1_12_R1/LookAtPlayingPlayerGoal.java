package me.lenjoy.skygiants.comp.v1_12_R1;

import me.lenjoy.skygiants.model.Arena;
import me.lenjoy.skygiants.model.ArenaJoinMode;
import me.lenjoy.skygiants.model.ArenaPlayer;
import net.minecraft.server.v1_12_R1.EntityInsentient;
import net.minecraft.server.v1_12_R1.EntityPlayer;
import net.minecraft.server.v1_12_R1.PathfinderGoalLookAtPlayer;
import org.bukkit.entity.Player;

public final class LookAtPlayingPlayerGoal extends PathfinderGoalLookAtPlayer {


	public LookAtPlayingPlayerGoal(final EntityInsentient entity) {
		super(entity, EntityPlayer.class, 5, 0.8F);
	}

	/**
	 * Don't look at the selected player if they're spectating or currently dead
	 *
	 * @return
	 */
	@Override
	public boolean a() {
		final boolean canUse = super.a();

		if (canUse) {
			final Player lookAt = (Player) this.b.getBukkitEntity();
			final ArenaPlayer cache = ArenaPlayer.getCache(lookAt);
			final Arena arena = cache.getArena();

			return !(arena != null && (cache.getMode() == ArenaJoinMode.SPECTATING || cache.getIngameStats().isDead()));
		}

		return false;
	}
}
