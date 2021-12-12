package me.lenjoy.skygiants.ore;

import java.util.ArrayList;
import java.util.List;

import me.lenjoy.skygiants.model.ArenaPlayer;
import me.lenjoy.skygiants.util.Constants;
import org.bukkit.Location;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.RandomUtil;
import org.mineacademy.fo.model.RandomNoRepeatPicker;
import org.mineacademy.fo.model.SimpleSound;
import org.mineacademy.fo.remain.CompMaterial;
import org.mineacademy.fo.remain.CompMetadata;
import org.mineacademy.fo.remain.CompParticle;

/**
 * A gold ore that either drops some goodies or spawns a creeper
 */
final class GoldOre extends Ore {
	/**
	 * The chance for a creeper to spawn when a player mines this ore
	 */
	private double creeperChance;

	/**
	 * The sound when spawning a creeper
	 */
	private SimpleSound creeperSound;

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

	GoldOre() {
		super("Gold Ore");

		addMaterial(CompMaterial.GOLD_ORE);
	}

	/**
	 * @see org.mineacademy.fo.settings.YamlConfig#onLoadFinish()
	 */
	@Override
	protected void onLoadFinish() {
		super.onLoadFinish();

		this.creeperChance = getDouble("CreeperChance");

		drops = new ArrayList<>();

		for (final String drop : getStringList("PossibleDrops")) {
			final String[] raw = drop.split(", ");
			final int amount = raw.length > 2 ? Integer.parseInt(raw[2]) : 1;

			final ItemStack item = CompMaterial.fromString(raw[1]).toItem(amount);

			for (int i = 0; i < Integer.parseInt(raw[0]); i++)
				drops.add(item);
		}

		this.itemAmount = getInteger("ItemAmount");
		this.creeperSound = getSound("CreeperSound");

		this.particle = CompParticle.valueOf(getString("Particle"));
		this.sound = getSound("Sound");
	}

	/**
	 * @see me.lenjoy.skygiants.ore.Ore#onBreak(org.bukkit.entity.Player, org.bukkit.Location)
	 */
	@Override
	public void onBreak(final Player player, final Location location) {
		if (RandomUtil.chanceD(creeperChance)) {
			final Creeper creeper = player.getWorld().spawn(location, Creeper.class);

			CompMetadata.setTempMetadata(creeper, Constants.Metadata.EXPLOSIVE_TAG, ArenaPlayer.getArena(player).getName());

			CompParticle.VILLAGER_ANGRY.spawn(location, 0.5, 0.5, 0.5, 1, 10, 1, null);
			creeperSound.play(location);

		} else {
			for (int i = 0; i < itemAmount; i++) {
				final RandomNoRepeatPicker<ItemStack> picker = RandomNoRepeatPicker.newPicker(ItemStack.class);

				picker.setItems(drops);
				player.getWorld().dropItem(location, picker.pickRandom());
			}

			for (int i = 0; i < 10; i++) {
				final Location clone = location.clone().add(RandomUtil.nextBetweenDouble(-0.5, 0.5), RandomUtil.nextBetweenDouble(-0.5, 0.5), RandomUtil.nextBetweenDouble(-0.5, 0.5));

				particle.spawn(clone, 0, 0, 0, 1, 0, 1, null);
			}

			sound.play(location);
		}
	}

	/**
	 * @see Ore#getInitialMaterial()
	 */
	@Override
	public CompMaterial getInitialMaterial() {
		return CompMaterial.GOLD_ORE;
	}
}
