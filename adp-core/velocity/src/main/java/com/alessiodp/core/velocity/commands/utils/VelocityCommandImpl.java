package com.alessiodp.core.velocity.commands.utils;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.commands.utils.ADPMainCommand;
import com.alessiodp.core.velocity.user.VelocityUser;
import com.velocitypowered.api.command.SimpleCommand;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class VelocityCommandImpl implements SimpleCommand {
	private final ADPPlugin plugin;
	@Setter @Getter private ADPMainCommand mainCommand;
	
	public VelocityCommandImpl(@NotNull ADPPlugin plugin, @NotNull ADPMainCommand mainCommand) {
		this.plugin = plugin;
		this.mainCommand = mainCommand;
	}
	
	@Override
	public void execute(Invocation invocation) {
		mainCommand.onCommand(new VelocityUser(plugin, invocation.source()), invocation.alias(), invocation.arguments());
	}
	
	@Override
	public List<String> suggest(Invocation invocation) {
		return mainCommand.onTabComplete(new VelocityUser(plugin, invocation.source()), invocation.arguments());
	}
	
	@Override
	public CompletableFuture<List<String>> suggestAsync(Invocation invocation) {
		return CompletableFuture.completedFuture(mainCommand.onTabComplete(new VelocityUser(plugin, invocation.source()), invocation.arguments()));
	}
	
	@Override
	public boolean hasPermission(Invocation invocation) {
		return SimpleCommand.super.hasPermission(invocation);
	}
}
