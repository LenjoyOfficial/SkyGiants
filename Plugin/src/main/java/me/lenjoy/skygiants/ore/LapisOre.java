package me.lenjoy.skygiants.ore;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.MathUtil;
import org.mineacademy.fo.RandomUtil;
import org.mineacademy.fo.SerializeUtil;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.collection.SerializedMap;
import org.mineacademy.fo.model.Replacer;
import org.mineacademy.fo.remain.CompMaterial;
import org.mineacademy.fo.remain.CompParticle;

/**
 * A lapis lazuli ore that gives a random potion effect to the player
 */
final class LapisOre extends Ore {

	/**
	 * The potion effects to choose from for the player
	 */
	private List<NamedPotionEffect> potionEffects;

	/**
	 * The message to notify the player about the potion effect
	 */
	private String message;

	private String sound;

	LapisOre() {
		super("Lapis_Ore");

		addMaterial(CompMaterial.LAPIS_ORE);
	}

	/**
	 * @see Ore#onLoadOre()
	 */
	@Override
	public void onLoadOre() {
		potionEffects = new ArrayList<>();

		final SerializedMap map = getMap("Allowed_Potion_Effects");

		for (final Map.Entry<String, Object> entry : map.entrySet()) {
			final String[] split = StringUtils.splitByWholeSeparator(entry.getValue().toString(), ", ");
			Valid.checkBoolean(split.length == 4, "Malformed potion at " + entry.getKey());

			potionEffects.add(new NamedPotionEffect(SerializeUtil.deserialize(PotionEffectType.class, entry.getKey()), split));
		}

		this.message = getString("Message");
		this.sound = getString("Sound");
	}

	/**
	 * @see me.lenjoy.skygiants.ore.Ore#onBreak(org.bukkit.entity.Player, org.bukkit.Location)
	 */
	@Override
	public void onBreak(final Player player, final Location location) {
		final NamedPotionEffect effect = RandomUtil.nextItem(potionEffects);
		final Color color = SkyGiantsPlugin.getCompatibility().getPotionColor(effect.type);

		final int amplifier = RandomUtil.nextInt(effect.maxAmplifier);
		final int duration = RandomUtil.nextBetween(effect.minDuration, effect.maxDuration);

		final String message = Replacer.replaceArray(this.message,
				"potionEffect", effect.displayName,
				"seconds", duration,
				"amplifier", amplifier + 1,
				"romanAmplifier", MathUtil.toRoman(amplifier + 1));

		player.addPotionEffect(new PotionEffect(effect.type, duration * 20, amplifier, true));
		Common.tell(player, message);

		SkyGiantsPlugin.getCompatibility().playSound(null, location, sound);

		for (int i = 0; i < 20; i++) {
			final Location newLocation = location.clone().add(Math.random() - 0.5, Math.random() - 0.5, Math.random() - 0.5);

			CompParticle.SPELL_MOB.spawn(newLocation, color, 1);
		}
	}

	/**
	 * @see Ore#getInitialMaterial()
	 */
	@Override
	public CompMaterial getInitialMaterial() {
		return CompMaterial.LAPIS_ORE;
	}

	/**
	 * A simple wrapper for potion effects with ranged duration and amplifier and a custom display name
	 */
	private static class NamedPotionEffect {
		private final PotionEffectType type;
		private final String displayName;

		private final int maxAmplifier, minDuration, maxDuration;

		NamedPotionEffect(final PotionEffectType type, final String[] split) {
			this.type = type;
			this.displayName = split[0];

			this.maxAmplifier = Integer.parseInt(split[1]);
			this.minDuration = Integer.parseInt(split[2]);
			this.maxDuration = Integer.parseInt(split[3]);
		}
	}
}
