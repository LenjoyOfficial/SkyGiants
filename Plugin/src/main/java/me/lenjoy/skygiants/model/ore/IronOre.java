package me.lenjoy.skygiants.model.ore;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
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
	private List<WeightedItem<ItemStack>> drops;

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
		parseItems("Possible_Drops", drops);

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
			final ItemStack item = WeightedItem.nextItem(drops);

			if (item != null)
				player.getWorld().dropItem(location, item);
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
