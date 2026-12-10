package me.lenjoy.skygiants.command.arguments.manage;

import java.util.ArrayList;
import java.util.List;

import me.lenjoy.skygiants.command.ArenaSubCommand;
import me.lenjoy.skygiants.model.ArenaRegistry;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.settings.Messages;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.Messenger;
import org.mineacademy.fo.menu.Menu;
import org.mineacademy.fo.menu.button.Button;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.model.Replacer;
import org.mineacademy.fo.remain.CompMaterial;

public final class StopCommand extends ArenaSubCommand {
	public StopCommand() {
		super("stop", "skygiants.admin", "Stops a running game.", "<name>");
	}

	@Override
	protected void onCommand() {
		checkNotInArena();

		final Arena arena = findArena(0);

		switch (arena.getState()) {
			case WARMUP:
			case INGAME:
			case ENDING:
				new ConfirmStopMenu(arena).displayTo(getPlayer());
				return;

			default:
				tellError(Messages.Commands.Errors.STATE_ERRORS.get(arena.getState()));
		}
	}

	@Override
	protected List<String> tabComplete() {
		final List<String> completions = new ArrayList<>();

		if (args.length == 1) {
			final List<Arena> arenas = ArenaRegistry.getArenas();

			arenas.removeIf(arena -> !arena.hasStarted());
			completions.addAll(Common.convert(arenas, Arena::getName));
		}

		return completeLastWord(completions);
	}

	/**
	 * A simple menu for asking the player to confirm the stopping of a game
	 */
	private static final class ConfirmStopMenu extends Menu {
		private final Button confirmButton;
		private final Button closeButton;

		ConfirmStopMenu(final Arena arena) {
			setSize(9 * 3);
			setTitle("Confirm Arena Stopping");

			this.confirmButton = new Button() {
				@Override
				public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
					for (final Player otherPlayer : arena.getAllPlayers())
						Messenger.error(otherPlayer, Replacer.replaceArray(Messages.Commands.Errors.KICKED_FROM_STOPPING,
								"arena", arena.getName()));

					arena.stopArena(true);

					tellSuccess(Replacer.replaceArray(Messages.Commands.ARENA_STOPPED,
							"arena", arena.getName()));

					player.closeInventory();
				}

				@Override
				public ItemStack getItem() {
					return ItemCreator.of(CompMaterial.RED_WOOL,
									"&cConfirm Stopping",
									"&7Kick players from arena &e" + arena.getName() + "&7,",
									"&7stop the game and switch it into waiting",
									"&7state.",
									"",
									"&eClick to stop arena &l" + arena.getName() + "&e!")
							.makeMenuTool();
				}
			};

			closeButton = Button.makeSimple(CompMaterial.ARROW, "&cClose Menu", "&eClick to cancel stopping the arena!", player -> player.closeInventory());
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
