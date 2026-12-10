package me.lenjoy.skygiants.command.arguments.manage;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import me.lenjoy.skygiants.command.ArenaSubCommand;
import me.lenjoy.skygiants.model.ArenaRegistry;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaPlayer;
import me.lenjoy.skygiants.settings.Messages;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.menu.Menu;
import org.mineacademy.fo.menu.button.Button;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.model.Replacer;
import org.mineacademy.fo.remain.CompMaterial;

public final class DeleteCommand extends ArenaSubCommand {
	public DeleteCommand() {
		super("delete", "skygiants.admin", "Removes an existing arena.", "<name>");

		setMinArguments(1);
		setCooldown(1, TimeUnit.MINUTES);
		setCooldownMessage("&cWait &e{duration} &cseconds before deleting another arena!");
	}

	@Override
	protected void onCommand() {
		checkNotInArena();

		final Arena arena = findArena(0);
		final ArenaPlayer editor = arena.getEditor();
		checkBoolean(editor == null, Replacer.replaceArray(Messages.Commands.Errors.SOMEONE_ELSE_ALREADY_EDITING,
				"arena", arena.getName(),
				"player", editor != null ? editor.getPlayer().getName() : "null"));

		new ConfirmDeleteMenu(arena).displayTo(getPlayer());
	}

	@Override
	protected List<String> tabComplete() {
		final List<String> completions = new ArrayList<>();

		ArenaRegistry.getArenas().forEach(arena -> completions.add(arena.getName()));

		return completeLastWord(completions);
	}

	private static final class ConfirmDeleteMenu extends Menu {
		private final Button confirmButton;
		private final Button closeButton;

		ConfirmDeleteMenu(final Arena arena) {
			setSize(9 * 3);
			setTitle("Confirm Arena Deleting");

			this.confirmButton = new Button() {
				@Override
				public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
					try {
						arena.getGroup().unregisterArena(arena);

						tellSuccess(Replacer.replaceArray(Messages.Commands.ARENA_DELETED,
								"arena", arena.getName()));

					} catch (final Throwable t) {
						tellError("Something went wrong while deleting arena &e&l" + arena.getName() + "&c, check console for more!");

						Common.throwError(t, "Error occured while deleting arena " + arena.getName());
					}
				}

				@Override
				public ItemStack getItem() {
					return ItemCreator.of(CompMaterial.RED_WOOL,
									"&cConfirm Delete",
									"&7Permanently remove &e" + arena.getName() + "&7 and its",
									"&7settings.",
									"",
									"&eClick to delete arena &l" + arena.getName() + "&e!")
							.makeMenuTool();
				}
			};

			closeButton = Button.makeSimple(CompMaterial.BARRIER, "&cClose Menu", "&eClick to cancel deleting the arena!", player -> player.closeInventory());
		}

		@Override
		public ItemStack getItemAt(final int slot) {
			if (slot == 12)
				return confirmButton.getItem();

			else if (slot == 14)
				return closeButton.getItem();

			return super.getItemAt(slot);
		}
	}
}
