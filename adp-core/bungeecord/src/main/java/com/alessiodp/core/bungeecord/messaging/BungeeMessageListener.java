package com.alessiodp.core.bungeecord.messaging;

import com.alessiodp.core.bungeecord.messaging.redis.BungeeRedisBungeeListener;
import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.messaging.MessageListener;
import com.alessiodp.core.common.messaging.bungee.BungeecordListener;
import org.jetbrains.annotations.NotNull;

public abstract class BungeeMessageListener extends MessageListener {
	private final BungeeRedisBungeeListener redisBungeeListener;
	
	public BungeeMessageListener(@NotNull ADPPlugin plugin, BungeecordListener bungeecordListener, BungeeRedisBungeeListener redisBungeeListener) {
		super(plugin, bungeecordListener);
		this.redisBungeeListener = redisBungeeListener;
	}
	
	public void setupRedis(boolean isEnabled) {
		redisBungeeListener.setup(isEnabled);
	}
}
