package me.lenjoy.skygiants.menu;

import java.util.ArrayList;
import java.util.List;

import me.lenjoy.skygiants.model.ArenaRegistry;
import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaGroup;
import me.lenjoy.skygiants.settings.Menus;
import me.lenjoy.skygiants.settings.template.GroupTemplate;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.PlayerUtil;
import org.mineacademy.fo.menu.Menu;
import org.mineacademy.fo.menu.button.Button;
import org.mineacademy.fo.menu.model.InventoryDrawer;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.model.Replacer;
import org.mineacademy.fo.remain.CompMaterial;

import lombok.AllArgsConstructor;

public final class GroupsMenu extends Menu {
	private final GroupTemplate template;
	private ViewMode mode;

	private final List<Button> buttons = new ArrayList<>();

	private final Button switchButton;

	/**
	 * Creates a new group list with the given view mode
	 *
	 * @param mode
	 */
	public GroupsMenu(final Menu parent, final ViewMode mode) {
		super(parent);

		template = GroupTemplate.getInstance();
		this.mode = mode;

		setTitle(Menus.Groups.INVENTORY_TITLE);
		setSize(template.getInventorySize());

		for (final ArenaGroup group : ArenaRegistry.getGroups())
			buttons.add(new GroupButton(group));

		switchButton = new SwitchButton();
	}

	@Override
	protected void onPreDisplay(final InventoryDrawer drawer) {
		template.fillGroups(drawer, buttons);
		template.addConstantItems(drawer);

		if (mode != ViewMode.ARENA_CHANGING && PlayerUtil.hasPerm(getViewer(), "skygiants.admin"))
			template.addEditButton(drawer, switchButton);
	}

	@Override
	protected List<Button> getButtonsToAutoRegister() {
		return buttons;
	}

	@Override
	protected int getReturnButtonPosition() {
		final List<Integer> slots = template.getSlots('B');

		return !slots.isEmpty() ? slots.get(0) : super.getReturnButtonPosition();
	}

	/**
	 * A button for displaying an arena group
	 */
	@AllArgsConstructor
	private final class GroupButton extends Button {
		private final ArenaGroup group;

		@Override
		public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
			switch (mode) {
				case EDITING:
					new GroupEditorMenu(GroupsMenu.this, group).displayTo(player, false);
					break;

				case ARENA_CHANGING:
					final Arena arena = SGPlayer.getArena(player);

					arena.setGroup(group);
					arena.openEditorMenu(player);
			}
		}

		@Override
		public ItemStack getItem() {
			int arenas = 0;

			for (final Arena arena : group.getRegisteredArenas())
				if (arena.isWaiting() || arena.isStarting())
					arenas++;

			final int finalArenas = arenas;

			return Menus.Groups.GROUP_ITEM
					.replaceVariables(
							line -> Replacer.replaceArray(line,
									"name", group.getName(),
									"description", String.join("\n", group.getDescription()),
									"arenas", finalArenas,
									"tooltip", String.join("\n",
											mode == ViewMode.BROWSING ? Menus.Groups.TOOLTIP_BROWSING :
													mode == ViewMode.EDITING ? Menus.Groups.TOOLTIP_EDITING :
															Menus.Groups.TOOLTIP_ARENA_CHANGING)))
					.make();
		}
	}

	/**
	 * The button for switching between browsing and editing view mode
	 */
	private final class SwitchButton extends Button {

		@Override
		public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
			if (mode == ViewMode.BROWSING)
				mode = ViewMode.EDITING;
			else
				mode = ViewMode.BROWSING;

			restartMenu();
		}

		@Override
		public ItemStack getItem() {
			return ItemCreator.of(CompMaterial.EMERALD, "&aSwitch Modes",
							"",
							"&eClick to switch to &l" + (mode == ViewMode.BROWSING ? "Editing" : "Browsing") + " Mode&e!")
					.makeMenuTool();
		}
	}

	public enum ViewMode {
		/**
		 * If the player opened the menu from /skygiants arenas
		 */
		BROWSING,

		/**
		 * If the player wants to edit a group's settings
		 */
		EDITING,

		/**
		 * If the player wants to change a group of an arena
		 */
		ARENA_CHANGING
	}
}
