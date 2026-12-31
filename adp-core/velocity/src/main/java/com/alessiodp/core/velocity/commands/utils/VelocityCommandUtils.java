package com.alessiodp.core.velocity.commands.utils;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.commands.utils.ADPMainCommand;
import com.alessiodp.core.common.commands.utils.CommandUtils;
import com.alessiodp.core.common.configuration.Constants;
import com.alessiodp.core.common.utils.CommonUtils;
import com.alessiodp.core.velocity.bootstrap.ADPVelocityBootstrap;
import com.velocitypowered.api.command.CommandMeta;
import org.jetbrains.annotations.NotNull;

public class VelocityCommandUtils extends CommandUtils {
	
	public VelocityCommandUtils(@NotNull ADPPlugin plugin, String commandOn, String commandOff) {
		super(plugin, commandOn, commandOff);
	}
	
	@Override
	public @NotNull RegisterResult register(@NotNull ADPMainCommand command) {
		RegisterResult ret = RegisterResult.FAILED;
		try {
			ADPVelocityBootstrap velocityPlugin = (ADPVelocityBootstrap) plugin.getBootstrap();
			VelocityCommandImpl velocityCommandImplementation = new VelocityCommandImpl(plugin, command);
			
			CommandMeta meta = velocityPlugin.getServer().getCommandManager().metaBuilder(command.getCommandName())
					.aliases(command.getAliases().toArray(new String[0]))
					.build();
			velocityPlugin.getServer().getCommandManager().register(meta, velocityCommandImplementation);
			ret = RegisterResult.SUCCESSFUL;
			
			plugin.getLoggerManager().logDebug(String.format(Constants.DEBUG_CMD_SETUP_REGISTER_MAINCOMMAND,
					CommonUtils.toLowerCase(command.getCommandName()),
					CommonUtils.toLowerCase(ret.name())), true);
		} catch (Exception ex) {
			plugin.getLoggerManager().logError(Constants.DEBUG_CMD_SETUP_REGISTER_FAILED, ex);
		}
		return ret;
	}
}
