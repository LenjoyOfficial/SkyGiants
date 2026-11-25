package me.lenjoy.skygiants.model.ore;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.model.RandomNoRepeatPicker;
import org.mineacademy.fo.model.SimpleSound;
import org.mineacademy.fo.remain.CompMaterial;
import org.mineacademy.fo.remain.CompParticle;

/**
 * An iron ore that drops some goodies
 */
final class IronOre extends Ore {

	/**
	 * The amount of different items to drop at once
	 */
	private int itemAmount;

	/**
	 * The items to choose the drops from
	 */
	private List<ItemStack> drops;

	private SimpleSound sound;
	private CompParticle particle;

	IronOre() {
		super("Iron_Ore");

		addMaterial(CompMaterial.IRON_ORE);
	}

	/**
	 * @see Ore#onLoadOre()
	 */
	@Override
	public void onLoadOre() {
		drops = new ArrayList<>();

		for (final String drop : getStringList("Possible_Drops")) {
			final String[] raw = StringUtils.splitByWholeSeparator(drop, ":");
			final String[] itemRaw = StringUtils.splitByWholeSeparator(raw[1], ", ");
			final int amount = itemRaw.length > 1 ? Integer.parseInt(itemRaw[1]) : 1;

			final ItemStack item = CompMaterial.fromString(itemRaw[0]).toItem(amount);

			for (int i = 0; i < Integer.parseInt(raw[0]); i++)
				drops.add(item);
		}

		this.itemAmount = getInteger("Item_Amount");

		this.particle = CompParticle.valueOf(getString("Particle"));
		this.sound = getSound("Sound");
	}

	/**
	 * @see Ore#onBreak(org.bukkit.entity.Player, org.bukkit.Location)
	 */
	@Override
	public void onBreak(final Player player, final Location location) {
		for (int i = 0; i < itemAmount; i++) {
			final RandomNoRepeatPicker<ItemStack> picker = RandomNoRepeatPicker.newPicker(ItemStack.class);

			picker.setItems(drops);
			player.getWorld().dropItem(location, picker.pickRandom());
		}

		particle.spawn(location, 0.5, 0.5, 0.5, 1, 5, 1, null);
		sound.play(location);
	}

	/**
	 * @see Ore#getInitialMaterial()
	 */
	@Override
	public CompMaterial getInitialMaterial() {
		return CompMaterial.IRON_ORE;
	}
}
