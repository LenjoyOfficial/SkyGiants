package me.lenjoy.skygiants.ore;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.mineacademy.fo.RandomUtil;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.collection.StrictSet;
import org.mineacademy.fo.remain.CompMaterial;
import org.mineacademy.fo.settings.YamlSectionConfig;

import lombok.Getter;
import lombok.NonNull;

public abstract class Ore extends YamlSectionConfig {

	private static final StrictSet<Ore> ores = new StrictSet<>();

	// -----------------------------------------------------------------------------------
	// Predefined ores
	// -----------------------------------------------------------------------------------

	private static final Ore DIAMOND_ORE = new DiamondOre();
	private static final Ore EMERALD_ORE = new EmeraldOre();
	private static final Ore GOLD_BLOCK = new GoldBlock();
	private static final Ore GOLD_ORE = new GoldOre();
	private static final Ore IRON_ORE = new IronOre();
	private static final Ore LAPIS_ORE = new LapisOre();
	private static final Ore REDSTONE_ORE = new RedstoneOre();

	/**
	 * The configuration name of this ore
	 */
	@Getter
	private final String name;

	/**
	 * Is this ore enabled for games?
	 */
	@Getter
	private boolean enabled;

	/**
	 * The valid materials of this ore
	 */
	private final StrictSet<CompMaterial> materials = new StrictSet<>();

	public Ore(final String name) {
		super("Ores." + name);

		this.name = name;

		loadConfiguration("settings.yml");
		ores.add(this);
	}

	/**
	 * @see org.mineacademy.fo.settings.YamlConfig#onLoadFinish()
	 */
	@Override
	protected void onLoadFinish() {
		this.enabled = getBoolean("Enabled");
	}

	// -----------------------------------------------------------------------------------
	// Ore settings
	// -----------------------------------------------------------------------------------

	/**
	 * The main method to run when a player breaks this ore
	 *
	 * @param player
	 * @param location
	 */
	public abstract void onBreak(Player player, Location location);

	/**
	 * The block which will be placed for the ore when an arena resets
	 *
	 * @return the initial material of a block
	 */
	public abstract CompMaterial getInitialMaterial();

	/**
	 * Adds a valid material for this ore
	 *
	 * @param material
	 */
	protected final void addMaterial(final CompMaterial material) {
		materials.add(material);
	}

	/**
	 * Creates an unmodifiable view of this ore's possible materials
	 *
	 * @return
	 */
	public final @NonNull Collection<CompMaterial> getMaterials() {
		return Collections.unmodifiableCollection(materials.getSource());
	}

	// -----------------------------------------------------------------------------------
	// Static
	// -----------------------------------------------------------------------------------

	/**
	 * Registers a new custom ore
	 *
	 * @param ore
	 */
	public static void registerOre(final Ore ore) {
		for (final Ore other : ores)
			Valid.checkBoolean(!other.getName().equals(ore.getName()), "Ore with name " + other.getName() + " already exists");

		ores.add(ore);
	}

	/**
	 * Reloads the configuration for all the registered ores
	 */
	public static void reloadOres() {
		for (final Ore ore : ores)
			ore.reload();
	}

	/**
	 * @return A random ore from the registered ores
	 */
	public static Ore getRandomOre() {
		final List<Ore> enabledOres = new ArrayList<>();

		for (final Ore ore : ores)
			if (ore.enabled)
				enabledOres.add(ore);

		return RandomUtil.nextItem(enabledOres);
	}

	/**
	 * Tries to find the custom ore the block represents
	 *
	 * @param block
	 * @return the custom ore, or null if the block is not an ore
	 */
	public static Ore findOre(final Block block) {
		for (final Ore ore : ores)
			if (ore.getMaterials().contains(CompMaterial.fromBlock(block)))
				return ore;

		return null;
	}
}