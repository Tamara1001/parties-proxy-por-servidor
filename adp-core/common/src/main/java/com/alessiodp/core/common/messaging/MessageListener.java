package com.alessiodp.core.common.messaging;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.messaging.bungee.BungeecordListener;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public abstract class MessageListener {
	protected final ADPPlugin plugin;
	protected final BungeecordListener bungeecordListener;
	
	/**
	 * Register listener
	 */
	public void register() {
		bungeecordListener.register();
	}
	
	/**
	 * Unregister listener
	 */
	public void unregister() {
		bungeecordListener.unregister();
	}
}
