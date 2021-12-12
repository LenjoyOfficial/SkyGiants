package me.lenjoy.skygiants.menu;

import java.lang.ref.Reference;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import me.lenjoy.skygiants.model.Arena;
import me.lenjoy.skygiants.model.ArenaLocationType;
import me.lenjoy.skygiants.model.ArenaSettings;
import me.lenjoy.skygiants.model.ArenaTeam;
import me.lenjoy.skygiants.model.TeamLocationType;
import me.lenjoy.skygiants.tool.ToolEditorMenu;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.Common;
import org.mineacademy.fo.MathUtil;
import org.mineacademy.fo.menu.Menu;
import org.mineacademy.fo.menu.MenuPagged;
import org.mineacademy.fo.menu.MenuQuantitable;
import org.mineacademy.fo.menu.button.Button;
import org.mineacademy.fo.menu.button.ButtonRemove;
import org.mineacademy.fo.menu.model.InventoryDrawer;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.menu.model.MenuQuantity;
import org.mineacademy.fo.remain.CompColor;
import org.mineacademy.fo.remain.CompMaterial;
import org.mineacademy.fo.remain.CompSound;
import org.mineacademy.fo.remain.Remain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * The editor menu for an arena.
 */
public final class ArenaEditorMenu extends Menu {

	private final Reference<Arena> arena;

	private final Button beastSpawn;
	private final Button spectatorSpawn;
	private final Button waitingSpawn;

	private final Button teamsButton;

	private final Button arenaCorners;
	private final Button centerCorners;
	private final Button waitingCorners;

	private final Button editGroupButton;
	private final Button finishButton;
	private final Button deleteButton;

	public ArenaEditorMenu(final Arena arena) {
		setTitle("&4" + arena.getName() + " &8Arena Editor");
		setSize(9 * 4);

		this.arena = new WeakReference<>(arena);

		beastSpawn = new BeastSpawnButton();
		spectatorSpawn = new SpectatorSpawnButton();
		waitingSpawn = new WaitingSpawnButton();

		teamsButton = new TeamsButton();

		arenaCorners = new ArenaCornersButton();
		centerCorners = new CenterCornersButton();
		waitingCorners = new WaitingCornersButton();

		editGroupButton = new EditGroupButton();
		finishButton = new FinishButton();
		deleteButton = new DeleteButton();
	}

	/**
	 * @see org.mineacademy.fo.menu.Menu#onDisplay(org.mineacademy.fo.menu.model.InventoryDrawer)
	 */
	@Override
	protected void onDisplay(final InventoryDrawer drawer) {
		for (final int slot : Arrays.asList(0, 9, 18, 27, 8, 17, 26, 35))
			drawer.setItem(slot, ItemCreator.of(CompMaterial.LIGHT_BLUE_STAINED_GLASS_PANE, "&b*").make());
	}

	/**
	 * @see org.mineacademy.fo.menu.Menu#getItemAt(int)
	 */
	@Override
	public ItemStack getItemAt(final int slot) {
		switch (slot) {
			case 1:
				return beastSpawn.getItem();
			case 2:
				return spectatorSpawn.getItem();
			case 3:
				return waitingSpawn.getItem();

			case 13:
				return teamsButton.getItem();

			case 5:
				return arenaCorners.getItem();
			case 6:
				return centerCorners.getItem();
			case 7:
				return waitingCorners.getItem();

			case 30:
				return editGroupButton.getItem();
			case 31:
				return finishButton.getItem();
			case 32:
				return deleteButton.getItem();
			case 35:
				return ItemCreator.of(CompMaterial.PAPER,
								"&eLocation Saving",
								"&7When you set a location, it will",
								"&7be centered before saving, so",
								"&7you don't have to worry about",
								"&7the accuracy of your location.")
						.make();
		}

		return null;
	}

	// ---------------------------------------------------------------------------------
	// Region corners
	// ---------------------------------------------------------------------------------

	/**
	 * The button for updating the arena region's corners
	 */
	private final class ArenaCornersButton extends Button {

		@Override
		public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
			final ArenaSettings settings = arena.get().getSettings();

