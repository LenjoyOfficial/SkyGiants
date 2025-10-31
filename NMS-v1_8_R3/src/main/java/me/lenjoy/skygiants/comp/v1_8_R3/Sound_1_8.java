package me.lenjoy.skygiants.comp.v1_8_R3;

import lombok.Getter;

/**
 * An enum with the missing sounds in 1.8 Minecraft because the bukkit Sound
 * didn't contain all of them.
 * <p>
 * Sources:
 * <br><a href="https://www.minecraftforum.net/forums/mapping-and-modding-java-edition/mapping-and-modding-tutorials/2213619-1-8-all-playsound-sound-arguments">1.8 sound names</a>
 */
public enum Sound_1_8 {

	ELDER_GUARDIAN_HIT("mob.guardian.elder.hit", "ENTITY_ELDER_GUARDIAN_HURT"),
	ELDER_GUARDIAN_IDLE("mob.guardian.elder.idle", "ENTITY_ELDER_GUARDIAN_AMBIENT"),
	ELDER_GUARDIAN_DEATH("mob.guardian.elder.death", "ENTITY_ELDER_GUARDIAN_DEATH"),
	GUARDIAN_HIT("mob.guardian.hit", "ENTITY_GUARDIAN_HURT"),
	GUARDIAN_IDLE("mob.guardian.idle", "ENTITY_GUARDIAN_AMBIENT"),
	GUARDIAN_DEATH("mob.guardian.death", "ENTITY_GUARDIAN_DEATH"),
	GUARDIAN_LAND_HIT("mob.guardian.land.hit", "ENTITY_GUARDIAN_HURT_LAND"),
	GUARDIAN_LAND_IDLE("mob.guardian.land.idle", "ENTITY_GUARDIAN_AMBIENT_LAND"),
	GUARDIAN_LAND_DEATH("mob.guardian.land.death", "ENTITY_GUARDIAN_DEATH_LAND"),
	GUARDIAN_CURSE("mob.guardian.curse", "ENTITY_ELDER_GUARDIAN_CURSE"),
	GUARDIAN_ATTACK("mob.guardian.curse", "ENTITY_ELDER_GUARDIAN_CURSE"),
	GUARDIAN_FLOP("mob.guardian.flop", "ENTITY_GUARDIAN_FLOP"),
	HORSE_FED("eating", "ENTITY_HORSE_EAT"),
	MUSIC_CREATIVE("music.game.creative", "MUSIC_CREATIVE"),
	MUSIC_CREDITS("music.game.end.credits", "MUSIC_CREDITS"),
	MUSIC_DRAGON("music.game.end.dragon", "MUSIC_DRAGON"),
	MUSIC_END("music.game.end", "MUSIC_END"),
	MUSIC_GAME("music.game", "MUSIC_GAME"),
	MUSIC_MENU("music.menu", "MUSIC_MENU"),
	MUSIC_NETHER("music.game.nether", "MUSIC_NETHER"),
	POTION_SPLASH("game.potion.smash", "ENTITY_SPLASH_POTION_BREAK"),
	RABBIT_HURT("mob.rabbit.hurt", "ENTITY_RABBIT_HURT"),
	RABBIT_IDLE("mob.rabbit.idle", "ENTITY_RABBIT_AMBIENT"),
	RABBIT_HOP("mob.rabbit.hop", "ENTITY_RABBIT_JUMP"),
	RABBIT_DEATH("mob.rabbit.death", "ENTITY_RABBIT_DEATH"),
	RECORD_11("records.11", "RECORD_11"),
	RECORD_13("records.13", "RECORD_13"),
	RECORD_BLOCKS("records.blocks", "RECORD_BLOCKS"),
	RECORD_CAT("records.cat", "RECORD_CAT"),
	RECORD_CHIRP("records.chirp", "RECORD_CHIRP"),
	RECORD_FAR("records.far", "RECORD_FAR"),
	RECORD_MALL("records.mall", "RECORD_MALL"),
	RECORD_MELLOHI("records.mellohi", "RECORD_MELLOHI"),
	RECORD_STAL("records.stal", "RECORD_STAL"),
	RECORD_STRAD("records.strad", "RECORD_STRAD"),
	RECORD_WAIT("records.wait", "RECORD_WAIT"),
	RECORD_WARD("records.ward", "RECORD_WARD"),
	THORNS("damage.thorns", "ENCHANT_THORNS_HIT"),
	;

	private static final Sound_1_8[] values = values();

	/**
	 * The name in vanilla Minecraft
	 */
	@Getter
	private final String minecraftName;

	/**
	 * Names in newer Bukkit versions
	 */
	private final String[] bukkitNames;

	Sound_1_8(final String minecraftName, final String... bukkitNames) {
		this.minecraftName = minecraftName;
		this.bukkitNames = bukkitNames;
	}

	/**
	 * Converts the string into a compatible Sound
	 *
	 * @param name
	 * @return
	 */
	public static Sound_1_8 convert(final String name) {
		Sound_1_8 converted = null;

		find:
		for (final Sound_1_8 sound : values)
			for (final String bukkitName : sound.bukkitNames)
				if (bukkitName.equalsIgnoreCase(name)) {
					converted = sound;

					break find;
				}

		return converted;
	}
}
