package com.alessiodp.core.velocity.messaging.bungee;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.configuration.Constants;
import com.alessiodp.core.common.messaging.ADPPacket;
import com.alessiodp.core.common.messaging.MessageChannel;
import com.alessiodp.core.common.messaging.bungee.BungeecordDispatcher;
import com.alessiodp.core.common.user.User;
import com.alessiodp.core.velocity.bootstrap.ADPVelocityBootstrap;
import com.alessiodp.core.velocity.user.VelocityUser;
import com.velocitypowered.api.proxy.messages.ChannelIdentifier;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.HashMap;

public abstract class VelocityBungeecordDispatcher extends BungeecordDispatcher {
	@Getter private final HashMap<MessageChannel, ChannelIdentifier> channels;
	
	public VelocityBungeecordDispatcher(@NotNull ADPPlugin plugin, boolean sendToMain, boolean sendToSub, boolean sendToBungeeCord) {
		super(plugin, sendToMain, sendToSub, sendToBungeeCord);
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
	public boolean sendPacket(@NotNull ADPPacket packet, @NotNull MessageChannel channel, boolean log) {
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		DataOutputStream out = new DataOutputStream(baos);
		try {
			byte[] bytes = packet.build();
			out.writeShort(bytes.length);
			out.write(bytes);
			
			for (RegisteredServer registeredServer : ((ADPVelocityBootstrap) plugin.getBootstrap()).getServer().getAllServers()) {
				registeredServer.sendPluginMessage(getChannels().get(channel), baos.toByteArray());
			}
			
			if (log)
				plugin.getLoggerManager().logDebug(String.format(Constants.DEBUG_LOG_MESSAGING_SENT, packet.getName(), "*", channel), true);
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
			
			if (((VelocityUser) user).getServer() != null) {
				((VelocityUser) user).getServer().sendPluginMessage(getChannels().get(channel), baos.toByteArray());
				
				if (log)
					plugin.getLoggerManager().logDebug(String.format(Constants.DEBUG_LOG_MESSAGING_SENT, packet.getName(), user.getUUID(), channel), true);
				return true;
			}
		} catch (Exception ex) {
			plugin.getLoggerManager().logError(String.format(Constants.DEBUG_LOG_MESSAGING_SENT_FAILED, packet.getName()), ex);
		}
		return false;
	}
	
	@Override
	public boolean sendForwardPacket(@NotNull ADPPacket packet, boolean log) {
		return sendPacket(packet, MessageChannel.BUNGEECORD, log);
	}
}
