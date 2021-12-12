package me.lenjoy.skygiants.command.arguments;

import org.mineacademy.fo.command.SimpleSubCommand;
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
		JavaScriptExecutor.run(joinArgs(0), getSender());
	}
}
