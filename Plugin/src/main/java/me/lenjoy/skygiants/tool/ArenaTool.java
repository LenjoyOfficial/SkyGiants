package me.lenjoy.skygiants.tool;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.mineacademy.fo.menu.model.ItemCreator;
import org.mineacademy.fo.menu.tool.Tool;

public abstract class ArenaTool extends Tool {

	private final ItemCreator creator;
	private final ItemStack item;

	/**
	 * Creates a new tool with the given item that is passed into {@link #getItem()}
	 *
	 * @param creator
	 */
	protected ArenaTool(final ItemCreator creator) {
		this.creator = creator;
		this.item = creator.make();
	}

	/**
	 * @see org.mineacademy.fo.menu.tool.Tool#getItem()
	 */
	@Override
	public final ItemStack getItem() {
		return item;
	}

	/**
	 * @see org.mineacademy.fo.menu.tool.Tool#autoCancel()
	 */
	@Override
	protected final boolean autoCancel() {
		return true;
	}

	/**
	 * @see org.mineacademy.fo.menu.tool.Tool#ignoreCancelled()
	 */
	@Override
	protected boolean ignoreCancelled() {
		return false;
	}

	/**
	 * Gives the player this tool item
	 *
	 * @param player
	 */
	public final void addItem(final Player player) {
		creator.give(player);
	}
}