			if (click.isLeftClick()) {
				settings.setArenaCorners(player.getLocation(), null);

				Remain.sendActionBar(player, "&aSaved the first arena corner!");
				CompSound.NOTE_PLING.play(player);
				player.closeInventory();

			} else if (click.isRightClick()) {
				settings.setArenaCorners(null, player.getLocation());

				Remain.sendActionBar(player, "&aSaved the second arena corner!");
				CompSound.NOTE_PLING.play(player);
				player.closeInventory();
			}
		}

		@Override
		public ItemStack getItem() {
			final ArenaSettings settings = arena.get().getSettings();

			return ItemCreator.of(CompMaterial.PLAYER_HEAD,
							(settings.isArenaRegionSet() ? "&a" : "&c") + "Arena Corners",
							"&7Players will only be able to play",
							"&7within these corners.",
							"&fCorner #1: " + (settings.getArenaRegion().getPrimary() == null ? "&c&l\u2717" : "&a&l\u2713"),
							"&fCorner #2: " + (settings.getArenaRegion().getSecondary() == null ? "&c&l\u2717" : "&a&l\u2713"),
							"",
							"&eLeft Click to set corner #1!",
							"&eRight Click to set corner #2!")
					.skullSkin("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMTFiMzE4OGZkNDQ5MDJmNzI2MDJiZDdjMjE0MWY1YTcwNjczYTQxMWFkYjNkODE4NjJjNjllNTM2MTY2YiJ9fX0=")
					.makeMenuTool();
		}
	}

	/**
	 * The button for updating the center region's corners
	 */
	private final class CenterCornersButton extends Button {

		@Override
		public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
			final ArenaSettings settings = arena.get().getSettings();

			if (click.isLeftClick()) {
				settings.setCenterCorners(player.getLocation(), null);

				Remain.sendActionBar(player, "&aSaved the first center corner!");
				CompSound.NOTE_PLING.play(player);
				player.closeInventory();

			} else if (click.isRightClick()) {
				settings.setCenterCorners(null, player.getLocation());

				Remain.sendActionBar(player, "&aSaved the second center corner!");
				CompSound.NOTE_PLING.play(player);
				player.closeInventory();
			}
		}

		@Override
		public ItemStack getItem() {
			final ArenaSettings settings = arena.get().getSettings();

			return ItemCreator.of(CompMaterial.PLAYER_HEAD,
							(settings.isCenterRegionSet() ? "&a" : "&c") + "Center Corners",
							"&7Players won't be able to break any",
							"&7blocks within these corners.",
							"&fCorner #1: " + (settings.getCenterRegion().getPrimary() == null ? "&c&l\u2717" : "&a&l\u2713"),
							"&fCorner #2: " + (settings.getCenterRegion().getSecondary() == null ? "&c&l\u2717" : "&a&l\u2713"),
							"",
							"&eLeft Click to set corner #1!",
							"&eRight Click to set corner #2!")
					.skullSkin("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYWE0YjdlODc4MjFkYjRlNmU0MmU3OGQ3ZjI2MGI2Mzc5OTNkNmJlOGRlOTRmNDNlNDMxNzViYWZmOTFmNSJ9fX0=")
					.make();
		}
	}

	/**
	 * The button for updating and removing the waiting region's corners
	 */
	private final class WaitingCornersButton extends Button {

		@Override
		public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
			final ArenaSettings settings = arena.get().getSettings();

			if (click.isLeftClick()) {
				settings.setWaitingCorners(player.getLocation(), null);

				Remain.sendActionBar(player, "&aSaved the first waiting corner!");
				CompSound.NOTE_PLING.play(player);
				player.closeInventory();

			} else if (click.isRightClick()) {
				settings.setWaitingCorners(null, player.getLocation());

				Remain.sendActionBar(player, "&aSaved the second waiting corner!");
				CompSound.NOTE_PLING.play(player);
				player.closeInventory();

			} else if (click.isShiftClick()) {
				settings.clearWaitingCorners();

				Remain.sendActionBar(player, "&aRemoved all waiting corners!");
				menu.restartMenu();
			}
		}

		@Override
		public ItemStack getItem() {
			final ArenaSettings settings = arena.get().getSettings();

			return ItemCreator.of(CompMaterial.PLAYER_HEAD,
							(settings.isWaitingRegionSet() ? "&a" : "&c") + "Waiting Lobby Corners",
							"&7The waiting lobby will be removed",
							"&7when the game starts.",
							"&6This setting is OPTIONAL. You can",
							"&6have another world or a built-in",
							"&6section in the map as the waiting",
							"&6lobby.",
							"&fCorner #1: " + (settings.getWaitingRegion().getPrimary() == null ? "&c&l\u2717" : "&a&l\u2713"),
							"&fCorner #2: " + (settings.getWaitingRegion().getSecondary() == null ? "&c&l\u2717" : "&a&l\u2713"),
							"",
							"&eLeft Click to set corner #1!",
							"&eRight Click to set corner #2!",
							"&eShift Click to remove the corners!")
					.skullSkin("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODQ3N2RhZmM4YzllYTA3OTk2MzMzODE3OTM4NjZkMTQ2YzlhMzlmYWQ0YzY2ODRlNzExN2Q5N2U5YjZjMyJ9fX0=")
					.make();
		}
	}

	// ---------------------------------------------------------------------------------
	// Arena locations
	// ---------------------------------------------------------------------------------

	/**
	 * The button for updating the beast spawn location
	 */
	private final class BeastSpawnButton extends Button {
		@Override
		public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
			arena.get().getSettings().setArenaLocation(ArenaLocationType.BEAST, player.getLocation());

			Remain.sendActionBar(player, "&aSaved the beast's location!");
			CompSound.NOTE_PLING.play(player, 1, 2);
			player.closeInventory();
		}

		@Override
		public ItemStack getItem() {
			final boolean isSet = arena.get().getSettings().getArenaLocation(ArenaLocationType.BEAST) != null;

			return ItemCreator.of(CompMaterial.SPIDER_SPAWN_EGG,
							(isSet ? "&a" : "&c") + "Beast's Spawn Location",
							"&7The beast will spawn here",
							"&7during the game. If a team kills it",
							"",
							"&eClick to set the beast's spawn!")
					.glow(isSet)
					.make();
		}
	}

	/**
	 * The button for updating the spectator spawn location
	 */
	private final class SpectatorSpawnButton extends Button {
		@Override
		public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
			arena.get().getSettings().setArenaLocation(ArenaLocationType.SPECTATOR, player.getLocation());

			Remain.sendActionBar(player, "&aSaved the spectators' location!");
			CompSound.NOTE_PLING.play(player, 1, 2);
			player.closeInventory();
		}

		@Override
		public ItemStack getItem() {
			final boolean isSet = arena.get().getSettings().getArenaLocation(ArenaLocationType.SPECTATOR) != null;

			return ItemCreator.of(CompMaterial.ENDER_PEARL,
							(isSet ? "&a" : "&c") + "Spectator Location",
							"&7Eliminated players will be",
							"&7teleported here as spectators.",
							"",
							"&eClick to set the spectator location!")
					.glow(isSet)
					.make();
		}
	}

	/**
	 * The button for updating the waiting spawn location
	 */
	private final class WaitingSpawnButton extends Button {

		@Override
		public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
			arena.get().getSettings().setArenaLocation(ArenaLocationType.WAITING, player.getLocation());

			Remain.sendActionBar(player, "&aSaved the waiting lobby spawn!");
			CompSound.NOTE_PLING.play(player, 1, 2);
			player.closeInventory();
		}

		@Override
		public ItemStack getItem() {
			final boolean isSet = arena.get().getSettings().getArenaLocation(ArenaLocationType.WAITING) != null;

			return ItemCreator.of(CompMaterial.CLOCK,
							(isSet ? "&a" : "&c") + "Waiting Lobby Location",
							"&7Players will teleport here",
							"&7when joining this arena.",
							"",
							"&eClick to set the waiting lobby!")
					.glow(isSet)
					.make();
		}
	}

	// ---------------------------------------------------------------------------------
	// Arena management
	// ---------------------------------------------------------------------------------

	/**
	 * The button for opening the editor for the arena's group
	 */
	private final class EditGroupButton extends Button {

		@Override
		public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
			if (click.isLeftClick())
				new GroupEditorMenu(ArenaEditorMenu.this, arena.get().getGroup()).displayTo(player, false);

			else if (click.isRightClick())
				new GroupsMenu(ArenaEditorMenu.this, GroupsMenu.ViewMode.ARENA_CHANGING).displayTo(player, false);
		}

		@Override
		public ItemStack getItem() {
			final Arena arena = ArenaEditorMenu.this.arena.get();

			return ItemCreator.of(CompMaterial.BOOK,
							"&aGroup Settings",
							"&7Edit this arena's current group or",
							"&7change it to another one.",
							"&fCurrent: &a" + arena.getGroup().getName(),
							"",
							"&eLeft Click to edit group &l" + arena.getGroup().getName() + "&e!",
							"&eRight Click to select a new group!")
					.make();
		}
	}

	/**
	 * The button for finishing the edited arena
	 */
	private final class FinishButton extends Button {

		@Override
		public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
			final Arena arena = ArenaEditorMenu.this.arena.get();

			if (arena.isCompleted()) {
				ToolEditorMenu.getInstance().stopVisualizing(player);

				arena.markAsSetUp(player);

				player.closeInventory();
			}
		}

		@Override
		public ItemStack getItem() {
			final Arena arena = ArenaEditorMenu.this.arena.get();

			return ItemCreator.of(CompMaterial.BEDROCK,
							(arena.isCompleted() ? "&a" : "&c") + "Finish Arena Editing",
							"&7Complete the arena and make",
							"&7it available for playing.",
							"",
							arena.isCompleted() ? "&eClick to complete &l" + arena.getName() + "&r&e!" : "&cYou haven't configured a setting yet!")
					.glow(arena.isCompleted())
					.make();
		}
	}

	/**
	 * The button for deleting the edited arena
	 */
	private final class DeleteButton extends ButtonRemove {

		private DeleteButton() {
			super(ArenaEditorMenu.this, "arena", arena.get().getName(),
					name -> Common.dispatchCommandAsPlayer(getViewer(), "skygiants delete " + name));
		}

		@Override
		public ItemStack getItem() {
			return ItemCreator.of(CompMaterial.BARRIER,
							"&cDelete Arena",
							"&7Delete this arena and its",
							"&7configured settings.",
							"&cWARNING: This can't be undone!",
							"",
							"&eClick to delete &l" + arena.get().getName() + "&r&e!")
					.make();
		}

		@Override
		public ItemStack getRemoveConfirmItem() {
			return ItemCreator.of(CompMaterial.RED_WOOL,
							"&cRemove Arena &e&l" + arena.get().getName(),
							"&7Delete this arena and its",
							"&7configured settings.",
							"",
							"&eClick to confirm the removal!")
					.make();
		}
	}

	/**
	 * The button for opening the team list menu
	 */
	private final class TeamsButton extends Button {

		@Override
		public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
			new TeamsMenu().displayTo(player, false);
		}

		@Override
		public ItemStack getItem() {
			final Arena arena = ArenaEditorMenu.this.arena.get();
			boolean completed = true;

			for (final ArenaTeam team : arena.getSettings().getTeams())
				if (!arena.getSettings().isTeamCompleted(team)) {
					completed = false;

					break;
				}

			return ItemCreator.of(CompMaterial.WHITE_WOOL,
							"&aTeams",
							"&7View this arena's teams",
							"&7to edit their settings.",
							"",
							"&eClick to open the team list!")
					.glow(completed)
					.make();
		}
	}

	// ---------------------------------------------------------------------------------
	// Menus
	// ---------------------------------------------------------------------------------

	/**
	 * A menu listing the teams for this arena
	 */
	private final class TeamsMenu extends MenuPagged<ArenaTeam> {

		private TeamsMenu() {
			super(ArenaEditorMenu.this, Arrays.asList(10, 11, 12, 13, 14, 15, 16), arena.get().getSettings().getTeams());

			setSize(3 * 9);
			setTitle("Teams of " + arena.get().getName());
		}

		/**
		 * @see org.mineacademy.fo.menu.MenuPagged#convertToItemStack(Object)
		 */
		@Override
		protected ItemStack convertToItemStack(final ArenaTeam team) {
			final ArenaSettings settings = arena.get().getSettings();
			final boolean isCompleted = settings.isTeamCompleted(team);

			return ItemCreator.of(CompColor.toWool(team.getColor().getChatColor()),
							(isCompleted ? "&a" : "&c") + team.getName() + " Team Settings",
							"&7Set up the " + team.getName() + " team for",
							"&7the arena.",
							"&fSpawns: " + (settings.areEnoughTeamSpawns(team) ? "&a" : "&c") + settings.getTeamSpawns(team).size(),
							"&fGiant Location: " + (settings.getTeamLocation(team, TeamLocationType.GIANT) != null ? "&a&l\u2713" : "&c&l\u2717"),
							"&fShop Location: " + (settings.getTeamLocation(team, TeamLocationType.SHOP) != null ? "&a&l\u2713" : "&c&l\u2717"),
							"&fBorder Center: " + (settings.getTeamLocation(team, TeamLocationType.BORDER_CENTER) != null ? "&a&l\u2713" : "&c&l\u2717"),
							"&fBorder Radius: " + (settings.getTeamBorderSize(team) > 0 ? "&a" : "&c") + settings.getTeamBorderSize(team),
							"",
							"&eClick to configure &6Gold Team&e!")
					.glow(isCompleted)
					.make();
		}

		/**
		 * @see org.mineacademy.fo.menu.MenuPagged#addPageNumbers()
		 */
		@Override
		protected boolean addPageNumbers() {
			return false;
		}

		/**
		 * @see org.mineacademy.fo.menu.MenuPagged#onPageClick(org.bukkit.entity.Player, Object, org.bukkit.event.inventory.ClickType)
		 */
		@Override
		protected void onPageClick(final Player player, final ArenaTeam item, final ClickType click) {
			new TeamMenu(item).displayTo(player, false);
		}

		/**
		 * @see org.mineacademy.fo.menu.Menu#getReturnButtonPosition()
		 */
		@Override
		protected int getReturnButtonPosition() {
			return 22;
		}

		// -----------------------------------------------------------------------------------
		// Menus
		// -----------------------------------------------------------------------------------

		/**
		 * The editor for a team that lets edit its settings for an arena:
		 * <li>Giant, shop, border center location
		 * <li>Spawn locations
		 * <li>Border size
		 */
		private final class TeamMenu extends Menu implements MenuQuantitable {
			private final ArenaTeam team;

			@Getter
			@Setter
			private MenuQuantity quantity = MenuQuantity.ONE;

			private final Button addSpawnButton;
			private final Button removeSpawnsButton;

			private final GiantLocationButton giantLocButton;
			private final ShopLocationButton shopLocButton;

			private final BorderCenterButton borderCenterButton;
			private final Button borderSizeIncreaseButton;
			private final Button borderSizeDecreaseButton;

			private TeamMenu(final ArenaTeam editingTeam) {
				super(TeamsMenu.this);

				setTitle(editingTeam.getColoredName() + " Team &8Settings");
				setSize(9 * 3);

				this.team = editingTeam;

				addSpawnButton = new SpawnsButton();
				removeSpawnsButton = new RemoveSpawnsButton();

				giantLocButton = new GiantLocationButton();
				shopLocButton = new ShopLocationButton();

				borderCenterButton = new BorderCenterButton();
				borderSizeIncreaseButton = new BorderSizeIncreaseButton();
				borderSizeDecreaseButton = new BorderSizeDecreaseButton();
			}

			/**
			 * @see org.mineacademy.fo.menu.Menu#getItemAt(int)
			 */
			@Override
			public ItemStack getItemAt(final int slot) {
				switch (slot) {
					case 10:
						return addSpawnButton.getItem();
					case 11:
						return removeSpawnsButton.getItem();

					case 13:
						return giantLocButton.getItem();
					case 14:
						return shopLocButton.getItem();

					case 7:
						return borderSizeIncreaseButton.getItem();
					case 16:
						return borderCenterButton.getItem();
					case 25:
						return borderSizeDecreaseButton.getItem();

					case 0:
					case 9:
					case 18:
					case 8:
					case 17:
					case 26:
						return ItemCreator.of(CompMaterial.WHITE_STAINED_GLASS_PANE,
										team.getColor().getChatColor() + "*")
								.color(team.getColor())
								.makeMenuTool();
				}

				return null;
			}

			/**
			 * @see org.mineacademy.fo.menu.Menu#getReturnButtonPosition()
			 */
			@Override
			protected int getReturnButtonPosition() {
				return 22;
			}

			// ---------------------------------------------------------------------------------
			// Buttons for team spawns
			// ---------------------------------------------------------------------------------

			/**
			 * The button for opening the spawn manager for a team
			 * <p>
			 * Can't be just ButtonMenu because the item is dynamically updated
			 */
			private final class SpawnsButton extends Button {

				@Override
				public void onClickedInMenu(final Player player, final Menu menu, final ClickType clickType) {
					new SpawnsMenu().displayTo(player, false);
				}

				@Override
				public ItemStack getItem() {
					final ArenaSettings settings = arena.get().getSettings();

					final List<Location> spawns = settings.getTeamSpawns(team);
					final boolean areEnoughSpawns = settings.areEnoughTeamSpawns(team);

					return ItemCreator.of(CompMaterial.ENDER_EYE,
									(areEnoughSpawns ? "&a" : "&c") + "Manage Spawns",
									"&7Players will teleport to one of",
									"&7these locations when the game starts",
									"&7or when they respawn.",
									"&fSpawns: " + (areEnoughSpawns ? "&a" : "&c") + spawns.size(),
									"",
									"&eClick to open the spawn manager!")
							.amount(MathUtil.range(spawns.size(), 1, 6))
							.glow(areEnoughSpawns)
							.make();
				}
			}

			/**
			 * The button for removing all the spawns in a team
			 */
			private final class RemoveSpawnsButton extends ButtonRemove {

				public RemoveSpawnsButton() {
					super(TeamMenu.this, "spawns", team.getName(),
							name -> {
								final ArenaSettings settings = arena.get().getSettings();

								for (final Location spawn : settings.getTeamSpawns(team))
									settings.removeTeamSpawn(team, spawn);
							});
				}

				@Override
				public ItemStack getItem() {
					return ItemCreator.of(CompMaterial.SKELETON_SKULL,
									"&cRemove All Spawns",
									"&7Remove all spawn locations that",
									"&7have been added.",
									"&cWARNING: This can't be undone!",
									"",
									"&eClick to confirm the removal of the spawns!")
							.make();
				}

				@Override
				public ItemStack getRemoveConfirmItem() {
					return ItemCreator.ofWool(CompColor.RED)
							.name("&cRemove team spawns")
							.lore(Arrays.asList(
									"",
									"&eClick to remove " + team.getColoredName() + " Team &espawns!"))
							.make();
				}
			}

			// ---------------------------------------------------------------------------------
			// Buttons for team locations
			// ---------------------------------------------------------------------------------

			/**
			 * The button for updating the giant location
			 */
			public final class GiantLocationButton extends Button {

				@Override
				public void onClickedInMenu(final Player player, final Menu menu, final ClickType clickType) {
					arena.get().getSettings().setTeamLocation(team, TeamLocationType.GIANT, player.getLocation());

					Remain.sendActionBar(player, "&aSaved the giant's location for " + team.getColoredName() + " Team&a!");
					CompSound.NOTE_PLING.play(player, 1, 2);
					player.closeInventory();
				}

				@Override
				public ItemStack getItem() {
					final boolean isSet = arena.get().getSettings().getTeamLocation(team, TeamLocationType.GIANT) != null;

					return ItemCreator.of(CompMaterial.ZOMBIE_HEAD,
									(isSet ? "&a" : "&c") + "Giant Location",
									"&7This team's giant will spawn here",
									"&7at the beginning of the game.",
									"",
									"&eClick to set the giant's location!")
							.glow(isSet)
							.make();
				}
			}

			/**
			 * The button for updating the shop location
			 */
			public final class ShopLocationButton extends Button {

				@Override
				public void onClickedInMenu(final Player player, final Menu menu, final ClickType clickType) {
					arena.get().getSettings().setTeamLocation(team, TeamLocationType.SHOP, player.getLocation());

					Remain.sendActionBar(player, "&aSaved the shop's location for " + team.getColoredName() + " Team&a!");
					CompSound.NOTE_PLING.play(player, 1, 2);
					player.closeInventory();
				}

				@Override
				public ItemStack getItem() {
					final boolean isSet = arena.get().getSettings().getTeamLocation(team, TeamLocationType.SHOP) != null;

					return ItemCreator.of(CompMaterial.GOLD_INGOT,
									(isSet ? "&a" : "&c") + "Shop Location",
									"&7Players can buy stuff from a",
									"&7villager at this location.",
									"",
									"&eClick to set the shop's location!")
							.glow(isSet)
							.make();
				}
			}

			/**
			 * The button for updating the border center location
			 */
			public final class BorderCenterButton extends Button {

				@Override
				public void onClickedInMenu(final Player player, final Menu menu, final ClickType clickType) {
					arena.get().getSettings().setTeamLocation(team, TeamLocationType.BORDER_CENTER, player.getLocation());

					Remain.sendActionBar(player, "&aSaved the border center for " + team.getColoredName() + " Team&a!");
					CompSound.NOTE_PLING.play(player, 1, 2);
					player.closeInventory();
				}

				@Override
				public ItemStack getItem() {
					final ArenaSettings settings = arena.get().getSettings();

					final boolean isSet = settings.getTeamLocation(team, TeamLocationType.BORDER_CENTER) != null;
					final int borderSize = settings.getTeamBorderSize(team);

					return ItemCreator.of(CompMaterial.RED_STAINED_GLASS,
									(isSet ? "&a" : "&c") + "Border Center & Radius",
									"&7While warmup, the teams will have",
									"&7a border, beyond which they can't go.",
									"&7Once the warmup is ended, the border",
									"&7will extend to the whole arena.",
									"&fBorder Radius: " + (borderSize > 0 ? "&a" : "&c") + borderSize,
									"",
									"&eClick to set the border center!",
									"&eClick the dyes to adjust the radius!")
							.amount(Math.max(1, borderSize))
							.glow(isSet)
							.make();
				}
			}


			/**
			 * The button for increasing the border size
			 */
			private final class BorderSizeIncreaseButton extends Button {

				@Override
				public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
					final ArenaSettings settings = arena.get().getSettings();
					final int borderSize = settings.getTeamBorderSize(team);

					if (borderSize < 100) {
						settings.setTeamBorderSize(team, borderSize + 10);

						redraw();
					}
				}

				@Override
				public ItemStack getItem() {
					return ItemCreator.of(CompMaterial.GREEN_DYE,
									"&a+1 to Border Size",
									"&eClick to increase the border size!")
							.make();
				}
			}

			/**
			 * The button for decreasing the border size
			 */
			private final class BorderSizeDecreaseButton extends Button {

				@Override
				public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
					final ArenaSettings settings = arena.get().getSettings();
					final int borderSize = settings.getTeamBorderSize(team);

					if (borderSize > 10) {
						settings.setTeamBorderSize(team, borderSize - 10);

						redraw();
					}
				}

				@Override
				public ItemStack getItem() {
					return ItemCreator.of(CompMaterial.RED_DYE,
									"&c-1 from Border Size",
									"&eClick to decrease the border size!")
							.make();
				}
			}

			// ---------------------------------------------------------------------------------
			// Menus
			// ---------------------------------------------------------------------------------

			/**
			 * The menu for managing the spawn locations for a team
			 */
			private final class SpawnsMenu extends Menu {
				private final List<Button> spawnButtons = new ArrayList<>();

				private SpawnsMenu() {
					super(TeamMenu.this);

					setTitle(team.getColoredName() + " Team Spawns");
					setSize(9 * 3);

					for (final Location spawn : arena.get().getSettings().getTeamSpawns(team))
						spawnButtons.add(new SpawnsMenu.SpawnButton(spawn));
				}

				/**
				 * @see org.mineacademy.fo.menu.Menu#getItemAt(int)
				 */
				@Override
				public ItemStack getItemAt(final int slot) {
					final ArenaSettings settings = arena.get().getSettings();
					final List<Location> spawns = settings.getTeamSpawns(team);

					if (slot >= 9 && slot < 15) {
						if (spawns.size() > slot - 9)
							return spawnButtons.get(slot - 9).getItem();

						else if (settings.areEnoughTeamSpawns(team))
							return ItemCreator.of(CompMaterial.GREEN_STAINED_GLASS,
											"&aEnough Spawns",
											"&7There are enough spawns for this team!",
											"&7However, if you wish to add more, click",
											"&7this item to add another.",
											"",
											"&eClick to add a spawn at your location!")
									.make();
						else
							return ItemCreator.of(CompMaterial.RED_STAINED_GLASS,
											"&cNot Enough Spawns",
											"&7This team needs &e" + (arena.get().getGroup().getTeamSize() - spawns.size()) + " &7more spawns to",
											"&7suit the team size of this arena.",
											"",
											"&eClick to add a spawn at your location!")
									.make();

					} else if (slot < 9 || slot >= 18)
						return ItemCreator.of(CompMaterial.WHITE_STAINED_GLASS_PANE,
										team.getColor().getChatColor() + "*")
								.color(team.getColor())
								.make();

					return NO_ITEM;
				}

				/**
				 * @see org.mineacademy.fo.menu.Menu#onMenuClick(org.bukkit.entity.Player, int, org.bukkit.inventory.ItemStack)
				 */
				@Override
				protected void onMenuClick(final Player player, final int slot, final ItemStack clicked) {
					final ArenaSettings settings = arena.get().getSettings();

					if (slot >= 9 + settings.getTeamSpawns(team).size()) {
						settings.addTeamSpawn(team, player.getLocation());

						Remain.sendActionBar(player, "&aAdded a spawn for " + team.getColoredName() + " Team&a!");
						CompSound.NOTE_PLING.play(player, 1, 2);
						player.closeInventory();
					}
				}

				/**
				 * Registers the spawn buttons
				 *
				 * @return
				 */
				@Override
				protected List<Button> getButtonsToAutoRegister() {
					return spawnButtons;
				}

				/**
				 * @see org.mineacademy.fo.menu.Menu#getReturnButtonPosition()
				 */
				@Override
				protected int getReturnButtonPosition() {
					return 16;
				}

				/**
				 * The button for managing a spawn in a team
				 */
				@AllArgsConstructor
				private final class SpawnButton extends Button {
					private final Location spawn;

					@Override
					public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
						if (click.isLeftClick()) {
							player.closeInventory();
							player.teleport(spawn);

						} else if (click.isRightClick()) {
							arena.get().getSettings().removeTeamSpawn(team, spawn);
							spawnButtons.remove(this);

							menu.restartMenu();
						}
					}

					@Override
					public ItemStack getItem() {
						return ItemCreator.of(CompMaterial.PLAYER_HEAD,
										"&bSpawn #" + (arena.get().getSettings().getTeamSpawns(team).indexOf(spawn) + 1),
										"",
										"&eLeft Click to &bTeleport&e!",
										"&eRight Click to &cDelete&e!")
								.skullSkin("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDBiZDFlYTZiMjY0YjdhMWNlYmY0N2ZiZWRlMTM1NThjN2QxZTFiMTY4NjA4ZTY1YjY1MmE5MTQ3Y2Y3ZjEyNSJ9fX0=")
								.makeMenuTool();
					}
				}
			}
		}
	}
}
