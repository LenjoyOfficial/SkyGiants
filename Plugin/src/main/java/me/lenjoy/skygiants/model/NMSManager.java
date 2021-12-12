package me.lenjoy.skygiants.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.comphenix.protocol.PacketType.Play.Server;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.EnumWrappers;
import com.comphenix.protocol.wrappers.Pair;
import me.lenjoy.skygiants.util.Constants;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.WorldBorder;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.MinecraftVersion;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.model.HookManager;
import org.mineacademy.fo.model.SimpleHologram;
import org.mineacademy.fo.model.Tuple;
import org.mineacademy.fo.remain.CompMetadata;

public final class NMSManager {

	private final Arena arena;

	private Object resetBorderCenter;
	private Object resetBorderSize;

	public NMSManager(final Arena arena) {
		this.arena = arena;

		if (HookManager.isProtocolLibLoaded()) {
			final boolean atLeast1_17 = MinecraftVersion.atLeast(MinecraftVersion.V.v1_17);
			final WorldBorder border = arena.getWorld().getWorldBorder();

			final PacketContainer resetBorderCenter = new PacketContainer(atLeast1_17 ?
					Server.SET_BORDER_CENTER :
					Server.WORLD_BORDER);

			if (!atLeast1_17)
				resetBorderCenter.getWorldBorderActions().write(0, EnumWrappers.WorldBorderAction.SET_CENTER);

			resetBorderCenter.getDoubles().write(0, border.getCenter().getX());
			resetBorderCenter.getDoubles().write(1, border.getCenter().getZ());

			final PacketContainer resetBorderSize = new PacketContainer(atLeast1_17 ?
					Server.SET_BORDER_SIZE :
					Server.WORLD_BORDER);

			if (!atLeast1_17)
				resetBorderSize.getWorldBorderActions().write(0, EnumWrappers.WorldBorderAction.SET_SIZE);

			// For some reason the actual radius of the worldborder in blocks is half of the amount given
			resetBorderSize.getDoubles().write(atLeast1_17 ? 0 : 2, border.getSize() * 2D);

			this.resetBorderCenter = resetBorderCenter;
			this.resetBorderSize = resetBorderSize;
		}
	}

	// ------------------------------------------------------------------------------------------------
	// Per player world borders
	// ------------------------------------------------------------------------------------------------

	/**
	 * Updates the world border's size and radius for the players based on their team's border settings.
	 */
	public void setupWorldBorders() {
		for (final ArenaTeam team : arena.getSettings().getTeams()) {
			final boolean atLeast1_17 = MinecraftVersion.atLeast(MinecraftVersion.V.v1_17);

			final Location borderCenter = arena.getSettings().getTeamLocation(team, TeamLocationType.BORDER_CENTER);
			final int borderSize = arena.getSettings().getTeamBorderSize(team);

			final PacketContainer setCenterPacket = new PacketContainer(atLeast1_17 ?
					Server.SET_BORDER_CENTER :
					Server.WORLD_BORDER);

			if (!atLeast1_17)
				setCenterPacket.getWorldBorderActions().write(0, EnumWrappers.WorldBorderAction.SET_CENTER);

			setCenterPacket.getDoubles().write(0, borderCenter.getX());
			setCenterPacket.getDoubles().write(1, borderCenter.getZ());

			final PacketContainer setSizePacket = new PacketContainer(atLeast1_17 ?
					Server.SET_BORDER_SIZE :
					Server.WORLD_BORDER);

			if (!atLeast1_17)
				setSizePacket.getWorldBorderActions().write(0, EnumWrappers.WorldBorderAction.SET_SIZE);

			// For some reason the actual radius of the worldborder in blocks is half of the amount given
			setSizePacket.getDoubles().write(atLeast1_17 ? 0 : 2, borderSize * 2D);

			for (final Player player : arena.getTeamPlayers(team)) {
				HookManager.sendPacket(player, setCenterPacket);
				HookManager.sendPacket(player, setSizePacket);
			}
		}
	}

	/**
	 * Resets the world borders for the arena's players
	 */
	public void resetWorldBorders() {
		for (final Player player : arena.getAllPlayers())
			resetWorldBorderFor(player);
	}

	/**
	 * Resets the world border for the given player
	 *
	 * @param player
	 */
	public void resetWorldBorderFor(final Player player) {
		HookManager.sendPacket(player, resetBorderCenter);
		HookManager.sendPacket(player, resetBorderSize);
	}

	// ------------------------------------------------------------------------------------------------
	// Remove armor from invisible player
	// ------------------------------------------------------------------------------------------------

