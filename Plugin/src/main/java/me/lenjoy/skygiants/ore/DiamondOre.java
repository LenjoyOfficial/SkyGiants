package me.lenjoy.skygiants.ore;

import java.util.Map;

import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.RandomUtil;
import org.mineacademy.fo.collection.StrictMap;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.model.SimpleSound;
import org.mineacademy.fo.remain.CompMaterial;

import lombok.RequiredArgsConstructor;

/**
 * A diamond ore which drops diamond armor and tools
 */
final class DiamondOre extends Ore {

	private static final Drop[] drops = new Drop[] {
			Drop.HELMET,
			Drop.CHESTPLATE,
			Drop.LEGGINGS,
			Drop.BOOTS,
			Drop.SWORD,
			Drop.PICKAXE};

	/**
	 * Whether we should equip the player with the drop if they don't have better armor
	 */
	private boolean autoEquip;

	/**
	 * The message for each drop when the player gets them
	 */
	private StrictMap<Drop, String> messages;

	private Effect effect;
	private SimpleSound sound;

	DiamondOre() {
		super("Diamond_Ore");

		addMaterial(CompMaterial.DIAMOND_ORE);
	}

	/**
	 * @see Ore#onLoadOre()
	 */
	@Override
	public void onLoadOre() {
		autoEquip = getBoolean("Auto_Equip_Better_Armor");

		messages = new StrictMap<>();
		messages.put(Drop.HELMET, getString("Messages.Helmet_Equipped"));
		messages.put(Drop.CHESTPLATE, getString("Messages.Chestplate_Equipped"));
		messages.put(Drop.LEGGINGS, getString("Messages.Leggings_Equipped"));
		messages.put(Drop.BOOTS, getString("Messages.Boots_Equipped"));

		effect = Effect.valueOf(getString("Effect_Name"));
		sound = getSound("Sound");
	}

	/**
	 * @see me.lenjoy.skygiants.ore.Ore#onBreak(org.bukkit.entity.Player, org.bukkit.Location)
	 */
	@Override
	public void onBreak(final Player player, final Location location) {
		final World world = player.getWorld();
		final Drop drop = RandomUtil.nextItem(drops);

		drop.applyToPlayerOrDrop(player, location, autoEquip, messages.get(drop));

		world.playEffect(location, effect, 1);
		sound.play(location);
	}

	/**
	 * @see Ore#getInitialMaterial()
	 */
	@Override
	public CompMaterial getInitialMaterial() {
		return CompMaterial.DIAMOND_ORE;
	}

	/**
	 * A possible drop for a diamond ore
	 */
	@RequiredArgsConstructor
	private enum Drop {
		SWORD(CompMaterial.DIAMOND_SWORD),
		PICKAXE(CompMaterial.DIAMOND_PICKAXE),
		HELMET(true, CompMaterial.DIAMOND_HELMET, 39),
		CHESTPLATE(true, CompMaterial.DIAMOND_CHESTPLATE, 38),
		LEGGINGS(true, CompMaterial.DIAMOND_LEGGINGS, 37),
		BOOTS(true, CompMaterial.DIAMOND_BOOTS, 36);

		/**
		 * If this drop is an armor
		 */
		private final boolean isArmor;

		/**
		 * The material of this drop
		 */
		private final CompMaterial material;

		/**
		 * The armor slot if this drop is an armor
		 */
		private final int slot;

		Drop(final CompMaterial material) {
			this(false, material, -1);
		}

		/**
		 * Gives this drop to the player, applying it onto them if it's an armor or just dropping it
		 *
		 * @param player
		 * @param oreLocation
		 * @param autoEquip   whether we should put this drop onto the player if they don't have a better armor
		 * @param message
		 */
		private void applyToPlayerOrDrop(final Player player, final Location oreLocation, final boolean autoEquip, final String message) {
			final PlayerInventory inventory = player.getInventory();
			final ItemStack newItem = ItemCreator.of(material).unbreakable(true).make();

			if (isArmor && autoEquip) {
				final ItemStack oldArmor = inventory.getItem(slot);

				if ((oldArmor == null || oldArmor.getType() == Material.AIR) || oldArmor.getType() != material.getMaterial()) {
					if (oldArmor != null)
						for (final Map.Entry<Enchantment, Integer> entry : oldArmor.getEnchantments().entrySet())
							newItem.addEnchantment(entry.getKey(), entry.getValue());

					Common.tell(player, message);
					inventory.setItem(slot, newItem);

					return;
				}
			}

			oreLocation.getWorld().dropItem(oreLocation, newItem);
		}
	}
}
