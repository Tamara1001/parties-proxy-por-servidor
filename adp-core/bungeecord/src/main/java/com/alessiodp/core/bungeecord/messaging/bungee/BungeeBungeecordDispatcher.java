package com.alessiodp.core.bungeecord.messaging.bungee;

import com.alessiodp.core.bungeecord.bootstrap.ADPBungeeBootstrap;
import com.alessiodp.core.bungeecord.user.BungeeUser;
import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.configuration.Constants;
import com.alessiodp.core.common.messaging.ADPPacket;
import com.alessiodp.core.common.messaging.MessageChannel;
import com.alessiodp.core.common.messaging.bungee.BungeecordDispatcher;
import com.alessiodp.core.common.user.User;
import com.google.common.collect.Iterables;
import lombok.Getter;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.HashMap;
import java.util.Objects;

public abstract class BungeeBungeecordDispatcher extends BungeecordDispatcher {
	@Getter private final HashMap<MessageChannel, String> channels;
	
	public BungeeBungeecordDispatcher(@NotNull ADPPlugin plugin, boolean sendToMain, boolean sendToSub, boolean sendToBungeeCord) {
		super(plugin, sendToMain, sendToSub, sendToBungeeCord);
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
	public boolean sendPacket(@NotNull ADPPacket packet, @NotNull MessageChannel channel, boolean log) {
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		DataOutputStream out = new DataOutputStream(baos);
		try {
			byte[] bytes = packet.build();
			out.writeShort(bytes.length);
			out.write(bytes);
			
			for (ServerInfo si : ((Plugin) plugin.getBootstrap()).getProxy().getServers().values()) {
				si.sendData(getChannels().get(channel), baos.toByteArray());
			}
			
			if (log)
				plugin.getLoggerManager().logDebug(String.format(Constants.DEBUG_LOG_MESSAGING_SENT, packet.getName(), "*", getChannels().get(channel)), true);
			return true;
		} catch (Exception ex) {
			plugin.getLoggerManager().logError(String.format(Constants.DEBUG_LOG_MESSAGING_SENT_FAILED, packet.getName()), ex);
		}
		return false;
	}
	
	@Override
	public boolean sendPacketToUser(@NotNull ADPPacket packet, @NotNull User user, @NotNull MessageChannel channel, boolean log) {
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		DataOutputStream out = new DataOutputStream(baos);
		try {
			byte[] bytes = packet.build();
			out.writeShort(bytes.length);
			out.write(bytes);
			
			Objects.requireNonNull(((BungeeUser) user).getServer());
			((BungeeUser) user).getServer().sendData(getChannels().get(channel), baos.toByteArray());
			
			if (log)
				plugin.getLoggerManager().logDebug(String.format(Constants.DEBUG_LOG_MESSAGING_SENT, packet.getName(), user.getUUID(), channel), true);
			return true;
		} catch (Exception ex) {
			plugin.getLoggerManager().logError(String.format(Constants.DEBUG_LOG_MESSAGING_SENT_FAILED, packet.getName()), ex);
		}
		return false;
	}
	
	@Override
	public boolean sendForwardPacket(@NotNull ADPPacket packet, boolean log) {
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		DataOutputStream out = new DataOutputStream(baos);
		try {
			// Required fields for forward
			out.writeUTF("Forward");
			out.writeUTF("ALL");
			out.writeUTF(plugin.getPluginFallbackName());
			
			byte[] bytes = packet.build();
			out.writeShort(bytes.length);
			out.write(bytes);
			
			ProxiedPlayer dummyPlayer = Iterables.getFirst(((Plugin) plugin.getBootstrap()).getProxy().getPlayers(), null);
			
			if (dummyPlayer != null) {
				dummyPlayer.sendData(getChannels().get(MessageChannel.BUNGEECORD), baos.toByteArray());
				
				if (log)
					plugin.getLoggerManager().logDebug(String.format(Constants.DEBUG_LOG_MESSAGING_SENT, packet.getName(), "*", getChannels().get(MessageChannel.BUNGEECORD)), true);
				return true;
			}
		} catch (Exception ex) {
			plugin.getLoggerManager().logError(String.format(Constants.DEBUG_LOG_MESSAGING_SENT_FAILED, packet.getName()), ex);
		}
		return false;
	}
}
