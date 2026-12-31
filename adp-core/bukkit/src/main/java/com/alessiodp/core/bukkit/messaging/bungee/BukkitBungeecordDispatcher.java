package com.alessiodp.core.bukkit.messaging.bungee;

import com.alessiodp.core.bukkit.bootstrap.ADPBukkitBootstrap;
import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.configuration.Constants;
import com.alessiodp.core.common.messaging.ADPPacket;
import com.alessiodp.core.common.messaging.MessageChannel;
import com.alessiodp.core.common.messaging.bungee.BungeecordDispatcher;
import com.alessiodp.core.common.user.User;
import com.google.common.collect.Iterables;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.HashMap;

public class BukkitBungeecordDispatcher extends BungeecordDispatcher {
	@Getter
	private final HashMap<MessageChannel, String> channels;
	
	public BukkitBungeecordDispatcher(@NotNull ADPPlugin plugin, boolean sendToMain, boolean sendToSub, boolean sendToBungeeCord) {
		super(plugin, sendToMain, sendToSub, sendToBungeeCord);
		channels = new HashMap<>();
	}
	
	@Override
	public void registerChannel(@NotNull MessageChannel channel) {
		String identifier = plugin.getPluginFallbackName() + ":" + channel.getId();
		((ADPBukkitBootstrap) plugin.getBootstrap()).getServer().getMessenger().registerOutgoingPluginChannel((ADPBukkitBootstrap) plugin.getBootstrap(), identifier);
		getChannels().put(channel, identifier);
	}
	
	@Override
	public void unregisterChannel(@NotNull MessageChannel channel) {
		String identifier = getChannels().remove(channel);
		if (identifier != null)
			((ADPBukkitBootstrap) plugin.getBootstrap()).getServer().getMessenger().unregisterOutgoingPluginChannel((ADPBukkitBootstrap) plugin.getBootstrap(), identifier);
	}
	
	@Override
	public boolean sendPacket(@NotNull ADPPacket packet, @NotNull MessageChannel channel, boolean log) {
		return send(packet, channel, log, false);
	}
	
	@Override
	public boolean sendPacketToUser(@NotNull ADPPacket packet, @NotNull User user, @NotNull MessageChannel channel, boolean log) {
		// Not supported
		return sendPacket(packet, channel, log);
	}
	
	@Override
	public boolean sendForwardPacket(@NotNull ADPPacket packet, boolean log) {
		return send(packet, MessageChannel.BUNGEECORD, log, true);
	}
	
	private boolean send(@NotNull ADPPacket packet, @NotNull MessageChannel channel, boolean log, boolean forward) {
		Player dummyPlayer = Iterables.getFirst(Bukkit.getOnlinePlayers(), null);
		if (dummyPlayer != null) {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			DataOutputStream out = new DataOutputStream(baos);
			try {
				if (forward) {
					out.writeUTF("Forward");
					out.writeUTF("ALL");
					// Set sub channel as plugin name
					out.writeUTF(plugin.getPluginFallbackName());
				}
				
				byte[] bytes = packet.build();
				out.writeShort(bytes.length);
				out.write(bytes);
				
				dummyPlayer.sendPluginMessage((Plugin) plugin.getBootstrap(), getChannels().get(channel), baos.toByteArray());
				
				if (log)
					plugin.getLoggerManager().logDebug(String.format(Constants.DEBUG_LOG_MESSAGING_SENT, packet.getName(), dummyPlayer.getUniqueId(), channel), true);
				return true;
			} catch (Exception ex) {
				plugin.getLoggerManager().logError(String.format(Constants.DEBUG_LOG_MESSAGING_SENT_FAILED, packet.getName()), ex);
			}
		}
		return false;
	}
}
