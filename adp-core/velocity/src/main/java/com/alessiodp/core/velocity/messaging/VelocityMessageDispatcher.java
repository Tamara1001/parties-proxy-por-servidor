package com.alessiodp.core.velocity.messaging;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.messaging.MessageDispatcher;
import com.alessiodp.core.common.messaging.bungee.BungeecordDispatcher;
import com.alessiodp.core.velocity.messaging.redis.VelocityRedisBungeeDispatcher;
import org.jetbrains.annotations.NotNull;

public abstract class VelocityMessageDispatcher extends MessageDispatcher {
	protected final VelocityRedisBungeeDispatcher redisBungeeDispatcher;
	
	public VelocityMessageDispatcher(@NotNull ADPPlugin plugin, BungeecordDispatcher bungeeDispatcher, VelocityRedisBungeeDispatcher redisBungeeDispatcher) {
		super(plugin, bungeeDispatcher);
		this.redisBungeeDispatcher = redisBungeeDispatcher;
	}
	
	public void setupRedis(boolean isEnabled) {
		redisBungeeDispatcher.setup(isEnabled);
	}
}
