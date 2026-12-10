package me.lenjoy.skygiants.model.arena;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import me.lenjoy.skygiants.SkyGiantsPlugin;
import me.lenjoy.skygiants.model.ArenaLocationType;
import me.lenjoy.skygiants.model.SGTeam;
import me.lenjoy.skygiants.model.TeamLocationType;
import me.lenjoy.skygiants.model.VisualizedLocation;
import me.lenjoy.skygiants.util.ArenaUtil;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.SerializeUtil;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.collection.SerializedMap;
import org.mineacademy.fo.collection.StrictMap;
import org.mineacademy.fo.model.ConfigSerializable;
import org.mineacademy.fo.remain.CompGameRule;
import org.mineacademy.fo.remain.CompParticle;
import org.mineacademy.fo.remain.Remain;
import org.mineacademy.fo.settings.YamlConfig;
import org.mineacademy.fo.visual.VisualizedRegion;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;

/**
 * The arena settings class that contains the basic arena data and its teams' settings
 */
public class ArenaSettings extends YamlConfig {

	private final Arena arena;

	/**
	 * Has the whole arena been configured?
	 */
	@Getter
	private boolean isSetup;

	/**
	 * The waiting lobby, beast and spectator spawn locations
	 */
	private final StrictMap<ArenaLocationType, VisualizedLocation> arenaLocations = new StrictMap<>();

	/**
	 * The arena region, players can't build or break outside
	 */
	@Getter
	private VisualizedRegion arenaRegion;

	/**
	 * The center region where players can't break blocks
	 */
	@Getter
	private VisualizedRegion centerRegion;

	/**
	 * The waiting lobby region where players wait for the game to start
	 */
	@Getter
	private VisualizedRegion waitingRegion;

	/**
	 * The settings for each team in this arena
	 */
	private final List<TeamSettings> teamSettings = new ArrayList<>();

	protected ArenaSettings(final Arena arena) {
		this.arena = arena;

		loadConfiguration(NO_DEFAULT, "arenas/" + arena.getName() + ".yml");
		setHeader(Common.configLine(), "Arena Configuration File for " + arena.getName(), Common.configLine());
	}

	/**
	 * @see org.mineacademy.fo.settings.YamlConfig#onLoad()
	 */
	@Override
	protected void onLoad() {
		isSetup = getBoolean("Is_Set_Up", false);

		// Load the world if not loaded already
		final String worldName = getString("World");

		if (worldName != null) {
			final World world = SkyGiantsPlugin.getWorldManager().loadWorld(arena, worldName);

			world.setAutoSave(false);
			world.setKeepSpawnInMemory(false);
			world.setSpawnFlags(true, true);

			Remain.setGameRule(world, CompGameRule.MOB_GRIEFING, true);
			Remain.setGameRule(world, CompGameRule.SPAWN_MOBS, false);
			Remain.setGameRule(world, CompGameRule.ADVANCE_TIME, false);
			Remain.setGameRule(world, CompGameRule.ADVANCE_WEATHER, false);
			Remain.setGameRule(world, CompGameRule.SHOW_ADVANCEMENT_MESSAGES, false);

		} else
			isSetup = false;

		// Locations
		arenaLocations.override(ArenaLocationType.WAITING, createVisualizedArenaLocation(ArenaLocationType.WAITING));
		arenaLocations.override(ArenaLocationType.BEAST, createVisualizedArenaLocation(ArenaLocationType.BEAST));
		arenaLocations.override(ArenaLocationType.SPECTATOR, createVisualizedArenaLocation(ArenaLocationType.SPECTATOR));

		arenaRegion = get("Arena_Region", VisualizedRegion.class, new VisualizedRegion(null, null));
		arenaRegion.setFillWalls(true);
		arenaRegion.setParticle(CompParticle.FLAME);

		centerRegion = get("Center_Region", VisualizedRegion.class, new VisualizedRegion(null, null));
		centerRegion.setFillWalls(false);

		waitingRegion = get("Waiting_Region", VisualizedRegion.class, new VisualizedRegion(null, null));
		waitingRegion.setFillWalls(false);
		waitingRegion.setParticle(CompParticle.FIREWORKS_SPARK);

		teamSettings.clear();
		for (final Map.Entry<String, Object> entry : getMap("Teams").entrySet()) {
			final SGTeam team = SGTeam.findTeam(entry.getKey());

			if (team != null)
				teamSettings.add(new TeamSettings(team));
			else
				Common.warning("Couldn't find team " + entry.getKey() + " for arena " + arena.getName());
		}
		if (teamSettings.size() < 2)
			isSetup = false;

		arena.setState(isSetup ? Arena.ArenaState.WAITING : Arena.ArenaState.EDITING);
		setPathPrefix(null);
	}

