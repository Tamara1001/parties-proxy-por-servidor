package com.alessiodp.core.bungeecord.addons.external;

import com.alessiodp.core.bungeecord.messaging.BungeeMessageDispatcher;
import com.alessiodp.core.bungeecord.messaging.BungeeMessageListener;
import com.alessiodp.core.bungeecord.messaging.redis.BungeeRedisBungeeListener;
import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.configuration.Constants;
import com.alessiodp.core.common.user.User;
import com.imaginarycode.minecraft.redisbungee.RedisBungeeAPI;
import com.imaginarycode.minecraft.redisbungee.events.PubSubMessageEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public abstract class BungeeRedisBungeeHandler {
	@Getter protected static BungeeRedisBungeeHandler instance;
	protected final ADPPlugin plugin;
	private static final String ADDON_NAME = "RedisBungee";
	
	protected static boolean active = false;
	protected static RedisBungeeAPI api;
	
	public BungeeRedisBungeeHandler(@NotNull ADPPlugin plugin) {
		this.plugin = plugin;
		instance = this;
	}
	
	public void init(boolean enabled) {
		active = false;
		
		if (enabled) {
			if (ProxyServer.getInstance().getPluginManager().getPlugin(ADDON_NAME) != null) {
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
		((BungeeMessageDispatcher) plugin.getMessenger().getMessageDispatcher()).setupRedis(active);
		((BungeeMessageListener) plugin.getMessenger().getMessageListener()).setupRedis(active);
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
	public static class BungeeRedisBungeeEventListener implements Listener {
		private final BungeeRedisBungeeListener listener;
		
		@EventHandler
		public void onMessageEvent(PubSubMessageEvent event) {
			listener.onMessageEvent(event.getChannel(), event.getMessage());
		}
	}
}
