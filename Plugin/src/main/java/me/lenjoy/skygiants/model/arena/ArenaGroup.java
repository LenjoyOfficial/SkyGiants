package me.lenjoy.skygiants.model.arena;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import me.lenjoy.skygiants.settings.Defaults;
import org.mineacademy.fo.TimeUtil;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.collection.SerializedMap;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.model.SimpleTime;
import org.mineacademy.fo.settings.YamlConfig;

import lombok.Getter;
import lombok.Setter;

/**
 * A group of arenas that defines their size and the times of their games
 */
public final class ArenaGroup extends YamlConfig {

	/**
	 * The registered arenas
	 */
	private final List<Arena> arenas = new ArrayList<>();

	/**
	 * The description of this group
	 */
	@Getter
	private List<String> description;

	/**
	 * How many players can fit into one team?
	 */
	@Getter
	@Setter
	private int teamSize;

	/**
	 * Minimum players required to start the game
	 */
	@Getter
	@Setter
	private int minPlayers;

	/**
	 * The amount of gold players get every second
	 */
	@Getter
	@Setter
	private int goldsPerSecond;

	/**
	 * The time between a beast's death and the next beast's spawn
	 */
	@Getter
	@Setter
	private int timeBetweenBeasts;

	/**
	 * The starter items for the players at the beginning of a game
	 */
	private final List<ItemCreator> startingKit = new ArrayList<>();

	// Health -----------------------------------------------------------

	/**
	 * The team giants' starting health
	 */
	@Getter
	@Setter
	private int giantHealth;

	/**
	 * The beasts' health
	 */
	@Getter
	@Setter
	private int beastHealth;

	// Warmup settings ---------------------------------------------------

	/**
	 * Should there be warmup before the fight?
	 */
	@Getter
	@Setter
	private boolean warmupEnabled;

	/**
	 * The duration of the warmup
	 */
	@Getter
	@Setter
	private int warmupLength;

	/**
	 * Display borders for every team island during warmup?
	 */
	@Setter
	private boolean bordersDuringWarmup;

	/**
	 * Should players be able to attack other teams during warmup?
	 */
	@Setter
	private boolean pvpDuringWarmup;

	// Ingame settings ---------------------------------------------------

	/**
	 * The duration of the game after the warmup
	 */
	@Getter
	@Setter
	private int gameLength;

	/**
	 * Creates a new arena group from the given name
	 *
	 * @param name
	 */
	private ArenaGroup(final String name) {
		setHeader("", "Arena Group configuration file for " + name, "");
		loadConfiguration(NO_DEFAULT, "arenagroups/" + name + ".yml");
	}

	/**
	 * @see org.mineacademy.fo.settings.YamlConfig#onLoad()
	 */
	@Override
	protected void onLoad() {
		setPathPrefix(null);

		description = getStringList("Description");

		teamSize = getInteger("Team_Size", 6);
		minPlayers = getInteger("Minimum_Players", 2);
		goldsPerSecond = getInteger("Golds_Per_Second", 2);
		timeBetweenBeasts = (int) getTime("Time_Between_Beasts", SimpleTime.from("1 minute")).getTimeSeconds();
		giantHealth = getInteger("Giant_Health", 850);
		beastHealth = getInteger("Beast_Health", 450);

		startingKit.clear();

		if (isSet("Starting_Kit"))
			for (final String key : getMap("Starting_Kit").keySet())
				startingKit.add(getItemCreator("Starting_Kit." + key).unbreakable(true));
		else
			startingKit.addAll(Defaults.STARTING_KIT);

		setPathPrefix("Warmup");

		warmupEnabled = getBoolean("Enabled", true);
		warmupLength = (int) getTime("Length", SimpleTime.from("1 minute 30 seconds")).getTimeSeconds();
		bordersDuringWarmup = getBoolean("Borders_For_Teams", true);
		pvpDuringWarmup = getBoolean("PvP", false);

		setPathPrefix("Game");

		gameLength = (int) getTime("Length", SimpleTime.from("10 minutes")).getTimeSeconds();

		setPathPrefix(null);
	}

	@Override
	public boolean equals(final Object obj) {
		return obj instanceof ArenaGroup && getName().equals(((ArenaGroup) obj).getName());
	}

	/**
	 * Returns an unmodifiable list of the starter items
	 *
	 * @return
	 */
	public List<ItemCreator> getStartingKit() {
		return Collections.unmodifiableList(startingKit);
	}

	/**
	 * Display borders for every team island while warmup?
	 *
	 * @return
	 */
	public boolean addBordersOnWarmup() {
		return bordersDuringWarmup;
	}

	/**
	 * Should players be able to attack other teams during warmup?
	 *
	 * @return
	 */
	public boolean canPvPDuringWarmup() {
		return pvpDuringWarmup;
	}

	// ------------------------------------------------------------------------------
	// Arena registry
	// ------------------------------------------------------------------------------

	/**
	 * Registers a new arena into this group
	 *
	 * @param arena
	 */
	public void registerArena(final Arena arena) {
		arenas.add(arena);
	}

	/**
	 * Removes the given arena from this group
	 *
	 * @param arena
	 */
	public void unregisterArena(final Arena arena) {
		Valid.checkBoolean(!arena.hasStarted() && arena.getPlayingPlayers().isEmpty(), "Attempt to remove arena " + arena.getName() + " with players");

		arena.stopArena(true);
		arena.getWorldController().restoreWorld();
		arena.getSettings().deleteFile();
		arenas.remove(arena);
	}

	/**
	 * @return An unmodifiable view of this group's registered arenas
	 */
	public List<Arena> getRegisteredArenas() {
		return Collections.unmodifiableList(arenas);
	}

	/**
	 * @return A new list containing the arenas of this group that haven't started and
	 * their lobby isn't full yet
	 */
	public List<Arena> getAvailableArenas() {
		final List<Arena> available = new ArrayList<>(arenas);

		available.removeIf(arena -> (!arena.isWaiting() && !arena.isStarting()) || arena.getPlayingPlayers().size() >= arena.getGroup().getTeamSize() * arena.getSettings().getTeams().size());

		return available;
	}

	// ------------------------------------------------------------------------------
	// Serializing
	// ------------------------------------------------------------------------------

	/**
	 * @see org.mineacademy.fo.settings.YamlConfig#saveToMap()
	 */
	@Override
	public SerializedMap saveToMap() {
		final SerializedMap starterMap = new SerializedMap();
		int index = 0;

		for (final ItemCreator builder : this.startingKit)
			starterMap.put(index++ + "", builder);

		return SerializedMap.ofArray("Team_Size", teamSize,
				"Minimum_Players", minPlayers,
				"Golds_Per_Second", goldsPerSecond,
				"Time_Between_Beasts", TimeUtil.formatTimeGeneric(timeBetweenBeasts),
				"Giant_Health", giantHealth,
				"Beast_Health", beastHealth,
				"Starting_Kit", starterMap,

				"Warmup.Enabled", warmupEnabled,
				"Warmup.Length", TimeUtil.formatTimeGeneric(warmupLength),
				"Warmup.Borders_For_Teams", bordersDuringWarmup,
				"Warmup.PvP", pvpDuringWarmup,

				"Game.Length", TimeUtil.formatTimeGeneric(gameLength));
	}
}
