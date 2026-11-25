package me.lenjoy.skygiants.model.ore;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.ItemUtil;
import org.mineacademy.fo.RandomUtil;
import org.mineacademy.fo.SerializeUtil;
import org.mineacademy.fo.model.Replacer;
import org.mineacademy.fo.model.SimpleSound;
import org.mineacademy.fo.remain.CompMaterial;
import org.mineacademy.fo.remain.CompParticle;

import lombok.RequiredArgsConstructor;

final class ObsidianBlock extends Ore {

	/**
	 * The enchantments for armor pieces
	 */
	private List<WeightedEnchant> armorEnchants;

	/**
	 * The enchantments for swords
	 */
	private List<WeightedEnchant> swordEnchants;

	private String armorMessage;
	private String swordMessage;

	private CompParticle particle;
	private SimpleSound sound;

	ObsidianBlock() {
		super("Obsidian_Block");

		addMaterial(CompMaterial.OBSIDIAN);
	}

	/**
	 * @see Ore#onLoadOre()
	 */
	@Override
	protected void onLoadOre() {
		this.armorEnchants = new ArrayList<>();
		this.swordEnchants = new ArrayList<>();

		for (final String raw : getStringList("Armor_Enchants")) {
			final String[] split = StringUtils.split(raw, ':');
			final int weight = parseWeight(split);
			final Enchantment enchant = parseEnchantment(split);
			final int level = parseLevel(split);

			this.armorEnchants.add(new WeightedEnchant(enchant, level, weight));
		}

		for (final String raw : getStringList("Sword_Enchants")) {
			final String[] split = StringUtils.split(raw, ':');
			final int weight = parseWeight(split);
			final Enchantment enchant = parseEnchantment(split);
			final int level = parseLevel(split);

			this.swordEnchants.add(new WeightedEnchant(enchant, level, weight));
		}

		this.armorMessage = getString("Armor_Enchanted_Message");
		this.swordMessage = getString("Sword_Enchanted_Message");

		this.particle = get("Particle", CompParticle.class);
		this.sound = getSound("Sound");
	}

	private Integer parseWeight(final String[] split) {
		return Integer.parseInt(split[0]);
	}

	private Enchantment parseEnchantment(final String[] split) {
		final String[] enchant = StringUtils.splitByWholeSeparator(split[1], ", ");

		return SerializeUtil.deserialize(SerializeUtil.Mode.YAML, Enchantment.class, enchant[0]);
	}

	private Integer parseLevel(final String[] split) {
		final String[] enchant = StringUtils.splitByWholeSeparator(split[1], ", ");

		return Integer.parseInt(enchant[1]);
	}

	/**
	 * @see Ore#onBreak(Player, Location)
	 */
	@Override
	public void onBreak(final Player player, final Location location) {
		final PlayerInventory inventory = player.getInventory();
		final Set<ItemStack> items = new HashSet<>();
		WeightedEnchant selected = null;

		boolean isArmor = RandomUtil.chance(50);

		if (isArmor) {
			/*final ItemStack helmet = inventory.getHelmet();
			final ItemStack chestplate = inventory.getChestplate();
			final ItemStack leggings = inventory.getLeggings();
			final ItemStack boots = inventory.getBoots();

			if (helmet != null && !CompMaterial.isAir(helmet))
				items.add(helmet);

			if (chestplate != null && !CompMaterial.isAir(chestplate))
				items.add(chestplate);

			if (leggings != null && !CompMaterial.isAir(leggings))
				items.add(leggings);

			if (boots != null && !CompMaterial.isAir(boots))
				items.add(boots);*/

			for (final ItemStack armor : inventory.getArmorContents()) {
				if (armor != null && !CompMaterial.isAir(armor))
					items.add(armor);
			}

			selected = pickWeighted(armorEnchants);

			if (items.isEmpty()) {
				selected = pickWeighted(swordEnchants);
				isArmor = false;
				populateSwords(inventory, new ArrayList<>(items));
			}

		} else {
			populateSwords(inventory, new ArrayList<>(items));
			selected = pickWeighted(swordEnchants);
		}

		final ItemStack item = RandomUtil.nextItem(items);

		try {
			item.addEnchantment(selected.enchant, selected.level);
			sound.play(player);
			particle.spawn(location, 0.3, 0.3, 0.3, 1, 20, 0, null);

			Common.tell(player, Replacer.replaceArray(isArmor ? armorMessage : swordMessage,
					"enchant", ItemUtil.bountify(selected.enchant),
					"level", selected.level,
					"item", ItemUtil.bountifyCapitalized(item.getType())));

		} catch (final Exception e) {
			Common.error(e, "Failed to apply enchantment " + selected.enchant + " with level " + selected.level + " to item " + item);
		}
	}

	private void populateSwords(final Inventory inventory, final List<ItemStack> items) {
		Material best = null;

		for (final ItemStack item : inventory.getContents())
			if (item != null && item.getType().toString().endsWith("SWORD") && isBetterSword(item.getType(), best))
				best = item.getType();

		if (best != null)
			for (final ItemStack item : inventory.getContents())
				if (item != null && item.getType() == best) {
					items.add(item);

					break;
				}
	}

	private WeightedEnchant pickWeighted(final List<WeightedEnchant> enchants) {
		int totalWeight = 0;

		for (final WeightedEnchant entry : enchants)
			totalWeight += entry.weight;

		if (totalWeight <= 0)
			return null;

		int roll = RandomUtil.nextInt(totalWeight);

		for (final WeightedEnchant entry : enchants) {
			roll -= entry.weight;

			if (roll < 0)
				return entry;
		}

		return enchants.get(enchants.size() - 1);
	}

	/*
	 * Determine if the given sword type is better than the last best sword
	 */
	private boolean isBetterSword(final Material type, final Material lastBest) {
		final String[] types = {"WOOD", "STONE", "IRON", "GOLD", "DIAMOND", "NETHERITE"};
		int typeIndex = 0;
		int lastBestIndex = 0;

		for (int i = 0; i < types.length; i++) {
			if (type.toString().startsWith(types[i]))
				typeIndex = i;

			if (lastBest != null && lastBest.toString().startsWith(types[i]))
				lastBestIndex = i;
		}

		return typeIndex > lastBestIndex;
	}

	/**
	 * @see Ore#getInitialMaterial()
	 */
	@Override
	public CompMaterial getInitialMaterial() {
		return CompMaterial.OBSIDIAN;
	}

	@RequiredArgsConstructor
	private static final class WeightedEnchant {
		private final Enchantment enchant;
		private final int level;
		private final int weight;
	}
}
