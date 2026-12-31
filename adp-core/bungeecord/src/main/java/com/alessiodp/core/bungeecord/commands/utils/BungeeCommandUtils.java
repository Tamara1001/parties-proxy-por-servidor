package com.alessiodp.core.bungeecord.commands.utils;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.commands.utils.ADPMainCommand;
import com.alessiodp.core.common.commands.utils.CommandUtils;
import com.alessiodp.core.common.configuration.Constants;
import com.alessiodp.core.common.utils.CommonUtils;
import net.md_5.bungee.api.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

public class BungeeCommandUtils extends CommandUtils {
	
	public BungeeCommandUtils(@NotNull ADPPlugin plugin, String commandOn, String commandOff) {
		super(plugin, commandOn, commandOff);
	}
	
	@Override
	public @NotNull RegisterResult register(@NotNull ADPMainCommand command) {
		RegisterResult ret = RegisterResult.FAILED;
		try {
			Plugin bungeePlugin = (Plugin) plugin.getBootstrap();
			BungeeCommandImpl bungeeCommandImplementation = new BungeeCommandImpl(plugin, command);
			
			bungeePlugin.getProxy().getPluginManager().registerCommand(bungeePlugin, bungeeCommandImplementation);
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
