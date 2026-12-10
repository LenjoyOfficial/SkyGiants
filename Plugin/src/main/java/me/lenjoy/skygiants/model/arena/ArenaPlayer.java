package me.lenjoy.skygiants.model.arena;

import java.util.Objects;
import java.util.UUID;

import javax.annotation.Nullable;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.ArenaJoinMode;
import me.lenjoy.skygiants.model.PlayerState;
import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.model.arena.hologram.WantedHologram;
import me.lenjoy.skygiants.settings.Messages;
import me.lenjoy.skygiants.settings.Settings;
import me.lenjoy.skygiants.shop.ShopManager;
import me.lenjoy.skygiants.util.Constants;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.MathUtil;
import org.mineacademy.fo.collection.StrictSet;
import org.mineacademy.fo.model.Replacer;
import org.mineacademy.fo.remain.Remain;

import lombok.Getter;
import lombok.Setter;

@Getter
public class ArenaPlayer {

	private final SGPlayer player;

	/**
	 * The mode in which the player joined the arena
	 */
	@Setter
	private ArenaJoinMode mode;

	/**
	 * The team this player is assigned to
	 */
	@Setter
	private ArenaTeam arenaTeam = null;

	/**
	 * The shop manager storing last viewed category
	 */
	private final ShopManager shopManager;

	@Setter
	private @Nullable BukkitTask scoreboardTitleAnimation = null;

	/**
	 * The players that are invisible and this player cannot see
	 */
	private final StrictSet<UUID> hiddenPlayers = new StrictSet<>();

	/**
	 * The player's gold
	 */
	@Setter
	private int gold = 0;

	private int kills = 0;
	private int finalKills = 0;
	private int wantedKills = 0;
	private int deaths = 0;

	private int giantDamage = 0;
	private int beastDamage = 0;

	/**
	 * Is the player currently respawning?
	 */
	@Setter
	private boolean isDead = false;

	/**
	 * The amount of how much longer the player needs to wait before respawning
	 */
	private int bonusRespawnTime = 0;

	/**
	 * The player this player is following as spectator
	 */
	private UUID spectatorTarget;

	@Setter
	private int oneRoundKills = 0;
	@Setter
	private @Nullable WantedHologram wantedHologram;
	@Setter
	private boolean isStunned = false;

	public ArenaPlayer(final SGPlayer player) {
		this.player = player;
		this.shopManager = new ShopManager(player);
	}

	// -----------------------------------------------------------------------------------
	// Invisibility
	// -----------------------------------------------------------------------------------

	/**
	 * Checks if the given player has invisibility and if this player can see their armor
	 *
	 * @param other
	 * @return
	 */
	public boolean canSeeArmor(final ArenaPlayer other) {
		if (!Settings.Ingame.Potions.HIDE_INVIS_PLAYER_ARMOR || !Objects.equals(player.getArena(), other.getPlayer().getArena()))
			return true;

		return !hiddenPlayers.contains(other.getPlayer().getUuid());
	}

	/**
	 * Hides the given player's armor from this player only
	 *
	 * @param other
	 */
	public void hideArmor(final ArenaPlayer other) {
		if (!Settings.Ingame.Potions.HIDE_INVIS_PLAYER_ARMOR || !canSeeArmor(other))
			return;

		final Player otherPlayer = other.getPlayer().getPlayer();
		SkyGiantsPlugin.getCompatibility().updateInvisibility(player.getPlayer(), otherPlayer, false);

		hiddenPlayers.add(otherPlayer.getUniqueId());
	}

	/**
	 * Shows the given player's armor to this player only
	 *
	 * @param other
	 */
	public void showArmor(final ArenaPlayer other) {
		if (!Settings.Ingame.Potions.HIDE_INVIS_PLAYER_ARMOR || canSeeArmor(other))
			return;

		final Player otherPlayer = other.getPlayer().getPlayer();
		SkyGiantsPlugin.getCompatibility().updateInvisibility(player.getPlayer(), otherPlayer, true);

		hiddenPlayers.remove(otherPlayer.getUniqueId());
	}

	// -------------------------------------------------------------------------------
	// Spectating
	// -------------------------------------------------------------------------------

