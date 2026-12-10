package me.lenjoy.skygiants.model;

import java.util.Collection;

import org.bukkit.potion.PotionEffect;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.collection.SerializedMap;
import org.mineacademy.fo.collection.StrictMap;
import org.mineacademy.fo.debug.LagCatcher;
import org.mineacademy.fo.remain.CompColor;
import org.mineacademy.fo.settings.ConfigItems;
import org.mineacademy.fo.settings.YamlConfig;

import lombok.Getter;

public class SGTeam extends YamlConfig {

	/**
	 * The team instances
	 */
	private static final ConfigItems<SGTeam> teams = ConfigItems.fromFolder("teams", SGTeam.class);

	/**
	 * The color of this team
	 */
	@Getter
	private CompColor color;

	/**
	 * The beast rewards for this team stored for each arena
	 */
	private final StrictMap<String, PotionEffect> beastRewards = new StrictMap<>();

	/**
	 * Creates a new team with the given name
	 *
	 * @param name
	 */
	private SGTeam(final String name) {
		loadConfiguration(NO_DEFAULT, "teams/" + name + ".yml");
	}

	@Override
	protected void onLoad() {
		this.color = CompColor.fromName(getString("Color"));
	}

	/**
	 * @return This team's colored name
	 */
	public final String getColoredName() {
		return color.getChatColor() + getName();
	}

	@Override
	public final boolean equals(final Object o) {
		return o instanceof SGTeam && (this == o || getName().equals(((SGTeam) o).getName()));
	}

	// -----------------------------------------------------------------------------------
	// Serialization
	// -----------------------------------------------------------------------------------

	/**
	 * @see YamlConfig#saveToMap()
	 */
	@Override
	public SerializedMap saveToMap() {
		return SerializedMap.ofArray(
				"Color", color
		);
	}

	// --------------------------------------------------------------------------
	// Accessing teams
	// --------------------------------------------------------------------------

	/**
	 * Tries to find the team with the given name
	 *
	 * @param name
	 * @return the team, or null if not found
	 */
	public static SGTeam findTeam(final String name) {
		return teams.findItem(name);
	}

	/**
	 * @return A list of all the registered teams
	 */
	public static Collection<SGTeam> getTeams() {
		return teams.getItems();
	}

	/**
	 * Registers the teams from the teams/ folder
	 */
	public static void registerTeams() {
		LagCatcher.start("teams");

		teams.loadItems();

		LagCatcher.end("teams", 0, "Registered " + Common.plural(teams.getItems().size(), "team") + " in {time}ms!");
	}
}
