package me.lenjoy.skygiants.settings.template;

import java.util.Collections;
import java.util.List;

import org.mineacademy.fo.Common;
import org.mineacademy.fo.collection.SerializedMap;
import org.mineacademy.fo.menu.button.Button;
import org.mineacademy.fo.menu.model.InventoryDrawer;
import org.mineacademy.fo.model.MenuTemplate;

/**
 * The template for menus that list the arena groups
 */
public final class GroupTemplate extends MenuTemplate {
	public GroupTemplate(final SerializedMap map) {
		super(map);
	}

	/**
	 * Adds the available groups into the drawer
	 *
	 * @param drawer
	 * @param buttons
	 */
	public void fillGroups(final InventoryDrawer drawer, final List<Button> buttons) {
		fillInventory(drawer, 'G', Common.convert(buttons, Button::getItem));
	}

	/**
	 * Puts the switch button into the drawer
	 *
	 * @param drawer
	 * @param button the switch button
	 */
	public void addEditButton(final InventoryDrawer drawer, final Button button) {
		fillInventory(drawer, 'E', Collections.singletonList(button.getItem()));
	}
}
