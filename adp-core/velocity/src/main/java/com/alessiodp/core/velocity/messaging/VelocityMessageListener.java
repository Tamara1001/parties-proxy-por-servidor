package com.alessiodp.core.velocity.messaging;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.messaging.MessageListener;
import com.alessiodp.core.common.messaging.bungee.BungeecordListener;
import com.alessiodp.core.velocity.messaging.redis.VelocityRedisBungeeListener;
import org.jetbrains.annotations.NotNull;

public abstract class VelocityMessageListener extends MessageListener {
	private final VelocityRedisBungeeListener redisBungeeListener;
	
	public VelocityMessageListener(@NotNull ADPPlugin plugin, BungeecordListener bungeecordListener, VelocityRedisBungeeListener redisBungeeListener) {
		super(plugin, bungeecordListener);
		this.redisBungeeListener = redisBungeeListener;
	}
	
	public void setupRedis(boolean isEnabled) {
		redisBungeeListener.setup(isEnabled);
	}
}
