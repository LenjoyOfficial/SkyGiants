package me.lenjoy.skygiants.ore;

import java.util.ArrayList;
import java.util.List;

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
		super("Iron Ore");

		addMaterial(CompMaterial.IRON_ORE);
	}

	/**
	 * @see org.mineacademy.fo.settings.YamlConfig#onLoadFinish()
	 */
	@Override
	public void onLoadFinish() {
		super.onLoadFinish();

		drops = new ArrayList<>();

		for (final String drop : getStringList("PossibleDrops")) {
			final String[] raw = drop.split(", ");
			final int amount = raw.length > 2 ? Integer.parseInt(raw[2]) : 1;

			final ItemStack item = CompMaterial.fromString(raw[1]).toItem(amount);

			for (int i = 0; i < Integer.parseInt(raw[0]); i++)
				drops.add(item);
		}

		this.itemAmount = getInteger("ItemAmount");

		this.particle = CompParticle.valueOf(getString("Particle"));
		this.sound = getSound("Sound");
	}

	/**
	 * @see me.lenjoy.skygiants.ore.Ore#onBreak(org.bukkit.entity.Player, org.bukkit.Location)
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
