package me.lenjoy.skygiants.model.ore;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.collection.StrictSet;
import org.mineacademy.fo.remain.CompMaterial;
import org.mineacademy.fo.settings.YamlConfig;

import lombok.Getter;
import lombok.NonNull;

public abstract class Ore extends YamlConfig {

	private static final StrictSet<Ore> ores = new StrictSet<>();

	private static final List<WeightedItem<Ore>> enabledOres = new ArrayList<>();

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
	private static final Ore OBSIDIAN_BLOCK = new ObsidianBlock();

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
	 * The chance of this ore to generate
	 */
	@Getter
	private int weight;

	/**
	 * The valid materials of this ore
	 */
	private final StrictSet<CompMaterial> materials = new StrictSet<>();

	public Ore(final String name) {
		this.name = name;

		loadConfiguration("ores/" + name + ".yml");

		ores.add(this);
		enabledOres.add(new WeightedItem<>(this, weight));
	}

	/**
	 * @see org.mineacademy.fo.settings.YamlConfig#onLoad()
	 */
	@Override
	protected final void onLoad() {
		this.enabled = getBoolean("Enabled");
		this.weight = getInteger("Weight");

		try {
			this.onLoadOre();

		} catch (final Exception e) {
			Common.error(e, "Error while reloading ore " + this.name);
		}
	}

	/**
	 * Called when (re)loading this ore's config
	 */
	protected void onLoadOre() {
	}

	protected final void parseItems(final String path, final List<WeightedItem<ItemStack>> items) {
		for (final String drop : getStringList(path)) {
			final String[] raw = StringUtils.splitByWholeSeparator(drop, ":");
			final String[] itemRaw = StringUtils.splitByWholeSeparator(raw[1], ", ");
			final int amount = itemRaw.length > 1 ? Integer.parseInt(itemRaw[1]) : 1;

			final ItemStack item = CompMaterial.fromString(itemRaw[0]).toItem(amount);

			items.add(new WeightedItem<>(item, Integer.parseInt(raw[0])));
		}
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
	 * Adds a valid block that can be seen as this ore in a game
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
		enabledOres.add(new WeightedItem<>(ore, ore.weight));
	}

	/**
	 * Reloads the configuration for all the registered ores
	 */
	public static void reloadOres() {
		enabledOres.clear();

		for (final Ore ore : ores) {
			ore.reload();

			if (ore.enabled)
				enabledOres.add(new WeightedItem<>(ore, ore.weight));
		}
	}

	/**
	 * @return A random ore from the registered ores, considering their weight
	 */
	public static Ore getRandomOre() {
		return WeightedItem.nextItem(enabledOres);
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
