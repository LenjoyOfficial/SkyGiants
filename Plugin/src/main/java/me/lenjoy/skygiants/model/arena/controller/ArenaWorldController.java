package me.lenjoy.skygiants.model.arena.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.ArenaRegistry;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaSettings;
import me.lenjoy.skygiants.model.ore.Ore;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.debug.Debugger;
import org.mineacademy.fo.debug.LagCatcher;
import org.mineacademy.fo.model.ChunkedTask;
import org.mineacademy.fo.region.Region;
import org.mineacademy.fo.remain.Remain;

import lombok.Getter;

public class ArenaWorldController {

	private Arena arena;

	@Getter
	private boolean resetting = false;

	/**
	 * Cached ore locations for the arena world
	 */
	private final List<Location> oreLocations = new ArrayList<>();

	/**
	 * Blocks broken by players for validating block breaking
	 */
	@Getter
	private final Map<Location, BlockState> brokenBlocks = new HashMap<>();

	/**
	 * Blocks placed by players for validating block placing
	 */
	@Getter
	private final Set<Location> placedBlocks = new HashSet<>();

	public ArenaWorldController(final Arena arena) {
		this.arena = arena;
	}

	// -----------------------------------------------------------------------------------
	// World
	// -----------------------------------------------------------------------------------

	/**
	 * Scans the arena region for sponges and saves their location as an ore
	 *
	 * @param onComplete
	 */
	public void scanAndFillOres(final Runnable onComplete) {
		final ArenaSettings settings = arena.getSettings();
		final Region region = settings.getArenaRegion();

		oreLocations.clear();

		new ChunkedTask(500_000) {
			final List<Block> blocks = region.getBlocks();

			{
				setWaitPeriodTicks(2);
			}

			@Override
			protected String getProcessMessage(final long initialTime, final int processed) {
				return null;
			}

			@Override
			protected void onProcess(final int index) {
				final Block block = blocks.get(index);

				if (block.getType() == Material.SPONGE)
					oreLocations.add(block.getLocation());
			}

			@Override
			protected boolean canContinue(final int index) {
				return index < blocks.size();
			}

			@Override
			protected void onFinish(final boolean gracefully) {
				fillOres(onComplete);
			}

		}.startChain();
	}

	/**
	 * Fills the arena with the custom ores
	 *
	 * @param onComplete a runnable that runs after the ores have been filled
	 */
	public final void fillOres(final Runnable onComplete) {
		// Already resetting the world
		if (resetting)
			return;

		resetting = true;
		LagCatcher.start("fill_ores_" + arena.getName());
		Debugger.debug("fill_ores", "DEBUG: Filling ores in arena " + arena.getName() + " with " + oreLocations.size() + " locations");

		new ChunkedTask(10_000) {
			final World world = arena.getWorld();

			{
				setWaitPeriodTicks(2);
			}

			@Override
			protected String getProcessMessage(final long initialTime, final int processed) {
				return null;
			}

			@Override
			protected void onProcess(final int index) {
				final Location location = oreLocations.get(index);
				final Ore newOre = Ore.getRandomOre();

				if (!world.equals(location.getWorld()))
					location.setWorld(world);

				// Apply block data (for example colors) too
				Remain.setTypeAndData(location.getBlock(), newOre.getInitialMaterial());
			}

			@Override
			protected boolean canContinue(final int index) {
				return index < oreLocations.size();
			}

			@Override
			protected void onFinish(final boolean gracefully) {
				if (onComplete != null)
					onComplete.run();

				resetting = false;
				LagCatcher.end("fill_ores_" + arena.getName());
			}

		}.startChain();
	}

	/**
	 * Resets the world of this arena into the default state, throwing an exception if failed
	 */
	public final void restoreWorld() {
		if (resetting)
			return;

		resetting = true;
		LagCatcher.start("restore_world_" + arena.getName());
		Debugger.debug("restore_world", "DEBUG: Restoring world for arena " + arena.getName());

		final ArenaSettings settings = arena.getSettings();
		final Region region = settings.getArenaRegion();
		Valid.checkBoolean(region != null && region.isWhole(), "Attempt to restore unfinished arena " + arena.getName());

		// Teleport every player out of the arena
		for (final Player player : arena.getWorld().getPlayers())
			player.teleport(Bukkit.getWorlds().get(0).getSpawnLocation());

		// Unload and load the world to restore it
		final UUID oldUuid = arena.getWorld().getUID();
		try {
			SkyGiantsPlugin.getWorldManager().restoreWorld(arena);
		} finally {
			resetting = false;
		}

		settings.reload();
		ArenaRegistry.updateArenaWorld(arena, oldUuid);
		LagCatcher.end("restore_world_" + arena.getName());
	}

	// -----------------------------------------------------------------------------------
	// Blocks
	// -----------------------------------------------------------------------------------

	public void clearBlocks() {
		placedBlocks.clear();
		brokenBlocks.clear();
	}

	public void addPlacedBlock(final Location location) {
		placedBlocks.add(location);
	}

	public boolean containsPlacedBlock(final Location location) {
		return placedBlocks.contains(location);
	}

	public void addBrokenBlock(final Location location, final BlockState state) {
		brokenBlocks.put(location, state);
	}

	public boolean containsBrokenBlock(final Location location) {
		return brokenBlocks.containsKey(location);
	}
}