	/*
	 * Displays a hologram at an arena location
	 */
	private VisualizedLocation createVisualizedArenaLocation(final ArenaLocationType type) {
		return new VisualizedLocation(SerializeUtil.deserializeLocationD(getString(type.getPath())), type.getLoreForArena(arena));
	}

	// ------------------------------------------------------------------------------
	// Basic settings
	// ------------------------------------------------------------------------------

	/**
	 * Updates if the arena has been set up
	 *
	 * @param setup
	 */
	public void setSetup(final boolean setup) {
		isSetup = setup;

		save();
	}

	// ------------------------------------------------------------------------------
	// Visualizing
	// ------------------------------------------------------------------------------

	/**
	 * Visualizes all the locations for the current editor of the arena
	 */
	public void startVisualizing() {
		checkBeingEdited("start visualizing");

		final Player editor = arena.getEditor().getPlayer().getPlayer();

		for (final VisualizedLocation location : arenaLocations.values())
			if (location.getLocation() != null)
				location.spawnHologram();

		if (arenaRegion.isWhole())
			arenaRegion.showParticles(editor);

		if (centerRegion.isWhole())
			centerRegion.showParticles(editor);

		if (waitingRegion.isWhole())
			waitingRegion.showParticles(editor);

		// Team locations
		for (final TeamSettings settings : teamSettings) {
			for (final VisualizedLocation location : settings.teamLocations.values())
				if (location.getLocation() != null)
					location.spawnHologram();

			for (final VisualizedLocation spawn : settings.spawns)
				// A spawn location must not be null
				spawn.spawnHologram();
		}
	}

	/**
	 * Removes the holograms displaying the locations from the editor
	 */
	public void stopVisualizing() {
		checkBeingEdited("stop visualizing");

		final Player editor = arena.getEditor().getPlayer().getPlayer();

		for (final VisualizedLocation location : arenaLocations.values())
			if (location.getLocation() != null)
				location.removeHologram();

		if (arenaRegion.canSeeParticles(editor))
			arenaRegion.hideParticles(editor);

		if (centerRegion.canSeeParticles(editor))
			centerRegion.hideParticles(editor);

		if (waitingRegion.canSeeParticles(editor))
			waitingRegion.hideParticles(editor);

		for (final TeamSettings settings : teamSettings) {
			for (final VisualizedLocation location : settings.teamLocations.values())
				if (location.getLocation() != null)
					location.removeHologram();

			for (final VisualizedLocation spawn : settings.spawns)
				// A spawn location must not be null
				spawn.removeHologram();
		}
	}

	// ------------------------------------------------------------------------------
	// Arena locations
	// ------------------------------------------------------------------------------

	/**
	 * Returns a clone of the game location of the given type, or null if not set
	 *
	 * @param type
	 * @return
	 */
	public Location getArenaLocation(final ArenaLocationType type) {
		final Location location = arenaLocations.get(type).getLocation();

		return location != null ? location.clone() : null;
	}

	/**
	 * Updates the given arena location
	 *
	 * @param type        the type of the location
	 * @param newLocation the new location, will be automatically centered before saving
	 */
	public final void setArenaLocation(final ArenaLocationType type, @NonNull Location newLocation) {
		checkBeingEdited("set arena location");

		final VisualizedLocation visualized = arenaLocations.get(type);

		newLocation = ArenaUtil.centerLocation(newLocation);
		visualized.setLocation(newLocation);

		save(type.getPath(), SerializeUtil.serializeLocD(newLocation));
	}

	// ------------------------------------------------------------------------------
	// Arena regions
	// ------------------------------------------------------------------------------

	/**
	 * Updates one of the arena region's corners based on the click type
	 *
	 * @param location
	 * @param click
	 */
	public void setArenaCorners(final Location location, final ClickType click) {
		checkBeingEdited("set arena corners");

		arenaRegion.setLocation(ArenaUtil.centerLocation(location), click);

		save("Arena_Region", arenaRegion);
	}

	/**
	 * Are both the arena corners set?
	 *
	 * @return
	 */
	public boolean isArenaRegionSet() {
		return arenaRegion.isWhole();
	}

	/**
	 * Updates one of the center region's corners based on the click type
	 *
	 * @param location
	 * @param click
	 */
	public void setCenterCorners(final Location location, final ClickType click) {
		checkBeingEdited("set center corners");

		centerRegion.setLocation(ArenaUtil.centerLocation(location), click);

		save("Center_Region", centerRegion);
	}

	/**
	 * Are both the center corners set?
	 *
	 * @return
	 */
	public boolean isCenterRegionSet() {
		return centerRegion.isWhole();
	}

