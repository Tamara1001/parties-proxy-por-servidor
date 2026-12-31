package com.alessiodp.core.common.messaging;

import com.alessiodp.core.common.ADPPlugin;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@RequiredArgsConstructor
public enum MessageChannel {
	MAIN("main"),
	SUB("sub"),
	BUNGEECORD("BungeeCord");
	
	@Getter private final String id;
	
	/**
	 * Parse the channel as MessageChannel.
	 *
	 * @param channel the channel to parse
	 * @return the enum for the channel
	 */
	public static @Nullable MessageChannel parse(@NotNull String channel) {
		if (channel.equalsIgnoreCase(MAIN.id))
			return MAIN;
		else if (channel.equalsIgnoreCase(SUB.id))
			return SUB;
		else if (channel.equalsIgnoreCase(BUNGEECORD.id))
			return BUNGEECORD;
		return null;
	}
	
	/**
	 * Parse the Bungeecord channel as MessageChannel.
	 * The channel uses the syntax "plugin:channel" or "Bungeecord"
	 *
	 * @param channel the channel to parse
	 * @param plugin the plugin instance
	 * @return the enum for the channel
	 */
	public static @Nullable MessageChannel parseAsBungeecord(@NotNull String channel, @NotNull ADPPlugin plugin) {
		if (channel.equalsIgnoreCase(BUNGEECORD.id))
			return BUNGEECORD;
		if (channel.startsWith(plugin.getPluginFallbackName()))
			return parse(channel.substring(plugin.getPluginFallbackName().length() + 1));
		return null;
	}
	
	/**
	 * Parse the Velocity channel as MessageChannel.
	 * The channel uses the syntax "plugin:channel" or "Bungeecord"
	 *
	 * @param channel the channel to parse
	 * @param plugin the plugin instance
	 * @return the enum for the channel
	 */
	public static @Nullable MessageChannel parseAsVelocity(@NotNull String channel, @NotNull ADPPlugin plugin) {
		if (channel.startsWith(plugin.getPluginFallbackName()))
			return parse(channel.substring(plugin.getPluginFallbackName().length() + 1));
		return null;
	}
}
