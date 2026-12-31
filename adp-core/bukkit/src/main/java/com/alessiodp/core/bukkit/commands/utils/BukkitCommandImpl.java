package com.alessiodp.core.bukkit.commands.utils;

import com.alessiodp.core.bukkit.user.BukkitUser;
import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.commands.utils.ADPMainCommand;
import com.alessiodp.core.common.utils.CommonUtils;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class BukkitCommandImpl extends Command implements CommandExecutor {
	private final ADPPlugin plugin;
	@Setter @Getter private ADPMainCommand mainCommand;
	
	public BukkitCommandImpl(@NotNull ADPPlugin plugin, @NotNull ADPMainCommand mainCommand) {
		super(mainCommand.getCommandName());
		this.plugin = plugin;
		this.mainCommand = mainCommand;
		super.description = CommonUtils.getOr(mainCommand.getDescription(), "");
		super.setAliases(mainCommand.getAliases());
	}
	
	@Override
	public boolean execute(@NotNull CommandSender commandSender, @NotNull String cmd, String[] args) {
		return this.onCommand(commandSender,this, cmd, args);
	}
	
	@Override
	public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, String[] args) {
		return mainCommand.onCommand(new BukkitUser(plugin, commandSender), cmd, args);
	}
	
	@Override
	public @NotNull List<String> tabComplete(@NotNull CommandSender commandSender, @NotNull String alias, String[] args) {
		return mainCommand.onTabComplete(new BukkitUser(plugin, commandSender), args);
	}
}