	/**
	 * Updates one of the waiting region's corners based on the click type
	 *
	 * @param location
	 * @param click
	 */
	public void setWaitingCorners(final Location location, final ClickType click) {
		checkBeingEdited("set waiting corners");

		waitingRegion.setLocation(ArenaUtil.centerLocation(location), click);

		save("Waiting_Region", waitingRegion);
	}

	/**
	 * Deletes both corners of the waiting region
	 */
	public void clearWaitingCorners() {
		checkBeingEdited("clear waiting corners");

		waitingRegion.setPrimary(null);
		waitingRegion.setSecondary(null);
	}

	/**
	 * Are both the waiting corners set?
	 *
	 * @return
	 */
	public boolean isWaitingRegionSet() {
		return waitingRegion.isWhole();
	}

	// -----------------------------------------------------------------------------------
	// Team settings
	// -----------------------------------------------------------------------------------

	/**
	 * Returns a copy of the teams this arena has selected
	 *
	 * @return
	 */
	public List<SGTeam> getTeams() {
		return Common.convert(teamSettings, settings -> settings.team);
	}

	/**
	 * Returns an immutable list of the team spawn locations
	 *
	 * @param team the team from which to get the spawns
	 * @return
	 */
	public List<Location> getTeamSpawns(final SGTeam team) {
		return Common.convert(getTeamSettings(team).spawns, VisualizedLocation::getLocation);
	}

	/**
	 * Are there enough spawns in the given team to match the arena's team size?
	 *
	 * @param team
	 * @return
	 */
	public boolean areEnoughTeamSpawns(final SGTeam team) {
		return getTeamSettings(team).spawns.size() >= arena.getGroup().getTeamSize();
	}

	/**
	 * Adds a new spawn location for the given team
	 *
	 * @param team
	 * @param spawn the spawn location, will be automatically centered before saving
	 */
	public void addTeamSpawn(final SGTeam team, Location spawn) {
		checkBeingEdited("add team spawn");

		spawn = ArenaUtil.centerLocation(spawn);

		final TeamSettings settings = getTeamSettings(team);
		final VisualizedLocation visualized = settings.createVisualizedTeamSpawn(spawn);

		settings.spawns.add(visualized);
		visualized.spawnHologram();

		save("Teams." + team.getName(), settings);
	}

	/**
	 * Removes the given location from the team's spawns.
	 * Silently fails if the spawns don't contain the given location.
	 *
	 * @param team
	 * @param spawn the location to be removed, will be automatically centered before checking
	 */
	public void removeTeamSpawn(final SGTeam team, Location spawn) {
		checkBeingEdited("remove team spawn");

		final TeamSettings settings = getTeamSettings(team);
		VisualizedLocation visualized = null;

		spawn = ArenaUtil.centerLocation(spawn);

		for (final VisualizedLocation other : settings.spawns)
			if (other.getLocation().equals(spawn))
				visualized = other;

		if (visualized == null)
			return;

		visualized.removeHologram();
		settings.spawns.remove(visualized);

		save("Teams." + team.getName(), settings);
	}

	/**
	 * Returns a copy of the given type of team location
	 *
	 * @param team the team from which to get the location
	 * @param type
	 * @return
	 */
	public Location getTeamLocation(final SGTeam team, final TeamLocationType type) {
		final Location location = getTeamSettings(team).teamLocations.get(type).getLocation();

		return location != null ? location.clone() : null;
	}

	/**
	 * Updates the given team location
	 *
	 * @param team
	 * @param type        the type of the location
	 * @param newLocation the new location, will be automatically centered before saving
	 */
	public void setTeamLocation(final SGTeam team, final TeamLocationType type, Location newLocation) {
		checkBeingEdited("set team location");

		final TeamSettings settings = getTeamSettings(team);
		final VisualizedLocation visualized = settings.teamLocations.get(type);

		newLocation = ArenaUtil.centerLocation(newLocation);
		visualized.setLocation(newLocation);

		save("Teams." + team.getName(), settings);
	}

	/**
	 * Returns the size of the given team's border
	 *
	 * @param team
	 * @return
	 */
	public int getTeamBorderSize(final SGTeam team) {
		return getTeamSettings(team).borderSize;
	}

	/**
	 * Updates the border size for the given team
	 *
	 * @param team
	 * @param borderSize the radius of the border, must be >= 10 and <= 100
	 */
	public void setTeamBorderSize(final SGTeam team, final int borderSize) {
		checkBeingEdited("set border size");
		Valid.checkBoolean(Valid.isInRange(borderSize, 10, 100), "Border size must be between 10 and 100 (inclusive), got: " + borderSize);

		final TeamSettings settings = getTeamSettings(team);

		settings.borderSize = borderSize;

		save("Teams." + team.getName(), settings);
	}

