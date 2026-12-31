package com.alessiodp.core.common.commands.utils;

import com.alessiodp.core.common.commands.list.ADPCommand;
import com.alessiodp.core.common.user.User;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ADPExecutableCommand {
	/**
	 * Command enum
	 *
	 * @return the command enum
	 */
	@NotNull ADPCommand getCommand();
	
	/**
	 * Name of this command
	 *
	 * @return the command name
	 */
	@NotNull String getCommandName();
	
	/**
	 * Is this command listed in help page
	 *
	 * @return true if this command is listed in help page
	 */
	boolean isListedInHelp();
	
	/**
	 * Get the command description
	 *
	 * @return the command description
	 */
	@Nullable String getDescription();
	
	/**
	 * Get the command help
	 *
	 * @return the command help
	 */
	@NotNull String getHelp();
	
	/**
	 * Get the command syntax
	 *
	 * @return the command syntax
	 */
	@NotNull String getSyntax();
	
	/**
	 * Get the command syntax for the given user
	 *
	 * @param user the user for the syntax
	 * @return the command syntax
	 */
	default @NotNull String getSyntaxForUser(User user) {
		return getSyntax();
	}
	
	/**
	 * Get the console command syntax
	 *
	 * @return syntax of the command run in console
	 */
	default @NotNull String getConsoleSyntax() {
		return getSyntax();
	}
	
	/**
	 * Get the run command command syntax
	 *
	 * @return the run command syntax
	 */
	@NotNull String getRunCommand();
	
	/**
	 * Is the command executable by console
	 *
	 * @return true if is executable
	 */
	boolean isExecutableByConsole();
}
