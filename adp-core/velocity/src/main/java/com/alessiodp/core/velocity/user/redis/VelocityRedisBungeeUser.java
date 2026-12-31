package com.alessiodp.core.velocity.user.redis;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.velocity.addons.external.VelocityRedisBungeeHandler;
import com.alessiodp.core.velocity.bootstrap.ADPVelocityBootstrap;
import com.alessiodp.core.velocity.user.VelocityUser;
import com.imaginarycode.minecraft.redisbungee.RedisBungeeAPI;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import com.velocitypowered.api.proxy.server.ServerInfo;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class VelocityRedisBungeeUser extends VelocityUser {
	private final UUID uuid;
	
	public VelocityRedisBungeeUser(@NotNull ADPPlugin plugin, CommandSource sender, UUID uuid) {
		super(plugin, sender);
		this.uuid = uuid;
	}
	
	@Override
	public UUID getUUID() {
		return uuid;
	}
	
	@Override
	public boolean hasPermission(@NotNull String permission) {
		if (sender == null)
			return false;
		return super.hasPermission(permission);
	}
	
	@Override
	public String getDynamicPermission(@NotNull String startsWith) {
		if (sender == null)
			return null;
		return super.getDynamicPermission(startsWith);
	}
	
	@Override
	public boolean isPlayer() {
		if (sender == null)
			return true;
		return super.isPlayer();
	}
	
	@Override
	public @Nullable String getName() {
		if (sender == null)
			return RedisBungeeAPI.getRedisBungeeApi().getNameFromUuid(uuid);
		return super.getName();
		
	}
	
	@Override
	public @Nullable String getDisplayName() {
		if (sender == null)
			return getName();
		return super.getDisplayName();
	}
	
	@Override
	public boolean isVanished() {
		if (sender == null)
			return false;
		return super.isVanished();
	}
	
	@Override
	public boolean isInsideNetwork() {
		if (sender == null)
			return false; // The user is not inside the current network but in Redis
		return super.isInsideNetwork();
	}
	
	@Override
	public @NotNull String getServerName() {
		if (sender == null) {
			return VelocityRedisBungeeHandler.getServerNameOf(uuid);
		}
		return super.getServerName();
	}
	
	@Override
	public @Nullable RegisteredServer getServer() {
		if (sender == null) {
			ServerInfo serverInfo = VelocityRedisBungeeHandler.getServerOf(uuid);
			if (serverInfo != null && serverInfo.getName() != null)
				return ((ADPVelocityBootstrap) plugin.getBootstrap()).getServer().getServer(serverInfo.getName()).orElse(null);
		}
		return super.getServer();
	}
	
	@Override
	public void sendMessage(@NotNull String message, boolean colorTranslation) {
		if (sender == null) {
			if (VelocityRedisBungeeHandler.getInstance() != null)
				VelocityRedisBungeeHandler.getInstance().sendMessage(this, message, colorTranslation);
		} else
			super.sendMessage(message, colorTranslation);
	}
	
	@Override
	public void sendTitle(@NotNull String message, int fadeInTime, int showTime, int fadeOutTime) {
		if (sender == null) {
			if (VelocityRedisBungeeHandler.getInstance() != null)
				VelocityRedisBungeeHandler.getInstance().sendTitle(this, message, fadeInTime, showTime, fadeOutTime);
		} else
			super.sendTitle(message, fadeInTime, showTime, fadeOutTime);
	}
	
	@Override
	public void chat(@NotNull String messageToSend) {
		if (sender == null) {
			if (VelocityRedisBungeeHandler.getInstance() != null)
				VelocityRedisBungeeHandler.getInstance().sendChat(this, messageToSend);
		} else
			super.chat(messageToSend);
	}
}
