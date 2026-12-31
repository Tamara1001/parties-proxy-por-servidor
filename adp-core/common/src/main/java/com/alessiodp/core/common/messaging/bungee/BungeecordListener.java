package com.alessiodp.core.common.messaging.bungee;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.messaging.MessageChannel;
import org.jetbrains.annotations.NotNull;

public abstract class BungeecordListener {
	protected final ADPPlugin plugin;
	protected final boolean listenToMain;
	protected final boolean listenToSub;
	protected final boolean listenToBungeeCord;
	protected boolean registered = false;
	
	public BungeecordListener(@NotNull ADPPlugin plugin, boolean listenToMain, boolean listenToSub, boolean listenToBungeeCord) {
		this.plugin = plugin;
		this.listenToMain = listenToMain;
		this.listenToSub = listenToSub;
		this.listenToBungeeCord = listenToBungeeCord;
	}
	
	/**
	 * Register message listener
	 */
	public void register() {
		if (!registered) {
			if (listenToMain) {
				registerChannel(MessageChannel.MAIN);
			}
			if (listenToSub) {
				registerChannel(MessageChannel.SUB);
			}
			if (listenToBungeeCord) {
				registerChannel(MessageChannel.BUNGEECORD);
			}
			registerListener();
			registered = true;
		}
	}
	
	/**
	 * Unregister message listener
	 */
	public void unregister() {
		if (registered) {
			if (listenToMain) {
				unregisterChannel(MessageChannel.MAIN);
			}
			if (listenToSub) {
				unregisterChannel(MessageChannel.SUB);
			}
			if (listenToBungeeCord) {
				unregisterChannel(MessageChannel.BUNGEECORD);
			}
			unregisterListener();
			registered = false;
		}
	}
	
	/**
	 * Register a messaging channel
	 *
	 * @param channel the channel to register
	 */
	protected abstract void registerChannel(@NotNull MessageChannel channel);
	
	/**
	 * Unregister a messaging channel
	 *
	 * @param channel the channel to unregister
	 */
	protected abstract void unregisterChannel(@NotNull MessageChannel channel);
	
	/**
	 * Register listener
	 */
	public abstract void registerListener();
	
	/**
	 * Unregister listener
	 */
	public abstract void unregisterListener();
}
