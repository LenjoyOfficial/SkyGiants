package me.lenjoy.skygiants.model.ore;

import java.util.ArrayList;
import java.util.List;

import me.lenjoy.skygiants.model.ArenaPlayer;
import me.lenjoy.skygiants.util.Constants;
import org.bukkit.Location;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.RandomUtil;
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
	private List<WeightedItem<ItemStack>> drops;

	private SimpleSound sound;
	private CompParticle particle;

	GoldOre() {
		super("Gold_Ore");

		addMaterial(CompMaterial.GOLD_ORE);
	}

	/**
	 * @see Ore#onLoadOre()
	 */
	@Override
	protected void onLoadOre() {
		this.creeperChance = getDouble("Creeper_Chance");

		drops = new ArrayList<>();
		parseItems("Possible_Drops", drops);

		this.itemAmount = getInteger("Item_Amount");
		this.creeperSound = getSound("Creeper_Sound");

		this.particle = CompParticle.valueOf(getString("Particle"));
		this.sound = getSound("Sound");
	}

	/**
	 * @see Ore#onBreak(org.bukkit.entity.Player, org.bukkit.Location)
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
				final ItemStack item = WeightedItem.nextItem(drops);

				if (item != null)
					player.getWorld().dropItem(location, item);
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
