package com.alessiodp.core.velocity.addons.external;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.configuration.Constants;
import com.alessiodp.core.common.user.User;
import com.alessiodp.core.velocity.bootstrap.ADPVelocityBootstrap;
import com.alessiodp.core.velocity.messaging.VelocityMessageDispatcher;
import com.alessiodp.core.velocity.messaging.VelocityMessageListener;
import com.alessiodp.core.velocity.messaging.redis.VelocityRedisBungeeListener;
import com.imaginarycode.minecraft.redisbungee.RedisBungeeAPI;
import com.imaginarycode.minecraft.redisbungee.events.PubSubMessageEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.proxy.server.ServerInfo;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public abstract class VelocityRedisBungeeHandler {
	@Getter protected static VelocityRedisBungeeHandler instance;
	protected final ADPPlugin plugin;
	private static final String ADDON_NAME = "redisbungee";
	
	protected static boolean active = false;
	protected static RedisBungeeAPI api;
	
	public VelocityRedisBungeeHandler(@NotNull ADPPlugin plugin) {
		this.plugin = plugin;
		instance = this;
	}
	
	public void init(boolean enabled) {
		active = false;
		
		if (enabled) {
			if (((ADPVelocityBootstrap) plugin.getBootstrap()).getServer().getPluginManager().getPlugin(ADDON_NAME).isPresent()) {
				api = RedisBungeeAPI.getRedisBungeeApi();
				
				if (api != null) {
					active = true;
					plugin.getLoggerManager().log(String.format(Constants.DEBUG_ADDON_HOOKED, ADDON_NAME));
				}
			} else {
				plugin.getLoggerManager().log(String.format(Constants.DEBUG_ADDON_FAILED, ADDON_NAME));
			}
		}
		
		// Reload Redis dispatcher/listener
		((VelocityMessageDispatcher) plugin.getMessenger().getMessageDispatcher()).setupRedis(active);
		((VelocityMessageListener) plugin.getMessenger().getMessageListener()).setupRedis(active);
	}
	
	public static boolean isActive() {
		return active;
	}
	
	public static boolean isPlayerOnline(UUID player) {
		return active && api.isPlayerOnline(player);
		
	}
	
	public static String getPlayerName(UUID player) {
		return active ? api.getNameFromUuid(player) : null;
	}
	
	public static ServerInfo getServerOf(UUID player) {
		return active ? api.getServerFor(player) : null;
	}
	
	public static String getServerNameOf(UUID player) {
		return active ? api.getServerNameFor(player) : "";
	}
	
	public static String getProxyId() {
		return active ? api.getProxyId() : null;
	}
	
	public static UUID getPlayerUuidByName(String player) {
		return active ? api.getUuidFromName(player) : null;
	}
	
	public static void registerSubChannel(String channel) {
		if (active)
			api.registerPubSubChannels(channel);
	}
	
	public static void unregisterSubChannel(String channel) {
		if (active)
			api.unregisterPubSubChannels(channel);
	}
	
	public static void sendChannelMessage(String channel, String message) {
		if (active)
			api.sendChannelMessage(channel, message);
	}
	
	public abstract void sendMessage(@NotNull User user, @NotNull String message, boolean colorTranslation);
	public abstract void sendTitle(@NotNull User user, @NotNull String message, int fadeInTime, int showTime, int fadeOutTime);
	public abstract void sendChat(@NotNull User user, @NotNull String messageToSend);
	
	@RequiredArgsConstructor
	public static class VelocityRedisBungeeEventListener {
		private final VelocityRedisBungeeListener listener;
		
		@Subscribe
		public void onMessageEvent(PubSubMessageEvent event) {
			listener.onMessageEvent(event.getChannel(), event.getMessage());
		}
	}
}
