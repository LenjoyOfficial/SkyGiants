package me.lenjoy.skygiants.model;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.SerializeUtil;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.model.SimpleHologram;

import lombok.Getter;

/**
 * A location with a hologram that displays information about it
 */
public final class VisualizedLocation {

	/**
	 * An empty location in case a visualized location is constructed without location
	 */
	private static final Location EMPTY_LOCATION = new Location(Bukkit.getWorlds().get(0), 0, 0, 0);

	/**
	 * The hologram lines
	 */
	private final String[] lore;

	/**
	 * The location
	 */
	@Getter
	private Location location;

	/**
	 * The hologram at the location, null when an arena is not being edited
	 */
	private LocationHologram hologram;

	/**
	 * Creates a new visualized location
	 *
	 * @param location the initial location, can be null
	 * @param lore     the hologram's lore
	 */
	public VisualizedLocation(final Location location, final String... lore) {
		this.location = location;
		this.lore = lore;
	}

	// -----------------------------------------------------------------------------------
	// Hologram management
	// -----------------------------------------------------------------------------------

	/**
	 * Updates the location and teleports the hologram there if it's shown
	 *
	 * @param newLocation
	 */
	public void setLocation(final Location newLocation) {
		this.location = newLocation;

		if (hologram != null)
			//DHAPI.moveHologram(hologram, newLocation);
			hologram.teleport(newLocation);
	}

	/**
	 * Spawns this hologram, throwing an error if the location is still null or
	 * the hologram is already spawned
	 */
	public void spawnHologram() {
		Valid.checkNotNull(location, "Location is not set");
		Valid.checkBoolean(hologram == null, "Location " + Common.shortLocation(location) + " is already being visualized");

		//hologram = DHAPI.createHologram(UUID.randomUUID().toString(), location != null ? location.clone().add(0, 0.5, 0) : EMPTY_LOCATION, false, lore);
		hologram = new LocationHologram(this.lore);
		hologram.spawn();
	}

	/**
	 * Removes the hologram, doing nothing if it's not yet spawned. This location
	 * can be reshown with {@link #spawnHologram()}
	 */
	public void removeHologram() {
		if (hologram != null) {
			hologram.remove();
			hologram = null;
		}
	}

	@Override
	public String toString() {
		return location == null ? null : SerializeUtil.serializeLocD(location);
	}

	/**
	 * A hologram for a location that has a small armor stand as base entity
	 */
	private final class LocationHologram extends SimpleHologram {
		private LocationHologram(final String... lore) {
			super(Common.getOrDefault(location, EMPTY_LOCATION));

			setLore(lore);
		}

		/**
		 * @see org.mineacademy.fo.model.SimpleHologram#createEntity()
		 */
		@Override
		protected Entity createEntity() {
			final ArmorStand stand = location.getWorld().spawn(location, ArmorStand.class);

			stand.setSmall(true);
			stand.setVisible(false);
			stand.setMarker(true);

			return stand;
		}
	}
}
