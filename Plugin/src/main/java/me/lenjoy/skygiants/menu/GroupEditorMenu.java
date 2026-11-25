package me.lenjoy.skygiants.menu;

import me.lenjoy.skygiants.model.ArenaGroup;
import me.lenjoy.skygiants.model.ArenaRegistry;
import org.bukkit.DyeColor;
import org.bukkit.block.banner.PatternType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.MathUtil;
import org.mineacademy.fo.ReflectionUtil;
import org.mineacademy.fo.TimeUtil;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.menu.Menu;
import org.mineacademy.fo.menu.MenuQuantitable;
import org.mineacademy.fo.menu.button.Button;
import org.mineacademy.fo.menu.button.ButtonMenu;
import org.mineacademy.fo.menu.button.ButtonRemove;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.menu.model.MenuQuantity;
import org.mineacademy.fo.menu.model.SkullCreator;
import org.mineacademy.fo.remain.CompMaterial;

import lombok.Getter;
import lombok.Setter;

/**
 * An editor menu for an arena group
 */
public final class GroupEditorMenu extends Menu implements MenuQuantitable {
	private final ArenaGroup group;

	@Getter
	@Setter
	private MenuQuantity quantity = MenuQuantity.ONE;

	private final ButtonMenu warmupMenuButton;
	private final Button gameLengthButton;
	private final Button timeBetweenBeastsButton;

	private final Button teamSizeButton;
	private final Button minPlayersButton;

	private final Button goldsPerSecondButton;

	private final Button giantHealthButton;
	private final Button beastHealthButton;

	private final Button deleteButton;
	private final Button quantityButton;

	public GroupEditorMenu(final Menu parent, final ArenaGroup group) {
		super(parent);

		setTitle("&9" + group.getName() + " &0Group Settings");
		setSize(9 * 5);

		this.group = group;

		teamSizeButton = new TeamSizeButton();
		minPlayersButton = new MinimumPlayersButton();
		goldsPerSecondButton = new GoldsPerSecondButton();

		giantHealthButton = new GiantHealthButton();
		beastHealthButton = new BeastHealthButton();

		warmupMenuButton = new ButtonMenu(new WarmupMenu(), CompMaterial.STONE_PICKAXE,
				"&aEdit Warmup Settings",
				"&7Browse the options for the warmup",
				"&7before the fight including enabling it,",
				"&7its length and more.",
				"",
				"&eClick to open the warmup menu!");

		gameLengthButton = new GameLengthButton();
		timeBetweenBeastsButton = new TimeBetweenBeastsButton();

		deleteButton = new ButtonRemove(this, "group", group.getName(), () -> ArenaRegistry.unregisterGroup(group)) {
			@Override
			public ItemStack getItem() {
				return ItemCreator.of(CompMaterial.BARRIER,
								"&cDelete Group",
								"&7Delete this group's configuration and",
								"&7its arenas, but the files of the arenas won't",
								"&7be deleted.",
								"&cWARNING: This can't be undone!",
								"",
								"&eClick to delete this arena group!")
						.makeMenuTool();
			}

			@Override
			public ItemStack getRemoveConfirmItem() {
				return ItemCreator.of(CompMaterial.RED_WOOL,
								"&cRemove Group &e&l" + group.getName(),
								"&7Delete this group and its configuration.",
								"",
								"&eClick to confirm the removal!")
						.makeMenuTool();
			}
		};

		quantityButton = getQuantityButton(this);
	}