	/**
	 * Makes the player spectate the given target in spectator mode
	 *
	 * @param target
	 */
	public void spectatePlayer(final Player target) {
		if (mode != ArenaJoinMode.SPECTATING)
			return;

		final Player real = this.player.getPlayer();

		player.storeLastState(Constants.State.BEFORE_SPECTATING, new PlayerState(real));
		Messages.Ingame.Spectator.START_SPECTATING_DISPLAY.show(real, message -> Replacer.replaceArray(message, "player", target.getName()));

		real.setGameMode(GameMode.SPECTATOR);
		// Teleport because if player starts spectating from big distance, they won't actually "enter" the target's body
		real.teleport(target.getLocation());
		real.setSpectatorTarget(target);

		/*if (HookManager.isProtocolLibLoaded()) {
			final PacketContainer packet = new PacketContainer(PacketType.Play.Server.CAMERA);

			packet.getIntegers().write(0, target.getEntityId());
			HookManager.sendPacket(player, packet);
		}*/

		spectatorTarget = target.getUniqueId();
	}

	/**
	 * Teleports the player back after they stopped spectating
	 */
	public void resetSpectating() {
		if (mode != ArenaJoinMode.SPECTATING)
			return;

		final Player real = player.getPlayer();
		final Player target = Remain.getPlayerByUUID(spectatorTarget);

		Messages.Ingame.Spectator.LEAVE_SPECTATING_DISPLAY.show(real, message -> Replacer.replaceArray(message, "player", target.getName()));

		/*if (HookManager.isProtocolLibLoaded()) {
			final PacketContainer packet = new PacketContainer(PacketType.Play.Server.CAMERA);

			packet.getIntegers().write(0, player.getEntityId());
			HookManager.sendPacket(player, packet);
		}*/

		real.setSpectatorTarget(null);
		real.setGameMode(GameMode.ADVENTURE);
		spectatorTarget = null;

		Common.runLater(2, () -> player.restoreAndDeleteState(Constants.State.BEFORE_SPECTATING));
	}

	// -------------------------------------------------------------------------------
	// Ingame data
	// -------------------------------------------------------------------------------

	/**
	 * @return The team this player has been assigned to ingame
	 */
	public @Nullable ArenaTeam getAssignedTeam() {
		return arenaTeam;
	}

	/**
	 * Increases the ingame gold by the given amount
	 *
	 * @param amount
	 */
	public void addGameGold(final int amount) {
		gold += amount;
	}

	/**
	 * Removes the given amount from this player's ingame gold until it becomes 0,
	 * so the gold won't fall below 0
	 *
	 * @param amount
	 * @return How much gold it actually removed (can be lower than given amount)
	 */
	public int removeGameGold(final int amount) {
		final int removed = MathUtil.range(amount, 0, gold);

		gold -= removed;
		return removed;
	}

	/**
	 * Increases the ingame kills of this player
	 *
	 * @param isFinalKill if the player they killed was a final kill
	 * @param isWantedKill if the player they killed was wanted
	 */
	public void increaseKills(final boolean isFinalKill, final boolean isWantedKill) {
		if (isFinalKill)
			finalKills++;
		else if (isWantedKill)
			wantedKills++;
		else
			kills++;
	}

	/**
	 * Increases the amount of deaths
	 */
	public void increaseDeaths() {
		deaths++;
	}

	/**
	 * Adds damage dealt to giants
	 */
	public void addGiantDamage(final int damage) {
		giantDamage += damage;
	}

	/**
	 * Adds damage dealt to beasts
	 */
	public void addBeastDamage(final int damage) {
		beastDamage += damage;
	}

	/**
	 * Increases this player's bonus respawn time by {@link Settings.Ingame.Death#INCREASE_RESPAWN_TIME_BY}
	 * <p>
	 * Only called when increasing respawn time is enabled
	 */
	public void increaseRespawnTime() {
		bonusRespawnTime += Settings.Ingame.Death.INCREASE_RESPAWN_TIME_BY;
	}

	/**
	 * Removes the wanted hologram of this player if they have one
	 */
	public void removeWantedHologram() {
		if (wantedHologram != null) {
			wantedHologram.remove();
			wantedHologram = null;
		}
	}
}
