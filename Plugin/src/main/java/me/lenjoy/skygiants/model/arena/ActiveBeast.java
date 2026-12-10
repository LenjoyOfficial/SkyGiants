package me.lenjoy.skygiants.model.arena;

import javax.annotation.Nullable;

import me.lenjoy.skygiants.beast.Beast;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.mineacademy.fo.Common;

import lombok.Getter;
import lombok.Setter;

public class ActiveBeast {

	private final Arena arena;

	@Getter
	private final Beast<?> beast;
	@Getter
	private final Creature entity;

	@Setter
	private @Nullable BukkitTask superAttackTask = null;

	public ActiveBeast(final Arena arena, final Beast<?> beast, final Creature entity) {
		this.arena = arena;
		this.beast = beast;
		this.entity = entity;
	}

	/**
	 * Does a super attack to the nearest player
	 *
	 * @param player
	 */
	public final void superAttack(final Player player) {
		cancelSuperAttack();
		superAttackTask = beast.createSuperAttack(arena, player.getLocation());
	}

	public final void cancelSuperAttack() {
		if (superAttackTask != null) {
			superAttackTask.cancel();
			superAttackTask = null;
		}
	}

	public void onRemove(final ArenaTeam killer) {
		// Only handle custom deaths if the killer team != null
		if (killer != null)
			try {
				beast.onDeath(entity, killer);

			} catch (final Throwable t) {
				Common.error(t, "Error while trying to remove beast " + beast.getName() + " from arena " + arena.getName());
			}

		if (superAttackTask != null) {
			superAttackTask.cancel();
			superAttackTask = null;
		}

		entity.remove();
	}
}
