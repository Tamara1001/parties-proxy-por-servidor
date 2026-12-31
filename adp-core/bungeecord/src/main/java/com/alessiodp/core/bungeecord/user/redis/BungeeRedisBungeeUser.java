package com.alessiodp.core.bungeecord.user.redis;

import com.alessiodp.core.bungeecord.addons.external.BungeeRedisBungeeHandler;
import com.alessiodp.core.bungeecord.bootstrap.ADPBungeeBootstrap;
import com.alessiodp.core.bungeecord.user.BungeeUser;
import com.alessiodp.core.common.ADPPlugin;
import com.imaginarycode.minecraft.redisbungee.RedisBungeeAPI;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.config.ServerInfo;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class BungeeRedisBungeeUser extends BungeeUser {
	private final UUID uuid;
	
	public BungeeRedisBungeeUser(@NotNull ADPPlugin plugin, CommandSender sender, UUID uuid) {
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
			return BungeeRedisBungeeHandler.getServerNameOf(uuid);
		}
		return super.getServerName();
	}
	
	@Override
	public @Nullable ServerInfo getServer() {
		if (sender == null) {
			String serverName = BungeeRedisBungeeHandler.getServerNameOf(uuid);
			if (!serverName.isEmpty())
				return ((ADPBungeeBootstrap) plugin.getBootstrap()).getProxy().getServerInfo(serverName);
		}
		return super.getServer();
	}
	
	@Override
	public void sendMessage(@NotNull String message, boolean colorTranslation) {
		if (sender == null) {
			if (BungeeRedisBungeeHandler.getInstance() != null)
				BungeeRedisBungeeHandler.getInstance().sendMessage(this, message, colorTranslation);
		} else
			super.sendMessage(message, colorTranslation);
	}
	
	@Override
	public void sendTitle(@NotNull String message, int fadeInTime, int showTime, int fadeOutTime) {
		if (sender == null) {
			if (BungeeRedisBungeeHandler.getInstance() != null)
				BungeeRedisBungeeHandler.getInstance().sendTitle(this, message, fadeInTime, showTime, fadeOutTime);
		} else
			super.sendTitle(message, fadeInTime, showTime, fadeOutTime);
	}
	
	@Override
	public void chat(@NotNull String messageToSend) {
		if (sender == null) {
			if (BungeeRedisBungeeHandler.getInstance() != null)
				BungeeRedisBungeeHandler.getInstance().sendChat(this, messageToSend);
		} else
			super.chat(messageToSend);
	}
	
	/*
	@Override
	public void sendMessage(@NotNull String message, boolean colorTranslation) {
		if (sender == null) {
			if (handlerMessage != null)
				handlerMessage.sendMessage();
		} else
			super.sendMessage(message, colorTranslation);
	}
	
	@Override
	public void sendTitle(@NotNull String message, int fadeInTime, int showTime, int fadeOutTime) {
		if (sender == null) {
			if (handlerTitle != null)
				handlerTitle.sendTitle();
		} else
			super.sendTitle(message, fadeInTime, showTime, fadeOutTime);
	}
	
	@Override
	public void chat(@NotNull String messageToSend) {
		if (sender == null) {
			if (handlerChat != null)
				handlerChat.sendChat();
		} else
			super.chat(messageToSend);
	}
	
	@AllArgsConstructor
	public static abstract class RedisMessageHandler {
		private String message;
		private boolean colorTranslation;
		
		public abstract void sendMessage();
	}
	
	@AllArgsConstructor
	public static abstract class RedisTitleHandler {
		private String message;
		private int fadeInTime;
		private int showTime;
		private int fadeOutTime;
		
		public abstract void sendTitle();
	}
	
	@AllArgsConstructor
	public static abstract class RedisChatHandler {
		private String messageToSend;
		
		public abstract void sendChat();
	}*/
}
