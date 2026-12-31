package com.alessiodp.core.bungeecord.messaging.bungee;

import com.alessiodp.core.bungeecord.bootstrap.ADPBungeeBootstrap;
import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.messaging.MessageChannel;
import com.alessiodp.core.common.messaging.bungee.BungeecordListener;
import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteStreams;
import lombok.Getter;
import net.md_5.bungee.api.connection.Server;
import net.md_5.bungee.api.event.PluginMessageEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

public abstract class BungeeBungeecordListener extends BungeecordListener {
	private final Listener listener;
	@Getter private final HashMap<MessageChannel, String> channels;
	
	public BungeeBungeecordListener(@NotNull ADPPlugin plugin, boolean listenToMain, boolean listenToSub) {
		super(plugin, listenToMain, listenToSub, false);
		listener = new PacketListener();
		channels = new HashMap<>();
	}
	
	@Override
	public void registerChannel(@NotNull MessageChannel channel) {
		String identifier = channel != MessageChannel.BUNGEECORD ? plugin.getPluginFallbackName() + ":" + channel.getId() : channel.getId();
		((ADPBungeeBootstrap) plugin.getBootstrap()).getProxy().registerChannel(identifier);
		getChannels().put(channel, identifier);
	}
	
	@Override
	public void unregisterChannel(@NotNull MessageChannel channel) {
		String identifier = channel != MessageChannel.BUNGEECORD ? getChannels().remove(channel) : channel.getId();
		if (identifier != null)
			((ADPBungeeBootstrap) plugin.getBootstrap()).getProxy().unregisterChannel(identifier);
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
	
	public class PacketListener implements Listener {
		@EventHandler
		public void onPluginMessageReceived(PluginMessageEvent event) {
			if (
					registered
							&& event.getSender() instanceof Server // Check if the sender is a server (not player)
			) {
				MessageChannel messageChannel = MessageChannel.parseAsBungeecord(event.getTag(), plugin);
				if (messageChannel != null && messageChannel != MessageChannel.BUNGEECORD) {
					ByteArrayDataInput input = ByteStreams.newDataInput(event.getData());
					plugin.getScheduler().runAsync(() -> {
						short packetLength = input.readShort();
						byte[] packetBytes = new byte[packetLength];
						input.readFully(packetBytes);
						handlePacket(packetBytes, messageChannel);
					});
				}
			}
		}
	}
}
