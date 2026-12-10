package me.lenjoy.skygiants.comp.v1_21_R2;

import me.lenjoy.skygiants.model.ArenaJoinMode;
import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaPlayer;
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
			final Arena arena = SGPlayer.getArena(lookAt);
			if (arena == null)
				return false;

			final ArenaPlayer ingameData = arena.getIngameData(lookAt);

			return !(arena != null && (ingameData.getMode() == ArenaJoinMode.SPECTATING || ingameData.isDead()));
		}

		return false;
	}
}
