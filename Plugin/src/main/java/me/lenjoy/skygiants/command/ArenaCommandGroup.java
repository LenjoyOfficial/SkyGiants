package me.lenjoy.skygiants.command;

import me.lenjoy.skygiants.command.arguments.ReloadCommand;
import me.lenjoy.skygiants.command.arguments.RunScriptArgument;
import me.lenjoy.skygiants.command.arguments.TestArgument;
import me.lenjoy.skygiants.command.arguments.game.ArenasCommand;
import me.lenjoy.skygiants.command.arguments.game.JoinCommand;
import me.lenjoy.skygiants.command.arguments.game.LeaveCommand;
import me.lenjoy.skygiants.command.arguments.game.SpectateCommand;
import me.lenjoy.skygiants.command.arguments.manage.CreateArenaCommand;
import me.lenjoy.skygiants.command.arguments.manage.CreateGroupCommand;
import me.lenjoy.skygiants.command.arguments.manage.DeleteCommand;
import me.lenjoy.skygiants.command.arguments.manage.EditCommand;
import me.lenjoy.skygiants.command.arguments.manage.StopCommand;
import org.mineacademy.fo.annotation.AutoRegister;
import org.mineacademy.fo.command.SimpleCommandGroup;

@AutoRegister
public final class ArenaCommandGroup extends SimpleCommandGroup {

	@Override
	protected void registerSubcommands() {
		registerSubcommand(new ReloadCommand());

		registerSubcommand(new CreateArenaCommand());
		registerSubcommand(new CreateGroupCommand());
		registerSubcommand(new DeleteCommand());
		registerSubcommand(new EditCommand());
		registerSubcommand(new StopCommand());

		registerSubcommand(new ArenasCommand());
		registerSubcommand(new JoinCommand());
		registerSubcommand(new LeaveCommand());
		registerSubcommand(new SpectateCommand());

		registerSubcommand(new RunScriptArgument());
		registerSubcommand(new TestArgument());
	}
}
