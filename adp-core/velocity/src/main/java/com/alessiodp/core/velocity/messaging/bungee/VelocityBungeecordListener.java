package com.alessiodp.core.velocity.messaging.bungee;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.configuration.Constants;
import com.alessiodp.core.common.messaging.MessageChannel;
import com.alessiodp.core.common.messaging.bungee.BungeecordListener;
import com.alessiodp.core.velocity.bootstrap.ADPVelocityBootstrap;
import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteStreams;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PluginMessageEvent;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.messages.ChannelIdentifier;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

public abstract class VelocityBungeecordListener extends BungeecordListener {
	private final PacketListener listener;
	@Getter private final HashMap<MessageChannel, ChannelIdentifier> channels;
	
	public VelocityBungeecordListener(@NotNull ADPPlugin plugin, boolean listenToMain, boolean listenToSub) {
		super(plugin, listenToMain, listenToSub, false);
		listener = new PacketListener();
		channels = new HashMap<>();
	}
	
	@Override
	public void registerChannel(@NotNull MessageChannel channel) {
		ChannelIdentifier identifier = MinecraftChannelIdentifier.create(plugin.getPluginFallbackName(), channel.getId());
		((ADPVelocityBootstrap) plugin.getBootstrap()).getServer().getChannelRegistrar().register(identifier);
		getChannels().put(channel, identifier);
	}
	
	@Override
	public void unregisterChannel(@NotNull MessageChannel channel) {
		ChannelIdentifier identifier = getChannels().remove(channel);
		if (identifier != null)
			((ADPVelocityBootstrap) plugin.getBootstrap()).getServer().getChannelRegistrar().unregister(identifier);
	}
	
	@Override
	public void registerListener() {
		plugin.registerListener(listener);
	}
	
	@Override
	public void unregisterListener() {
		plugin.unregisterListener(listener);
	}
	
	/**
	 * Handle the message of the packet
	 *
	 * @param bytes the message
	 * @param channel the channel used
	 */
	protected abstract void handlePacket(byte[] bytes, @NotNull MessageChannel channel);
	
	public class PacketListener {
		@Subscribe
		public void onPluginMessageReceived(PluginMessageEvent event) {
			if (
					registered
							&& event.getSource() instanceof ServerConnection // Check if the sender is a server (not player)
			) {
				try {
					MessageChannel messageChannel = MessageChannel.parseAsVelocity(event.getIdentifier().getId(), plugin);
					if (messageChannel != null) { // Not our message
						ByteArrayDataInput input = ByteStreams.newDataInput(event.getData());
						plugin.getScheduler().runAsync(() -> {
							short packetLength = input.readShort();
							byte[] packetBytes = new byte[packetLength];
							input.readFully(packetBytes);
							handlePacket(packetBytes, messageChannel);
						});
					}
				} catch (IndexOutOfBoundsException ex) {
					plugin.getLoggerManager().logError(Constants.DEBUG_LOG_MESSAGING_FAILED_READ, ex);
				}
			}
		}
	}
}