	/**
	 * @see org.mineacademy.fo.menu.Menu#getItemAt(int)
	 */
	@Override
	public ItemStack getItemAt(final int slot) {
		switch (slot) {
			case 2:
				return warmupMenuButton.getItem();
			case 4:
				return gameLengthButton.getItem();
			case 6:
				return timeBetweenBeastsButton.getItem();

			case 19:
				return teamSizeButton.getItem();
			case 20:
				return minPlayersButton.getItem();
			case 22:
				return goldsPerSecondButton.getItem();

			case 24:
				return giantHealthButton.getItem();
			case 25:
				return beastHealthButton.getItem();

			case 41:
				return deleteButton.getItem();
			case 44:
				return quantityButton.getItem();

			case 0:
			case 9:
			case 18:
			case 27:
			case 36:
			case 8:
			case 17:
			case 26:
			case 35:
				return ItemCreator.of(CompMaterial.GREEN_STAINED_GLASS_PANE, "").make();
		}

		return NO_ITEM;
	}

	/**
	 * @see org.mineacademy.fo.menu.MenuPagged#getReturnButtonPosition()
	 */
	@Override
	protected int getReturnButtonPosition() {
		return 40;
	}

	@Override
	public boolean allowDecimalQuantities() {
		return false;
	}

	// -----------------------------------------------------------------------------
	// Basic options
	// -----------------------------------------------------------------------------

	private final class TeamSizeButton extends Button {

		/**
		 * @see org.mineacademy.fo.menu.button.Button#onClickedInMenu(org.bukkit.entity.Player, org.mineacademy.fo.menu.Menu, org.bukkit.event.inventory.ClickType)
		 */
		@Override
		public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
			final int amount = (int) getNextQuantityPercent(click);

			group.setTeamSize(MathUtil.range(group.getTeamSize() + amount, 1, 10));
			group.save();

			restartMenu("&2" + (amount >= 0 ? "Increased" : "Decreased") + " team size by &1" + (int) quantity.getAmountPercent());
		}

