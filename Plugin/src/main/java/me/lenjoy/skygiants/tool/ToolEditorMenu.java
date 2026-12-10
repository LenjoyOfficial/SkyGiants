package me.lenjoy.skygiants.tool;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import me.lenjoy.skygiants.model.ArenaJoinMode;
import me.lenjoy.skygiants.model.SGPlayer;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaPlayer;
import me.lenjoy.skygiants.model.arena.ArenaSettings;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.model.Tuple;
import org.mineacademy.fo.region.Region;
import org.mineacademy.fo.remain.CompMaterial;
import org.mineacademy.fo.visual.VisualTool;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ToolEditorMenu extends VisualTool {

	@Getter
	private static final ToolEditorMenu instance = new ToolEditorMenu();

	private final Map<Block, Tuple<String, CompMaterial> /* Block name, mask */> cornerDisplay = new HashMap<>();

	/**
	 * @see org.mineacademy.fo.visual.VisualTool#handleBlockClick(org.bukkit.entity.Player, org.bukkit.event.inventory.ClickType, org.bukkit.block.Block)
	 */
	@Override
	protected void handleBlockClick(final Player player, final ClickType click, final Block block) {
		handleAirClick(player, click);
	}

	/**
	 * @see org.mineacademy.fo.visual.VisualTool#handleAirClick(org.bukkit.entity.Player, org.bukkit.event.inventory.ClickType)
	 */
	@Override
	protected void handleAirClick(final Player player, final ClickType click) {
		if (!click.isRightClick())
			return;

		final Arena arena = SGPlayer.getArena(player);
		if (arena == null)
			return;

		final ArenaPlayer ingameData = arena.getIngameData(player);

		if (ingameData.getMode() == ArenaJoinMode.EDITING)
			arena.openEditorMenu(player);
	}

	/**
	 * @see org.mineacademy.fo.menu.tool.Tool#getItem()
	 */
	@Override
	public ItemStack getItem() {
		return ItemCreator.of(CompMaterial.CRAFTING_TABLE,
						"&aArena Editor &7(Right Click)",
						"&7Right Click to open the arena editor!")
				.make();
	}

	/**
	 * @see org.mineacademy.fo.menu.tool.Tool#autoCancel()
	 */
	@Override
	protected boolean autoCancel() {
		return true;
	}

	/**
	 * Hides all visualized locations for the given player
	 *
	 * @param player
	 */
	public void stopVisualizing(final Player player) {
		if (hasToolInHand(player))
			onHotbarDefocused(player);
	}

	/**
	 * @see org.mineacademy.fo.visual.VisualTool#getVisualizedPoints(org.bukkit.entity.Player)
	 */
	@Override
	protected List<Location> getVisualizedPoints(final Player player) {
		final ArenaSettings settings = SGPlayer.getArena(player).getSettings();

		final List<Location> corners = new ArrayList<>();
		final Region arena = settings.getArenaRegion();
		final Region center = settings.getCenterRegion();
		final Region waiting = settings.getWaitingRegion();

		cornerDisplay.clear();

		putLocation(arena.getPrimary(), corners, "&eArena Corner &2#1", CompMaterial.GOLD_BLOCK);
		putLocation(arena.getSecondary(), corners, "&eArena Corner &9#2", CompMaterial.GOLD_BLOCK);
		putLocation(center.getPrimary(), corners, "&aCenter Corner &2#1", CompMaterial.EMERALD_BLOCK);
		putLocation(center.getSecondary(), corners, "&aCenter Corner &9#2", CompMaterial.EMERALD_BLOCK);
		putLocation(waiting.getPrimary(), corners, "&7Waiting Corner &2#1", CompMaterial.IRON_BLOCK);
		putLocation(waiting.getSecondary(), corners, "&7Waiting Corner &9#2", CompMaterial.IRON_BLOCK);

		return corners;
	}

	// Helper method
	private void putLocation(final Location corner, final List<Location> list, final String name, final CompMaterial mask) {
		if (corner != null) {
			list.add(corner);
			cornerDisplay.put(corner.getBlock(), new Tuple<>(name, mask));
		}
	}

	/**
	 * @see org.mineacademy.fo.visual.VisualTool#getBlockName(org.bukkit.block.Block, org.bukkit.entity.Player)
	 */
	@Override
	protected String getBlockName(final Block block, final Player player) {
		return cornerDisplay.get(block).getKey();
	}

	/**
	 * @see org.mineacademy.fo.visual.VisualTool#getBlockMask(org.bukkit.block.Block, org.bukkit.entity.Player)
	 */
	@Override
	protected CompMaterial getBlockMask(final Block block, final Player player) {
		return cornerDisplay.get(block).getValue();
	}
}
