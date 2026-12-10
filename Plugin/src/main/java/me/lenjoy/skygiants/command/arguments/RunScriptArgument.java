package me.lenjoy.skygiants.command.arguments;

import org.mineacademy.fo.command.SimpleSubCommand;
import org.mineacademy.fo.exception.FoScriptException;
import org.mineacademy.fo.model.JavaScriptExecutor;

public final class RunScriptArgument extends SimpleSubCommand {
	public RunScriptArgument() {
		super("run");

		setMinArguments(1);
		setUsage("<script>");
		setDescription("Runs a Java code from command.");
	}

	@Override
	protected void onCommand() {
		try {
			JavaScriptExecutor.run(joinArgs(0), getSender());
			tellSuccess("Script executed successfully.");
		} catch (final FoScriptException e) {
			tellError("Invalid script: " + e.getMessage());
		}

		// org.mineacademy.fo.PlayerUtil.normalize(player, false);
	}
}
