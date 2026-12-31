package com.alessiodp.core.bungeecord.messaging.redis;

import com.alessiodp.core.bungeecord.addons.external.BungeeRedisBungeeHandler;
import com.alessiodp.core.common.ADPPlugin;
import lombok.RequiredArgsConstructor;

import java.util.Base64;

@RequiredArgsConstructor
public abstract class BungeeRedisBungeeListener {
	protected final ADPPlugin plugin;
	private final String channelId;
	private BungeeRedisBungeeHandler.BungeeRedisBungeeEventListener eventListener;
	
	private boolean registered = false;
	
	public void setup(boolean isEnabled) {
		if (!registered) {
			if (isEnabled) {
				BungeeRedisBungeeHandler.registerSubChannel(channelId);
				eventListener = new BungeeRedisBungeeHandler.BungeeRedisBungeeEventListener(this);
				plugin.registerListener(eventListener);
			}
		} else {
			if (!isEnabled) {
				BungeeRedisBungeeHandler.unregisterSubChannel(channelId);
				plugin.unregisterListener(eventListener);
				registered = false;
			}
		}
	}
	
	public void onMessageEvent(String channel, String message) {
		if (BungeeRedisBungeeHandler.isActive() && channel.equals(channelId)) {
			byte[] bytes = Base64.getDecoder().decode(message);
			plugin.getScheduler().runAsync(() -> {
				onMessageEvent(bytes);
			});
		}
	}
	
	protected abstract void onMessageEvent(byte[] bytes);
}
