package me.lenjoy.skygiants.command;

import java.util.List;

import me.lenjoy.skygiants.model.Arena;
import me.lenjoy.skygiants.model.ArenaGroup;
import me.lenjoy.skygiants.model.ArenaPlayer;
import me.lenjoy.skygiants.model.ArenaRegistry;
import me.lenjoy.skygiants.settings.Messages;
import org.bukkit.entity.Player;
import org.mineacademy.fo.PlayerUtil;
import org.mineacademy.fo.RandomUtil;
import org.mineacademy.fo.command.SimpleSubCommand;
import org.mineacademy.fo.model.Replacer;

import lombok.NonNull;

public abstract class ArenaSubCommand extends SimpleSubCommand {

	protected ArenaSubCommand(@NonNull final String sublabel, final String permission, final String description, final String usage) {
		super(sublabel);

		setPermission(permission);
		setDescription(description);
		setUsage(usage);
	}

	/**
	 * Checks if the executor player isn't playing or editing any arena
	 */
	protected final void checkNotInArena() {
		checkConsole();

		final ArenaPlayer cache = ArenaPlayer.getCache(getPlayer());
		final Arena arena = cache.getArena();

		checkBoolean(arena == null, Replacer.replaceArray(Messages.Commands.Errors.ALREADY_PLAYING,
				"arena", arena != null ? arena.getName() : ""));
	}

	/**
	 * Checks if the executor player is playing or editing any arena
	 */
	protected final void checkInArena() {
		checkConsole();

		final ArenaPlayer cache = ArenaPlayer.getCache(getPlayer());

		checkBoolean(cache.getArena() != null, Messages.Commands.Errors.NOT_PLAYING);
	}

	/**
	 * Checks if the arena with the name at the given index is not loaded
	 *
	 * @param arg
	 */
	protected final void checkArenaNotLoaded(final int arg) {
		final Arena arena = ArenaRegistry.findArena(args[arg]);

		checkBoolean(arena == null, Replacer.replaceArray(Messages.Commands.Errors.ARENA_ALREADY_EXISTS,
				"arena", arena != null ? arena.getName() : ""));
	}

	/**
	 * Checks if the group with the name at the given index is not loaded
	 *
	 * @param arg
	 */
	protected final void checkGroupNotLoaded(final int arg) {
		final ArenaGroup group = ArenaRegistry.findGroup(args[arg]);

		checkBoolean(group == null, Replacer.replaceArray(Messages.Commands.Errors.GROUP_ALREADY_EXISTS,
				"group", group != null ? group.getName() : ""));
	}

	/**
	 * Tries to find the arena from the argument at the given index, or if it's a group,
	 * then returns a random arena from that group. Sends an error to the player if
	 * it couldn't find an arena or a group
	 *
	 * @param arg
	 * @return
	 */
	protected final Arena findArena(final int arg) {
		checkBoolean(args.length > arg, Messages.Commands.Errors.NO_ARENA);

		Arena arena = ArenaRegistry.findArena(args[arg]);

		// Try to find group and get a random arena from it
		if (arena == null) {
			final ArenaGroup group = findGroup(arg);
			final List<Arena> arenas = group.getAvailableArenas();

			checkBoolean(!arenas.isEmpty(), Replacer.replaceArray(Messages.Commands.Errors.NO_AVAILABLE_ARENA,
					"group", group.getName()));

			arena = RandomUtil.nextItem(arenas);
		}

		checkNotNull(arena, Messages.Commands.Errors.NO_ARENA);

		return arena;
	}

	/**
	 * Tries to find the group from the argument at the given index, sending an error
	 * message to the player if not found
	 *
	 * @param arg
	 * @return
	 */
	protected final ArenaGroup findGroup(final int arg) {
		checkBoolean(args.length > arg, Messages.Commands.Errors.NO_GROUP);

		final ArenaGroup group = ArenaRegistry.findGroup(args[arg]);
		checkNotNull(group, Messages.Commands.Errors.NO_GROUP);

		return group;
	}

	@Override
	protected Player findPlayerInternal(final String name) {
		return PlayerUtil.getPlayerByNickNoVanish(name);
	}
}
