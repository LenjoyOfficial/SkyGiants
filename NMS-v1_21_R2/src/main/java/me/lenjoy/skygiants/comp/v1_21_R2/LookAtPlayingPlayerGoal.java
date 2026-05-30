package me.lenjoy.skygiants.comp.v1_21_R2;

import me.lenjoy.skygiants.model.Arena;
import me.lenjoy.skygiants.model.ArenaJoinMode;
import me.lenjoy.skygiants.model.ArenaPlayer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import org.bukkit.entity.Player;

public final class LookAtPlayingPlayerGoal extends LookAtPlayerGoal {

	public LookAtPlayingPlayerGoal(final Mob entity) {
		super(entity, ServerPlayer.class, 5, 0.8F);
	}

	/**
	 * Don't look at the selected player if they're spectating or currently dead
	 *
	 * @return
	 */
	@Override
	public boolean canUse() {
		final boolean canUse = super.canUse();

		if (canUse) {
			final Player lookAt = (Player) this.lookAt.getBukkitEntity();
			final ArenaPlayer cache = ArenaPlayer.getCache(lookAt);
			final Arena arena = cache.getArena();

			return !(arena != null && (cache.getMode() == ArenaJoinMode.SPECTATING || cache.getIngameStats().isDead()));
		}

		return false;
	}
}