	private static final Map<UUID, Collection<PacketContainer>> hidingPackets = new HashMap<>();
	private static final Set<UUID> hiddenPlayers = new HashSet<>();

	/**
	 * Updates the player's armor for the arena's other players when he becomes invisible or
	 * when his invisibility runs out
	 *
	 * @param player         the player to send the packets to
	 * @param playerToUpdate the player whose armor is to hide/show
	 * @param showArmor      either show (true) or hide (false) the player's armor
	 */
	public void updateInvisibility(final Player player, final Player playerToUpdate, final boolean showArmor) {
		Valid.checkBoolean(HookManager.isProtocolLibLoaded(), "ProtocolLib is required for this feature");

		final ItemStack emptyItem = new ItemStack(Material.AIR);
		final EntityEquipment equipment = playerToUpdate.getEquipment();

		if (showArmor && !hiddenPlayers.contains(playerToUpdate.getUniqueId()) || !showArmor && hiddenPlayers.contains(playerToUpdate.getUniqueId()))
			return;

		final Collection<PacketContainer> packets = showArmor ? new HashSet<>() : hidingPackets.getOrDefault(playerToUpdate.getUniqueId(), new HashSet<>());

		// Send packets if we want to show armor or if the player has just become invisible
		if (showArmor || !hidingPackets.containsKey(playerToUpdate.getUniqueId())) {
			final Tuple<EnumWrappers.ItemSlot, ItemStack>[] slots = new Tuple[] {
					new Tuple<>(EnumWrappers.ItemSlot.HEAD, showArmor ? equipment.getHelmet() : emptyItem),
					new Tuple<>(EnumWrappers.ItemSlot.CHEST, showArmor ? equipment.getChestplate() : emptyItem),
					new Tuple<>(EnumWrappers.ItemSlot.LEGS, showArmor ? equipment.getLeggings() : emptyItem),
					new Tuple<>(EnumWrappers.ItemSlot.FEET, showArmor ? equipment.getBoots() : emptyItem)};

			// Prepare the packets
			if (MinecraftVersion.atLeast(MinecraftVersion.V.v1_16)) {
				final List<Pair<EnumWrappers.ItemSlot, ItemStack>> pairs = new ArrayList<>();

				// 1.16 requires a List of the armor slots as an argument
				for (final Tuple<EnumWrappers.ItemSlot, ItemStack> slot : slots)
					pairs.add(new Pair<>(slot.getKey(), slot.getValue()));

				final PacketContainer packet = new PacketContainer(Server.ENTITY_EQUIPMENT);

				packet.getIntegers().write(0, playerToUpdate.getEntityId());
				packet.getSlotStackPairLists().write(0, pairs);

				packets.add(packet);

			} else
				// But older versions accept only one armor slot per packet
				for (final Tuple<EnumWrappers.ItemSlot, ItemStack> slot : slots) {
					final PacketContainer packet = new PacketContainer(Server.ENTITY_EQUIPMENT);

					packet.getIntegers().write(0, playerToUpdate.getEntityId());
					packet.getItemSlots().write(0, slot.getKey());
					packet.getItemModifier().write(0, slot.getValue());

					packets.add(packet);
				}

			// Cache hiding packets
			if (!showArmor) {
				hidingPackets.put(playerToUpdate.getUniqueId(), packets);
				hiddenPlayers.add(playerToUpdate.getUniqueId());

			} else {
				hidingPackets.remove(playerToUpdate.getUniqueId());
				hiddenPlayers.remove(playerToUpdate.getUniqueId());
			}
		}

		if (player.canSee(playerToUpdate))
			player.showPlayer(playerToUpdate);

		for (final PacketContainer packet : packets)
			HookManager.sendPacket(player, packet);

		// Hide wanted hologram too
		if (CompMetadata.getTempMetadata(playerToUpdate, Constants.Metadata.ONE_ROUND_KILLS).asInt() >= 3)
			((SimpleHologram) CompMetadata.getTempMetadata(playerToUpdate, Constants.Metadata.WANTED_HOLOGRAM).value()).hideFrom(player);
	}

	public void lookAt(final Mob beastEntity, final Player player) {
		final Location beastLocation = beastEntity.getEyeLocation();
		final Location location = player.getEyeLocation();

		beastLocation.setDirection(location.subtract(beastLocation).toVector());

		final float yaw = beastLocation.getYaw();
		final float pitch = beastLocation.getPitch();

		//((CraftMob) beastEntity).getHandle().getLookControl().setLookAt(((CraftPlayer) player).getHandle());
	}
}
