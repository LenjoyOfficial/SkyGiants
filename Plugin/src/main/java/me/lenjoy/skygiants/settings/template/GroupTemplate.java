package me.lenjoy.skygiants.settings.template;

import java.util.Collections;
import java.util.List;

import org.mineacademy.fo.Common;
import org.mineacademy.fo.annotation.AutoRegister;
import org.mineacademy.fo.menu.button.Button;
import org.mineacademy.fo.menu.model.InventoryDrawer;
import org.mineacademy.fo.model.MenuTemplate;

import lombok.Getter;

/**
 * The template for menus that list the arena groups
 */
@AutoRegister
public final class GroupTemplate extends MenuTemplate {

	@Getter
	private static final GroupTemplate instance = new GroupTemplate();

	private GroupTemplate() {
		super("menus.yml", "ArenaSelector.Groups.Template");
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
