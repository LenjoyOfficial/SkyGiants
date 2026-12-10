package me.lenjoy.skygiants.menu;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import me.lenjoy.skygiants.model.ArenaRegistry;
import me.lenjoy.skygiants.model.arena.ArenaGroup;
import org.bukkit.DyeColor;
import org.bukkit.block.banner.PatternType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.MathUtil;
import org.mineacademy.fo.ReflectionUtil;
import org.mineacademy.fo.TimeUtil;
import org.mineacademy.fo.menu.Menu;
import org.mineacademy.fo.menu.MenuQuantitable;
import org.mineacademy.fo.menu.button.Button;
import org.mineacademy.fo.menu.button.ButtonMenu;
import org.mineacademy.fo.menu.button.ButtonRemove;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.menu.model.MenuQuantity;
import org.mineacademy.fo.remain.CompMaterial;
import org.mineacademy.fo.remain.CompSound;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

/**
 * A menu for editing an arena group's settings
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

		teamSizeButton = new IntSettingButton(
				"team size",
				group::getTeamSize,
				group::setTeamSize,
				() -> 1,
				() -> 10,
				value -> ItemCreator.of(CompMaterial.MAGENTA_BANNER,
								"&aTeam Size: " + value,
								"&7The maximum amount of players",
								"&7who can join a team.")
						.pattern(DyeColor.GREEN, PatternType.STRIPE_TOP)
						.pattern(DyeColor.ORANGE, ReflectionUtil.lookupLegacyEnum(PatternType.class, "HALF_HORIZONTAL_MIRROR", "HALF_HORIZONTAL_BOTTOM"))
						.pattern(DyeColor.BLUE, PatternType.STRIPE_BOTTOM)
		);
		minPlayersButton = new IntSettingButton(
				"minimum players",
				group::getMinPlayers,
				group::setMinPlayers,
				() -> 2,
				() -> group.getTeamSize() * 2,
				value -> ItemCreator.of(CompMaterial.PLAYER_HEAD,
						"&aMinimum Players: " + value,
						"&7The amount of players required",
						"&7to join a lobby to start the game.")
		);
		goldsPerSecondButton = new IntSettingButton(
				"golds per second",
				group::getGoldsPerSecond,
				group::setGoldsPerSecond,
				() -> 1,
				() -> 20,
				value -> ItemCreator.of(CompMaterial.GOLD_INGOT,
						"&aGolds Per Second: " + value,
						"&7The amount of gold players get",
						"&7every second.")
		);

		giantHealthButton = new IntSettingButton(
				"giant health",
				group::getGiantHealth,
				group::setGiantHealth,
				() -> 50,
				() -> 1000,
				value -> ItemCreator.of(CompMaterial.ZOMBIE_HEAD,
						"&aGiant Health: " + value,
						"&7The health of each team's giant.")
		);
		beastHealthButton = new IntSettingButton(
				"beast health",
				group::getBeastHealth,
				group::setBeastHealth,
				() -> 50,
				() -> 1000,
				value -> ItemCreator.of(CompMaterial.PLAYER_HEAD,
						"&aBeast Health: " + value,
						"&7The max health of a spawned beast.")
						.skullSkin("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODkwOTFkNzllYTBmNTllZjdlZjk0ZDdiYmE2ZTVmMTdmMmY3ZDQ1NzJjNDRmOTBmNzZjNDgxOWE3MTQifX19")
		);

		warmupMenuButton = new ButtonMenu(new WarmupMenu(), CompMaterial.STONE_PICKAXE,
				"&aEdit Warmup Settings",
				"&7Browse the options for the warmup",
				"&7before the fight including enabling it,",
				"&7its length and more.",
				"",
				"&eClick to open the warmup menu!");

		gameLengthButton = new IntSettingButton(
				"game length",
				group::getGameLength,
				group::setGameLength,
				() -> 60,
				() -> 60 * 60,
				value -> ItemCreator.of(CompMaterial.DIAMOND_SWORD,
								"&aGame Length: " + TimeUtil.formatTimeGeneric(value),
								"&7The length of the game until it ends.")
						.glow(true)
		);
		timeBetweenBeastsButton = new IntSettingButton(
				"time between beasts",
				group::getTimeBetweenBeasts,
				group::setTimeBetweenBeasts,
				() -> 10,
				() -> 5 * 60,
				value -> ItemCreator.of(CompMaterial.CLOCK,
								"&aTime Between Beasts: " + TimeUtil.formatTimeGeneric(value),
								"&7The time between the death of a beast",
								"&7and the spawn of the next beast.")
						.glow(true)
		);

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

	@Override
	protected int getReturnButtonPosition() {
		return 40;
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

			enabledButton = new BooleanToggleButton(
					"warmup",
					group::isWarmupEnabled,
					group::setWarmupEnabled,
					enabled -> ItemCreator.of(enabled ? CompMaterial.LIME_DYE : CompMaterial.GRAY_DYE,
									enabled ? "&aEnabled" : "&cDisabled",
									"&7Decide whether there should be",
									"&7warmup before the fight.")
			);
			bordersEnabledButton = new BooleanToggleButton(
					"borders",
					group::addBordersOnWarmup,
					group::setBordersDuringWarmup,
					enabled -> ItemCreator.of(CompMaterial.RED_STAINED_GLASS,
									enabled ? "&aBorders Enabled" : "&cBorders Disabled",
									"&7Configure whether to display borders",
									"&7for players onto their team island",
									"&7during warmup.")
			);
			canPVPButton = new BooleanToggleButton(
					"PvP during warmup",
					group::canPvPDuringWarmup,
					group::setPvpDuringWarmup,
					enabled -> ItemCreator.of(CompMaterial.STONE_SWORD,
									enabled ? "&aPvP Enabled" : "&cPvP Disabled",
									"&7Should players be able to attack",
									"&7other team's players during the warmup?")
			);

			lengthButton = new IntSettingButton(
					"warmup length",
					group::getWarmupLength,
					group::setWarmupLength,
					() -> 5,
					() -> 5 * 60,
					value -> ItemCreator.of(CompMaterial.CLOCK,
									"&aWarmup Length: " + TimeUtil.formatTimeGeneric(value),
									"&7The length of the warmup before",
									"&7the fight begins.")
			);
		}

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

		@Override
		protected int getReturnButtonPosition() {
			return 31;
		}

		@Override
		public int getQuantityButtonPosition() {
			return 35;
		}
	}

	@RequiredArgsConstructor
	private final class IntSettingButton extends Button {

		private final String name;
		private final Supplier<Integer> getter;
		private final Consumer<Integer> setter;
		private final Supplier<Integer> minGetter;
		private final Supplier<Integer> maxGetter;
		private final Function<Integer, ItemCreator> item;

		@Override
		public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
			final int amount = (int) getNextQuantityPercent(click);
			final int min = minGetter.get();
			final int max = maxGetter.get();
			final int value = getter.get();

			setter.accept(MathUtil.range(value + amount, min, max));
			group.save();

			final boolean increased = amount >= 0;
			CompSound.BLOCK_NOTE_BLOCK_HAT.play(player, 1.0f, increased ? 1 : 0.5f);
			menu.restartMenu("&2" + (increased ? "Increased" : "Decreased") + " " + name + " by &1" + (int) quantity.getAmountPercent());
		}

		@Override
		public ItemStack getItem() {
			final int amount = (int) quantity.getAmountPercent();
			final int min = minGetter.get();
			final int max = maxGetter.get();
			final int value = getter.get();

			return item.apply(value)
					.lore(
							"",
							"&fMinimum: &a" + min + "&f, Maximum: &a" + max,
							value < max ? "&eLeft click to increase by &a" + amount + "&e!" : "&cYou can't increase " + name + " anymore!",
							value > min ? "&eRight click to decrease by &c" + amount + "&e!" : "&cYou can't decrease " + name + " anymore!"
					)
					.amount(value)
					.makeMenuTool();
		}
	}

	@RequiredArgsConstructor
	private final class BooleanToggleButton extends Button {

		private final String name;
		private final Supplier<Boolean> getter;
		private final Consumer<Boolean> setter;
		private final Function<Boolean, ItemCreator> item;

		@Override
		public void onClickedInMenu(final Player player, final Menu menu, final ClickType click) {
			final boolean enabled = !getter.get();

			setter.accept(enabled);
			group.save();

			menu.restartMenu((enabled ? "&2Enabled" : "&4Disabled") + " " + name);
		}

		@Override
		public ItemStack getItem() {
			final boolean enabled = getter.get();

			return item.apply(enabled)
					.lore(
							"",
							"&eClick to " + (enabled ? "disable" : "enable") + " " + name + "!"
					)
					.glow(enabled)
					.makeMenuTool();
		}
	}
}
