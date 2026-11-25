package me.lenjoy.skygiants.settings;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import me.lenjoy.skygiants.settings.actionbar.ActionBarElement;
import org.mineacademy.fo.annotation.AutoRegister;
import org.mineacademy.fo.settings.YamlConfig;

import lombok.Getter;

@AutoRegister
public final class ActionBar extends YamlConfig {

	public static String PLAYER_BAR_SEPARATOR;
	public static final List<ActionBarElement> PLAYER_BAR_ELEMENTS = new ArrayList<>();

	@Getter
	private static final ActionBar instance = new ActionBar();

	private ActionBar() {
		loadConfiguration("actionbar.yml");
	}

	@Override
	protected void onLoad() {
		PLAYER_BAR_SEPARATOR = getString("Separator");

		ActionBarElement.reloadElements();
		PLAYER_BAR_ELEMENTS.clear();

		for (final Map.Entry<String, Object> entry : getMap("Elements").entrySet()) {
			final String element = entry.getKey();

			PLAYER_BAR_ELEMENTS.add(ActionBarElement.getElement(element));
		}
	}
}
