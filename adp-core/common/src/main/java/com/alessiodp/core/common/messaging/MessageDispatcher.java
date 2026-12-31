package com.alessiodp.core.common.messaging;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.messaging.bungee.BungeecordDispatcher;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public abstract class MessageDispatcher {
	protected final ADPPlugin plugin;
	protected final BungeecordDispatcher bungeeDispatcher;
	
	/**
	 * Register dispatcher
	 */
	public void register() {
		bungeeDispatcher.register();
	}
	
	/**
	 * Unregister dispatcher
	 */
	public void unregister() {
		bungeeDispatcher.unregister();
	}
}
