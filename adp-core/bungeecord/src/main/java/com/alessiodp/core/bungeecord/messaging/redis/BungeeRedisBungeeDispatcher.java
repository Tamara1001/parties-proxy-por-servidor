package com.alessiodp.core.bungeecord.messaging.redis;

import com.alessiodp.core.bungeecord.addons.external.BungeeRedisBungeeHandler;
import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.configuration.Constants;
import com.alessiodp.core.common.messaging.ADPPacket;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Base64;

@RequiredArgsConstructor
public abstract class BungeeRedisBungeeDispatcher {
	private final ADPPlugin plugin;
	private final String channelId;
	@Getter protected boolean registered = false;
	
	public void setup(boolean isEnabled) {
		if (!registered) {
			if (isEnabled) {
				BungeeRedisBungeeHandler.registerSubChannel(channelId);
				registered = true;
			}
		} else {
			if (!isEnabled) {
				BungeeRedisBungeeHandler.unregisterSubChannel(channelId);
				registered = false;
			}
		}
	}
	
	public void sendPacket(ADPPacket packet) {
		try {
			BungeeRedisBungeeHandler.sendChannelMessage(channelId, Base64.getEncoder().encodeToString(packet.build()));
		} catch (Exception ex) {
			plugin.getLoggerManager().logError(String.format(Constants.DEBUG_LOG_MESSAGING_SENT_FAILED, packet.getName()), ex);
		}
	}
}
