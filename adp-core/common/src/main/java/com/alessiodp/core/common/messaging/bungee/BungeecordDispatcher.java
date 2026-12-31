package com.alessiodp.core.common.messaging.bungee;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.messaging.ADPPacket;
import com.alessiodp.core.common.messaging.MessageChannel;
import com.alessiodp.core.common.user.User;
import org.jetbrains.annotations.NotNull;

public abstract class BungeecordDispatcher {
	protected final ADPPlugin plugin;
	protected final boolean sendToMain;
	protected final boolean sendToSub;
	protected final boolean sendToBungeeCord;
	protected boolean registered = false;
	
	public BungeecordDispatcher(@NotNull ADPPlugin plugin, boolean sendToMain, boolean sendToSub, boolean sendToBungeeCord) {
		this.plugin = plugin;
		this.sendToMain = sendToMain;
		this.sendToSub = sendToSub;
		this.sendToBungeeCord = sendToBungeeCord;
	}
	
	/**
	 * Register dispatcher
	 */
	public void register() {
		if (!registered) {
			if (sendToMain) {
				registerChannel(MessageChannel.MAIN);
			}
			if (sendToSub) {
				registerChannel(MessageChannel.SUB);
			}
			if (sendToBungeeCord) {
				registerChannel(MessageChannel.BUNGEECORD);
			}
			registered = true;
		}
	}
	
	/**
	 * Unregister dispatcher
	 */
	public void unregister() {
		if (registered) {
			if (sendToMain) {
				unregisterChannel(MessageChannel.MAIN);
			}
			if (sendToSub) {
				unregisterChannel(MessageChannel.SUB);
			}
			if (sendToBungeeCord) {
				unregisterChannel(MessageChannel.BUNGEECORD);
			}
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
	 * Send a packet
	 *
	 * @param packet the packet to send
	 * @param channel the channel to use
	 * @return true if sent successfully
	 */
	public boolean sendPacket(@NotNull ADPPacket packet, @NotNull MessageChannel channel) {
		return sendPacket(packet, channel, true);
	}
	
	/**
	 * Send a packet
	 *
	 * @param packet the packet to send
	 * @param channel the channel to use
	 * @param log enable debug logs
	 * @return true if sent successfully
	 */
	public abstract boolean sendPacket(@NotNull ADPPacket packet, @NotNull MessageChannel channel, boolean log);
	
	/**
	 * Send a packet
	 *
	 * @param packet the packet to send
	 * @param user the user where to send the packet
	 * @param channel the channel to use
	 * @return true if sent successfully
	 */
	public boolean sendPacketToUser(@NotNull ADPPacket packet, @NotNull User user, @NotNull MessageChannel channel) {
		return sendPacketToUser(packet, user, channel, true);
	}
	
	/**
	 * Send a packet
	 *
	 * @param packet the packet to send
	 * @param user the user where to send the packet
	 * @param channel the channel to use
	 * @param log enable debug logs
	 * @return true if sent successfully
	 */
	public abstract boolean sendPacketToUser(@NotNull ADPPacket packet, @NotNull User user, @NotNull MessageChannel channel, boolean log);
	
	
	/**
	 * Send a forward packet that will be dispatched to every server.
	 * This is supported by BungeeCord channel only.
	 *
	 * @param packet the packet to send
	 * @return true if sent successfully
	 */
	public boolean sendForwardPacket(@NotNull ADPPacket packet) {
		return sendForwardPacket(packet, true);
	}
	
	/**
	 * Send a forward packet that will be dispatched to every server.
	 * This is supported by BungeeCord channel only.
	 *
	 * @param packet the packet to send
	 * @param log enable debug logs
	 * @return true if sent successfully
	 */
	public abstract boolean sendForwardPacket(@NotNull ADPPacket packet, boolean log);
}
