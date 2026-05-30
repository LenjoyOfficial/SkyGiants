package me.lenjoy.skygiants.model;

import org.apache.commons.lang3.StringUtils;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TeamLocationType {
	GIANT("Giant_Location", "{name} Team\n&2Giant Location"),
	SHOP("Shop_Location", "{name} Team\n&eShop Villager"),
	BORDER_CENTER("Border_Center", "{name} Team\n&fBorder Center");

	private final String path;
	private final String lore;

	/**
	 * Returns the hologram lore with {name} replaced with the team's name
	 *
	 * @param team
	 * @return
	 */
	public String[] getLoreForTeam(final ArenaTeam team) {
		return StringUtils.splitPreserveAllTokens(lore.replace("{name}", team.getColoredName()), '\n');
	}
}