	/**
	 * Checks if each of the settings for the given team is configured
	 *
	 * @param team
	 * @return
	 */
	public boolean isTeamCompleted(final SGTeam team) {
		for (final TeamLocationType type : TeamLocationType.values())
			if (getTeamLocation(team, type) == null)
				return false;

		return areEnoughTeamSpawns(team) && getTeamBorderSize(team) > 0;
	}

	/*
	 * Get the settings for the given team
	 */
	private TeamSettings getTeamSettings(final SGTeam team) {
		if (team == null)
			return null;

		for (final TeamSettings settings : teamSettings)
			if (settings.team.getName().equals(team.getName()))
				return settings;

		return null;
	}

	/*
	 * Helper method to make sure arena is being edited
	 */
	private void checkBeingEdited(final String method) {
		final Arena arena = this.arena;

		Valid.checkBoolean(arena.isBeingEdited(), "Arena " + arena.getName() + " must be in edit mode to " + method + ", but is in " + arena.getState().getName());
	}

	// -----------------------------------------------------------------------------------
	// Serializing
	// -----------------------------------------------------------------------------------

	@Override
	public SerializedMap saveToMap() {
		final SerializedMap map = SerializedMap.ofArray(
				"World", arenaRegion.getWorld().getName(),
				"Group", arena.getGroup().getName(),
				"Is_Set_Up", isSetup,
				"Waiting_Spawn", arenaLocations.get(ArenaLocationType.WAITING).toString(),
				"Beast_Spawn", arenaLocations.get(ArenaLocationType.BEAST).toString(),
				"Spectator_Spawn", arenaLocations.get(ArenaLocationType.SPECTATOR).toString(),
				"Arena_Region", arenaRegion,
				"Center_Region", centerRegion,
				"Waiting_Region", waitingRegion);

		final SerializedMap teams = new SerializedMap();

		for (final TeamSettings settings : teamSettings)
			teams.put(settings.team.getName(), settings);

		map.put("Teams", teams);

		return map;
	}

	// -----------------------------------------------------------------------------------
	// Classes
	// -----------------------------------------------------------------------------------

	/**
	 * Settings for a team
	 */
	@AllArgsConstructor(access = AccessLevel.PRIVATE)
	public final class TeamSettings implements ConfigSerializable {

		private final SGTeam team;

		/**
		 * The spawn locations
		 */
		private final List<VisualizedLocation> spawns = new ArrayList<>();

		/**
		 * The giant, shop and border center locations
		 */
		private final StrictMap<TeamLocationType, VisualizedLocation> teamLocations = new StrictMap<>();

		/**
		 * The size of the border when the game just started
		 */
		private int borderSize;

		/**
		 * Deserializes the team settings for the given team
		 *
		 * @param team
		 */
		private TeamSettings(final SGTeam team) {
			setPathPrefix("Teams." + team.getName());

			this.team = team;

			for (final String spawn : getStringList("Spawns"))
				spawns.add(createVisualizedTeamSpawn(SerializeUtil.deserializeLocationD(spawn)));

			teamLocations.put(TeamLocationType.GIANT, createVisualizedTeamLocation(TeamLocationType.GIANT));
			teamLocations.put(TeamLocationType.SHOP, createVisualizedTeamLocation(TeamLocationType.SHOP));
			teamLocations.put(TeamLocationType.BORDER_CENTER, createVisualizedTeamLocation(TeamLocationType.BORDER_CENTER));

			borderSize = getInteger("Border_Size");
		}

		/**
		 * Creates a visualizable version of the given spawn location
		 *
		 * @param spawn
		 * @return
		 */
		private VisualizedLocation createVisualizedTeamSpawn(final Location spawn) {
			return new VisualizedLocation(spawn, team.getColoredName() + " Team", "&bPlayer Spawn");
		}

		/**
		 * Creates a visualizable version of the given team location
		 *
		 * @param type the type of the location
		 * @return
		 */
		private VisualizedLocation createVisualizedTeamLocation(final TeamLocationType type) {
			return new VisualizedLocation(SerializeUtil.deserializeLocationD(getString(type.getPath())), type.getLoreForTeam(team));
		}

		@Override
		public SerializedMap serialize() {
			return SerializedMap.ofArray(
					"Spawns", Common.convert(spawns, spawn -> SerializeUtil.serializeLocD(spawn.getLocation())),
					"Giant_Location", teamLocations.get(TeamLocationType.GIANT).toString(),
					"Shop_Location", teamLocations.get(TeamLocationType.SHOP).toString(),
					"Border_Center", teamLocations.get(TeamLocationType.BORDER_CENTER).toString(),
					"Border_Size", borderSize
			);
		}
	}
}
