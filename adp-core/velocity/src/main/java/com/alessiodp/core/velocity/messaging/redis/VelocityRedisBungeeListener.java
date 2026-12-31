package com.alessiodp.core.velocity.messaging.redis;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.velocity.addons.external.VelocityRedisBungeeHandler;
import lombok.RequiredArgsConstructor;

import java.util.Base64;

@RequiredArgsConstructor
public abstract class VelocityRedisBungeeListener {
	protected final ADPPlugin plugin;
	private final String channelId;
	private VelocityRedisBungeeHandler.VelocityRedisBungeeEventListener eventListener;
	
	private boolean registered = false;
	
	public void setup(boolean isEnabled) {
		if (!registered) {
			if (isEnabled) {
				VelocityRedisBungeeHandler.registerSubChannel(channelId);
				eventListener = new VelocityRedisBungeeHandler.VelocityRedisBungeeEventListener(this);
				plugin.registerListener(eventListener);
			}
		} else {
			if (!isEnabled) {
				VelocityRedisBungeeHandler.unregisterSubChannel(channelId);
				plugin.unregisterListener(eventListener);
				registered = false;
			}
		}
	}
	
	public void onMessageEvent(String channel, String message) {
		if (VelocityRedisBungeeHandler.isActive() && channel.equals(channelId)) {
			byte[] bytes = Base64.getDecoder().decode(message);
			plugin.getScheduler().runAsync(() -> {
				onMessageEvent(bytes);
			});
		}
	}
	
	protected abstract void onMessageEvent(byte[] bytes);
}
