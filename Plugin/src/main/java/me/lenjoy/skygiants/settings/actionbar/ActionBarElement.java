package me.lenjoy.skygiants.settings.actionbar;

import me.lenjoy.skygiants.model.arena.Arena;
import org.bukkit.entity.Player;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.collection.StrictSet;
import org.mineacademy.fo.settings.YamlConfig;

public abstract class ActionBarElement extends YamlConfig {

	private static final StrictSet<ActionBarElement> elements = new StrictSet<>();

	private static final LandStateElement LAND_STATE = new LandStateElement();
	private static final PlayerGoldElement PLAYER_GOLD = new PlayerGoldElement();

	/**
	 * The config name of this element
	 */
	private final String name;

	/**
	 * The format of this element with replaceable variables to be displayed in the actionbar
	 */
	protected String format;

	protected ActionBarElement(final String name) {
		this.name = name;

		setPathPrefix("Elements." + name);
		loadConfiguration("actionbar.yml");

		elements.add(this);
	}

	/**
	 * @see YamlConfig#onLoad()
	 */
	@Override
	protected void onLoad() {
		if (!isSet(""))
			return;

		this.format = getString("Format");

		try {
			this.onLoadElement();

		} catch (final Exception e) {
			Common.error(e, "Error while reloading element " + this.name);
		}
	}

	@Override
	public boolean equals(final Object obj) {
		return obj instanceof ActionBarElement && name.equals(((ActionBarElement) obj).name);
	}

	/**
	 * Called when (re)loading this element
	 */
	protected void onLoadElement() {
	}

	/**
	 * Returns this element with variables replaced for the given player
	 *
	 * @param player
	 * @param arena
	 * @return
	 */
	public abstract String formatForPlayer(Player player, final Arena arena);

	// -----------------------------------------------------------------------------------
	// Static
	// -----------------------------------------------------------------------------------

	/**
	 * Finds the action bar element with the given name
	 *
	 * @param name
	 * @return
	 */
	public static ActionBarElement getElement(final String name) {
		for (final ActionBarElement element : elements)
			if (element.name.equals(name))
				return element;

		return null;
	}

	/**
	 * Registers a new action bar element
	 *
	 * @param element
	 */
	public static void registerElement(final ActionBarElement element) {
		for (final ActionBarElement other : elements)
			Valid.checkBoolean(!other.getName().equals(element.getName()), "Action bar element with name " + other.getName() + " already exists");

		elements.add(element);
	}

	/**
	 * Reloads all registered elements
	 */
	public static void reloadElements() {
		for (final ActionBarElement element : elements)
			element.reload();
	}
}
