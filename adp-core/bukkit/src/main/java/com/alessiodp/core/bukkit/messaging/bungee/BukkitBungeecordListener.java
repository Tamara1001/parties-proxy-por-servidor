package com.alessiodp.core.bukkit.messaging.bungee;

import com.alessiodp.core.bukkit.bootstrap.ADPBukkitBootstrap;
import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.messaging.MessageChannel;
import com.alessiodp.core.common.messaging.bungee.BungeecordListener;
import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteStreams;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

public abstract class BukkitBungeecordListener extends BungeecordListener {
	@Getter private final HashMap<MessageChannel, String> channels;
	private final PluginMessageListener listener;
	
	public BukkitBungeecordListener(@NotNull ADPPlugin plugin, boolean listenToMain, boolean listenToSub, boolean listenToBungeeCord) {
		super(plugin, listenToMain, listenToSub, listenToBungeeCord);
		channels = new HashMap<>();
		listener = new PacketListener();
	}
	
	@Override
	public void registerListener() {
		// Not required
	}
	
	@Override
	public void unregisterListener() {
		// Not required
	}
	
	@Override
	public void registerChannel(@NotNull MessageChannel channel) {
		String identifier = plugin.getPluginFallbackName() + ":" + channel.getId();
		((ADPBukkitBootstrap) plugin.getBootstrap()).getServer().getMessenger().registerIncomingPluginChannel((ADPBukkitBootstrap) plugin.getBootstrap(), identifier, listener);
		getChannels().put(channel, identifier);
	}
	
	@Override
	public void unregisterChannel(@NotNull MessageChannel channel) {
		String identifier = getChannels().remove(channel);
		if (identifier != null)
			((ADPBukkitBootstrap) plugin.getBootstrap()).getServer().getMessenger().unregisterIncomingPluginChannel(((ADPBukkitBootstrap) plugin.getBootstrap()), identifier);
	}
	
	protected abstract void handlePacket(byte[] bytes, @NotNull MessageChannel channel);
	
	protected void handleBungeeCordPacket(byte[] bytes) {
		// Nothing to do by default
	}
	
	public class PacketListener implements PluginMessageListener {
		@EventHandler
		public void onPluginMessageReceived(@NotNull String channel, @NotNull Player player, byte[] bytes) {
			MessageChannel messageChannel = MessageChannel.parseAsBungeecord(channel, plugin);
			if (messageChannel != null)  {
				ByteArrayDataInput input = ByteStreams.newDataInput(bytes);
				if (messageChannel == MessageChannel.BUNGEECORD) {
					String subchannel = input.readUTF();
					if (subchannel.equals(plugin.getPluginFallbackName())) {
						plugin.getScheduler().runAsync(() -> {
							short packetLength = input.readShort();
							byte[] packetBytes = new byte[packetLength];
							input.readFully(packetBytes);
							handleBungeeCordPacket(packetBytes);
						});
					}
				} else {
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
