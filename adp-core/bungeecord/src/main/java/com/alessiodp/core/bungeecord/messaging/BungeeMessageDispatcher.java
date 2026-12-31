package com.alessiodp.core.bungeecord.messaging;

import com.alessiodp.core.bungeecord.messaging.redis.BungeeRedisBungeeDispatcher;
import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.messaging.MessageDispatcher;
import com.alessiodp.core.common.messaging.bungee.BungeecordDispatcher;

public abstract class BungeeMessageDispatcher extends MessageDispatcher {
	protected final BungeeRedisBungeeDispatcher redisBungeeDispatcher;
	
	public BungeeMessageDispatcher(ADPPlugin plugin, BungeecordDispatcher bungeeDispatcher, BungeeRedisBungeeDispatcher redisBungeeDispatcher) {
		super(plugin, bungeeDispatcher);
		this.redisBungeeDispatcher = redisBungeeDispatcher;
	}
	
	public void setupRedis(boolean isEnabled) {
		redisBungeeDispatcher.setup(isEnabled);
	}
}
