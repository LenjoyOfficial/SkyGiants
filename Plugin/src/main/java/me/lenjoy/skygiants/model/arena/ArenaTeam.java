package me.lenjoy.skygiants.model.arena;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import javax.annotation.Nullable;

import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.model.SGTeam;
import me.lenjoy.skygiants.model.arena.hologram.ShopHologram;
import me.lenjoy.skygiants.util.Constants;
import org.bukkit.entity.Giant;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.potion.PotionEffect;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.region.Region;
import org.mineacademy.fo.remain.CompAttribute;
import org.mineacademy.fo.remain.CompMetadata;
import org.mineacademy.fo.remain.CompProperty;
import org.mineacademy.fo.remain.Remain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
public class ArenaTeam {

	private final SGTeam team;

	private final List<UUID> players = new ArrayList<>();
	private boolean isEliminated = false;

	private @Nullable Villager shopVillager;
	private @Nullable Region shopRegion;
	private @Nullable ShopHologram shopHologram;

	private @Nullable Giant giant;
	private @Nullable Region giantRegion;

	private int beastKills = 0;
	private @Nullable PotionEffect beastReward = null;

	public void increaseBeastKills() {
		this.beastKills++;
	}

	/**
	 * Adds the player to this team, checking if they are playing an arena
	 *
	 * @param player
	 * @param ingameData
	 */
	public void assignTo(final Player player, final ArenaPlayer ingameData) {
		final SGPlayer cache = SGPlayer.getCache(player);
		Valid.checkBoolean(cache.getArena() != null, "Player " + player.getName() + " is not playing any arena");

		ingameData.setArenaTeam(this);
		players.add(player.getUniqueId());
	}

	/**
	 * Called when a shop entity is spawned for an arena
	 *
	 * @param arena
	 * @return
	 */
	public void onShopSpawn(final LivingEntity shopEntity, final Arena arena) {
		CompAttribute.MOVEMENT_SPEED.set(shopEntity, 0);
		CompAttribute.KNOCKBACK_RESISTANCE.set(shopEntity, 1);
		CompProperty.SILENT.apply(shopEntity, true);
		shopEntity.setRemoveWhenFarAway(false);

		CompMetadata.setTempMetadata(shopEntity, Constants.Metadata.ARENA_SHOP_TAG, arena.getName());
	}

	/**
	 * Prepares this team's giant for the arena
	 *
	 * @param arena
	 * @return
	 */
	public void onGiantSpawn(final Giant giant, final Arena arena) {
		final int giantHealth = arena.getGroup().getGiantHealth();

		CompAttribute.MAX_HEALTH.set(giant, giantHealth);
		CompAttribute.MOVEMENT_SPEED.set(giant, 0);
		CompAttribute.KNOCKBACK_RESISTANCE.set(giant, 1);
		giant.setRemoveWhenFarAway(false);
		giant.setHealth(giantHealth);

		CompMetadata.setTempMetadata(giant, Constants.Metadata.ARENA_GIANT_TAG, arena.getName());
	}

	public List<Player> getPlayers() {
		return Common.convert(players, Remain::getPlayerByUUID);
	}

	public void removePlayer(final Player player) {
		players.remove(player.getUniqueId());
	}

	@Override
	public boolean equals(final Object obj) {
		if (this == obj)
			return true;
		if (obj == null || getClass() != obj.getClass())
			return false;
		final ArenaTeam that = (ArenaTeam) obj;
		return Objects.equals(team, that.team);
	}
}