		/**
		 * @see org.mineacademy.fo.menu.button.Button#getItem()
		 */
		@Override
		public ItemStack getItem() {
			final int teamSize = group.getTeamSize();
			final int amount = (int) quantity.getAmountPercent();

			return ItemCreator.of(CompMaterial.MAGENTA_BANNER,
							"&aTeam Size: " + teamSize,
							"&7The maximum amount of players",
							"&7who can join a team.",
							"",
							"&fMinimum: &a1&f, Maximum: &a10",
							teamSize < 10 ? "&eLeft click to increase by &a" + amount + "&e!" : "&cYou can't increase team size anymore!",
							teamSize > 1 ? "&eRight click to decrease by &c" + amount + "&e!" : "&cYou can't decrease team size anymore!")
					.amount(teamSize)
					.pattern(DyeColor.GREEN, PatternType.STRIPE_TOP)
					.pattern(DyeColor.ORANGE, ReflectionUtil.lookupLegacyEnum(PatternType.class, "HALF_HORIZONTAL_MIRROR", "HALF_HORIZONTAL_BOTTOM"))
					.pattern(DyeColor.BLUE, PatternType.STRIPE_BOTTOM)
					.make();
		}
	}

	private final class MinimumPlayersButton extends Button {

		/**
		 * @see org.mineacademy.fo.menu.button.Button#onClickedInMenu(org.bukkit.entity.Player, org.mineacademy.fo.menu.Menu, org.bukkit.event.inventory.ClickType)
		 */
		@Override
		public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
			final int amount = (int) getNextQuantityPercent(click);

			group.setMinPlayers(MathUtil.range(group.getMinPlayers() + amount, 2, group.getTeamSize() * 2));
			group.save();

			restartMenu("&2" + (amount >= 0 ? "Increased" : "Decreased") + " minimum players by &1" + (int) quantity.getAmountPercent());
		}

		/**
		 * @see org.mineacademy.fo.menu.button.Button#getItem()
		 */
		@Override
		public ItemStack getItem() {
			final int minPlayers = group.getMinPlayers();
			final int amount = (int) quantity.getAmountPercent();

			return ItemCreator.of(CompMaterial.PLAYER_HEAD,
							"&aMinimum Players: " + minPlayers,
							"&7The amount of players required",
							"&7to join a lobby to start the game.",
							"",
							"&fMinimum: &a2&f, Maximum: &a" + group.getTeamSize() * 2 + " &7&o(Team Size * 2)",
							minPlayers < group.getTeamSize() * 2 ? "&eLeft click to increase by &a" + amount + "&e!" : "&cYou can't increase minimum players anymore!",
							minPlayers > 2 ? "&eRight click to decrease by &c" + amount + "&e!" : "&cYou can't decrease minimum players anymore!")
					.amount(minPlayers)
					.make();
		}
	}

	private final class GoldsPerSecondButton extends Button {

		/**
		 * @see org.mineacademy.fo.menu.button.Button#onClickedInMenu(org.bukkit.entity.Player, org.mineacademy.fo.menu.Menu, org.bukkit.event.inventory.ClickType)
		 */
		@Override
		public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
			final int amount = (int) getNextQuantityPercent(click);

			group.setGoldsPerSecond(MathUtil.range(group.getGoldsPerSecond() + amount, 1, 20));
			group.save();

			restartMenu("&2" + (amount >= 0 ? "Increased" : "Decreased") + " golds per second by &1" + (int) quantity.getAmountPercent());
		}

		/**
		 * @see org.mineacademy.fo.menu.button.Button#getItem()
		 */
		@Override
		public ItemStack getItem() {
			final int goldsPerSecond = group.getGoldsPerSecond();
			final int amount = (int) quantity.getAmountPercent();

			return ItemCreator.of(CompMaterial.GOLD_INGOT,
							"&aGolds Per Second: " + goldsPerSecond,
							"&7The amount of gold players get",
							"&7every second.",
							"",
							"&fMinimum: &a1&f, Maximum: &a20",
							goldsPerSecond < 20 ? "&eLeft click to increase by &a" + amount + "&e!" : "&cYou can't increase gold/second anymore!",
							goldsPerSecond > 1 ? "&eRight click to decrease by &c" + amount + "&e!" : "&cYou can't decrease gold/second anymore!")
					.amount(goldsPerSecond)
					.makeMenuTool();
		}
	}

	private final class GameLengthButton extends Button {

		/**
		 * @see org.mineacademy.fo.menu.button.Button#onClickedInMenu(org.bukkit.entity.Player, org.mineacademy.fo.menu.Menu, org.bukkit.event.inventory.ClickType)
		 */
		@Override
		public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
			final int amount = (int) getNextQuantityPercent(click);

			group.setGameLength(MathUtil.range(group.getGameLength() + amount, 60, 60 * 60));
			group.save();

			restartMenu("&2" + (amount >= 0 ? "Increased" : "Decreased") + " game length by &1" + (int) quantity.getAmountPercent());
		}

		/**
		 * @see org.mineacademy.fo.menu.button.Button#getItem()
		 */
		@Override
		public ItemStack getItem() {
			final int gameLength = group.getGameLength();
			final int amount = (int) quantity.getAmountPercent();

			return ItemCreator.of(CompMaterial.DIAMOND_SWORD,
							"&aGame Length: " + TimeUtil.formatTimeGeneric(gameLength),
							"&7The length of the game until it ends.",
							"",
							"&fMinimum: &a1 minute&f, Maximum: &a1 hour",
							gameLength < 60 * 60 ? "&eLeft click to increase by &a" + amount + "&e!" : "&cYou can't increase game length anymore!",
							gameLength > 60 ? "&eRight click to decrease by &c" + amount + "&e!" : "&cYou can't decrease game length anymore!")
					.glow(true)
					.makeMenuTool();
		}
	}

	private final class TimeBetweenBeastsButton extends Button {

		/**
		 * @see org.mineacademy.fo.menu.button.Button#onClickedInMenu(org.bukkit.entity.Player, org.mineacademy.fo.menu.Menu, org.bukkit.event.inventory.ClickType)
		 */
		@Override
		public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
			final int amount = (int) getNextQuantityPercent(click);

			group.setTimeBetweenBeasts(MathUtil.range(group.getTimeBetweenBeasts() + amount, 10, 5 * 60));
			group.save();

			restartMenu("&2" + (amount >= 0 ? "Increased" : "Decreased") + " time between beasts by &1" + (int) quantity.getAmountPercent());
		}

		/**
		 * @see org.mineacademy.fo.menu.button.Button#getItem()
		 */
		@Override
		public ItemStack getItem() {
			final int time = group.getTimeBetweenBeasts();
			final int amount = (int) quantity.getAmountPercent();

			return ItemCreator.of(CompMaterial.CLOCK,
							"&aTime Between Beasts: " + TimeUtil.formatTimeGeneric(time),
							"&7The time between the death of a beast",
							"&7and the spawn of the next beast.",
							"",
							"&fMinimum: &a10 seconds&f, Maximum: &a5 minutes",
							time < 5 * 60 ? "&eLeft click to increase by &a" + amount + "&e!" : "&cYou can't increase time between beasts anymore!",
							time > 10 ? "&eRight click to decrease by &c" + amount + "&e!" : "&cYou can't decrease time between beasts anymore!")
					.glow(true)
					.makeMenuTool();
		}
	}

	// -----------------------------------------------------------------------------
	// Entity health
	// -----------------------------------------------------------------------------

	private final class GiantHealthButton extends Button {

		/**
		 * @see org.mineacademy.fo.menu.button.Button#onClickedInMenu(org.bukkit.entity.Player, org.mineacademy.fo.menu.Menu, org.bukkit.event.inventory.ClickType)
		 */
		@Override
		public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
			final int amount = (int) getNextQuantityPercent(click);

			group.setGiantHealth(MathUtil.range(group.getGiantHealth() + amount, 50, 1000));
			group.save();

			restartMenu("&2" + (amount >= 0 ? "Increased" : "Decreased") + " giant health by &1" + (int) quantity.getAmountPercent());
		}

		/**
		 * @see org.mineacademy.fo.menu.button.Button#getItem()
		 */
		@Override
		public ItemStack getItem() {
			final int giantHealth = group.getGiantHealth();
			final int amount = (int) quantity.getAmountPercent();

			return ItemCreator.of(CompMaterial.ZOMBIE_HEAD,
							"&aGiant Health: " + giantHealth,
							"&7The health of each team's giant.",
							"",
							"&fMinimum: &a50&f, Maximum: &a1000",
							giantHealth < 1000 ? "&eLeft click to increase by &a" + amount + "&e!" : "&cYou can't increase giant health anymore!",
							giantHealth > 50 ? "&eRight click to decrease by &c" + amount + "&e!" : "&cYou can't decrease giant health anymore!")
					.makeMenuTool();
		}
	}

	private final class BeastHealthButton extends Button {

		/**
		 * @see org.mineacademy.fo.menu.button.Button#onClickedInMenu(org.bukkit.entity.Player, org.mineacademy.fo.menu.Menu, org.bukkit.event.inventory.ClickType)
		 */
		@Override
		public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
			final int amount = (int) getNextQuantityPercent(click);

			group.setBeastHealth(MathUtil.range(group.getBeastHealth() + amount, 50, 1000));
			group.save();

			restartMenu("&2" + (amount >= 0 ? "Increased" : "Decreased") + " beast health by &1" + (int) quantity.getAmountPercent());
		}

		/**
		 * @see org.mineacademy.fo.menu.button.Button#getItem()
		 */
		@Override
		public ItemStack getItem() {
			final int beastHealth = group.getBeastHealth();
			final int amount = (int) quantity.getAmountPercent();

			return SkullCreator.itemWithBase64(ItemCreator.of(CompMaterial.PLAYER_HEAD,
									"&aBeast Health: " + beastHealth,
									"&7The max health of a spawned beast.",
									"",
									"&fMinimum: &a50&f, Maximum: &a1000",
									beastHealth < 1000 ? "&eLeft click to increase by &a" + amount + "&e!" : "&cYou can't increase beast health anymore!",
									beastHealth > 50 ? "&eRight click to decrease by &c" + amount + "&e!" : "&cYou can't decrease beast health anymore!")
							.makeMenuTool(),
					"eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODkwOTFkNzllYTBmNTllZjdlZjk0ZDdiYmE2ZTVmMTdmMmY3ZDQ1NzJjNDRmOTBmNzZjNDgxOWE3MTQifX19");
		}
	}

	// -----------------------------------------------------------------------------
	// Menus
	// -----------------------------------------------------------------------------

	private final class WarmupMenu extends Menu implements MenuQuantitable {

		@Getter
		@Setter
		private MenuQuantity quantity = MenuQuantity.ONE;

		private final Button lengthButton;
		private final Button bordersEnabledButton;
		private final Button canPVPButton;

		private final Button enabledButton;

		private WarmupMenu() {
			super(GroupEditorMenu.this);

			setSize(9 * 4);
			setTitle("Warmup Settings");

			enabledButton = new WarmupEnabledButton();
			bordersEnabledButton = new BordersEnabledButton();
			canPVPButton = new CanPVPButton();

			lengthButton = new WarmupLengthButton();
		}

		/**
		 * @see org.mineacademy.fo.menu.Menu#getItemAt(int)
		 */
		@Override
		public ItemStack getItemAt(final int slot) {
			switch (slot) {
				case 11:
					return bordersEnabledButton.getItem();
				case 13:
					return canPVPButton.getItem();
				case 15:
					return lengthButton.getItem();

				case 30:
					return enabledButton.getItem();

				case 0:
				case 9:
				case 18:
				case 27:
				case 8:
				case 17:
				case 26:
					return ItemCreator.of(CompMaterial.CYAN_STAINED_GLASS_PANE,
									"&3*")
							.makeMenuTool();
			}

			return NO_ITEM;
		}

		/**
		 * @see org.mineacademy.fo.menu.MenuPagged#getReturnButtonPosition()
		 */
		@Override
		protected int getReturnButtonPosition() {
			return 31;
		}

		/**
		 * @see MenuQuantitable#getQuantityButtonPosition()
		 */
		@Override
		public int getQuantityButtonPosition() {
			return 35;
		}

		// -----------------------------------------------------------------------------
		// Quantity buttons
		// -----------------------------------------------------------------------------

		private final class WarmupLengthButton extends Button {

			/**
			 * @see org.mineacademy.fo.menu.button.Button#onClickedInMenu(org.bukkit.entity.Player, org.mineacademy.fo.menu.Menu, org.bukkit.event.inventory.ClickType)
			 */
			@Override
			public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
				final int amount = (int) getNextQuantityPercent(click);

				if (Valid.isInRange(group.getWarmupLength() + amount, 5, 5 * 60)) {
					group.setWarmupLength(MathUtil.range(group.getWarmupLength() + amount, 5, 5 * 60));
					group.save();

					restartMenu("&2" + (amount >= 0 ? "Increased" : "Decreased") + " warmup length by &1" + (int) quantity.getAmountPercent());
				}
			}

			/**
			 * @see org.mineacademy.fo.menu.button.Button#getItem()
			 */
			@Override
			public ItemStack getItem() {
				final int warmupLength = group.getWarmupLength();
				final int amount = (int) quantity.getAmountPercent();

				return ItemCreator.of(CompMaterial.CLOCK,
								"&aWarmup Length: " + TimeUtil.formatTimeGeneric(group.getWarmupLength()),
								"&7The length of the warmup before",
								"&7the fight begins.",
								"",
								"&fMinimum: &a5 seconds&f, Maximum: &a3 minutes",
								warmupLength > 5 ? "&eLeft click to increase by &a" + amount + "&e!" : "&cYou can't decrease warmup length anymore!",
								warmupLength < 5 * 60 ? "&eRight click to decrease by &c" + amount + "&e!" : "&cYou can't increase warmup length anymore!")
						.amount(MathUtil.range(warmupLength, 1, 64))
						.makeMenuTool();
			}
		}

		// -----------------------------------------------------------------------------
		// Switch buttons
		// -----------------------------------------------------------------------------

		private final class WarmupEnabledButton extends Button {

			/**
			 * @see org.mineacademy.fo.menu.button.Button#onClickedInMenu(org.bukkit.entity.Player, org.mineacademy.fo.menu.Menu, org.bukkit.event.inventory.ClickType)
			 */
			@Override
			public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
				final boolean enabled = !group.isWarmupEnabled();

				group.setWarmupEnabled(enabled);
				group.save();

				restartMenu((enabled ? "&2Enabled" : "&4Disabled") + " warmup");
			}

			/**
			 * @see org.mineacademy.fo.menu.button.Button#getItem()
			 */
			@Override
			public ItemStack getItem() {
				final boolean enabled = group.isWarmupEnabled();

				return ItemCreator.of(enabled ? CompMaterial.LIME_DYE : CompMaterial.GRAY_DYE,
								enabled ? "&aEnabled" : "&cDisabled",
								"&7Decide whether there should be",
								"&7warmup before the fight.",
								"",
								"&eClick to " + (enabled ? "disable" : "enable") + " warmup!")
						.glow(enabled)
						.makeMenuTool();
			}
		}

		private final class CanPVPButton extends Button {

			/**
			 * @see org.mineacademy.fo.menu.button.Button#onClickedInMenu(org.bukkit.entity.Player, org.mineacademy.fo.menu.Menu, org.bukkit.event.inventory.ClickType)
			 */
			@Override
			public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
				final boolean pvp = !group.canPvPDuringWarmup();

				group.setPvpDuringWarmup(pvp);
				group.save();

				restartMenu((pvp ? "&2Enabled" : "&4Disabled") + " PvP during warmup");
			}

			/**
			 * @see org.mineacademy.fo.menu.button.Button#getItem()
			 */
			@Override
			public ItemStack getItem() {
				final boolean pvp = group.canPvPDuringWarmup();

				return ItemCreator.of(CompMaterial.STONE_SWORD,
								pvp ? "&aPvP Enabled" : "&cPvP Disabled",
								"&7Should players be able to attack",
								"&7other team's players during the warmup?",
								"",
								"&eClick to " + (pvp ? "disable" : "enable") + " PvP!")
						.glow(pvp)
						.makeMenuTool();
			}
		}

		private final class BordersEnabledButton extends Button {

			/**
			 * @see org.mineacademy.fo.menu.button.Button#onClickedInMenu(org.bukkit.entity.Player, org.mineacademy.fo.menu.Menu, org.bukkit.event.inventory.ClickType)
			 */
			@Override
			public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
				final boolean borders = !group.addBordersOnWarmup();

				group.setBordersDuringWarmup(borders);
				group.save();

				restartMenu((borders ? "&2Enabled" : "&4Disabled") + " borders");
			}

			/**
			 * @see org.mineacademy.fo.menu.button.Button#getItem()
			 */
			@Override
			public ItemStack getItem() {
				final boolean borders = group.addBordersOnWarmup();

				return ItemCreator.of(CompMaterial.RED_STAINED_GLASS,
								borders ? "&aAdd Borders To Warmup" : "&cNo Borders To Warmup",
								"&7Configure whether to display borders",
								"&7for players onto their team island",
								"&7during warmup.",
								"",
								"&eClick to " + (borders ? "disable" : "enable") + " team borders!")
						.glow(borders)
						.makeMenuTool();
			}
		}
	}
}
