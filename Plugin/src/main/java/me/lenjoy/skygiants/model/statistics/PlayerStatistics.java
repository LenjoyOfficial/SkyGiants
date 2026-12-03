package me.lenjoy.skygiants.model.statistics;

import org.mineacademy.fo.collection.SerializedMap;
import org.mineacademy.fo.model.ConfigSerializable;

import lombok.Getter;

@Getter
public final class PlayerStatistics implements ConfigSerializable {

	private int rating;

	private int gamesPlayed;
	private int kills;
	private int deaths;

	public void increaseGamesPlayed() {
		this.gamesPlayed++;
	}

	public void increaseKills() {
		this.kills++;
	}

	public void increaseDeaths() {
		this.deaths++;
	}

	@Override
	public SerializedMap serialize() {
		final SerializedMap map = new SerializedMap();
		map.put("Rating", this.rating);

		map.put("Games_Played", this.gamesPlayed);
		map.put("Kills", this.kills);
		map.put("Deaths", this.deaths);

		return map;
	}

	public static PlayerStatistics deserialize(SerializedMap map) {
		final PlayerStatistics stats = new PlayerStatistics();

		stats.rating = map.getInteger("Rating", 1000);

		stats.gamesPlayed = map.getInteger("Games_Played", 0);
		stats.kills = map.getInteger("Kills", 0);
		stats.deaths = map.getInteger("Deaths", 0);

		return stats;
	}
}
