package com.alessiodp.core.bungeecord.user;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.configuration.Constants;
import com.alessiodp.core.common.user.User;
import com.alessiodp.core.common.utils.ADPLocation;
import com.alessiodp.core.common.utils.Color;
import com.alessiodp.core.common.utils.DurationUtils;
import lombok.AllArgsConstructor;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.chat.ComponentSerializer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

@AllArgsConstructor
public class BungeeUser implements User {
	@NotNull protected final ADPPlugin plugin;
	protected final CommandSender sender;
	
	@Override
	public UUID getUUID() {
		return isPlayer() ? ((ProxiedPlayer) sender).getUniqueId() : null;
	}
	
	@Override
	public boolean hasPermission(@NotNull String permission) {
		return sender.hasPermission(permission);
	}
	
	@Override
	public @Nullable String getDynamicPermission(@NotNull String startsWith) {
		for (String perm : sender.getPermissions()) {
			if (perm.startsWith(startsWith)) {
				return perm.substring(startsWith.length());
			}
		}
		return null;
	}
	
	@Override
	public boolean isOperator() {
		return false;
	}
	
	@Override
	public boolean isPlayer() {
		return (sender instanceof ProxiedPlayer);
	}
	
	@Override
	public boolean isBanned() {
		return false;
	}
	
	@Override
	public @Nullable String getName() {
		return sender.getName();
	}
	
	@Override
	public @Nullable String getDisplayName() {
		if (isPlayer())
			return ((ProxiedPlayer) sender).getDisplayName();
		return getName();
	}
	
	@Override
	public void sendMessage(@NotNull String message, boolean colorTranslation) {
		if (!message.isEmpty()) {
			if (isPlayer() && getPlugin().getJsonHandler().isJson(message))
				getPlugin().getJsonHandler().sendMessage(sender, message);
			else
				sender.sendMessage(TextComponent.fromLegacyText(colorTranslation ? Color.translateAlternateColorCodes(message) : message));
		}
	}
	
	@Override
	public void sendTitle(@NotNull String message, int fadeInTime, int showTime, int fadeOutTime) {
		if (isPlayer() && !message.isEmpty()) {
			try {
				ProxyServer.getInstance().createTitle()
						.title(getPlugin().getJsonHandler().isJson(message) ? ComponentSerializer.parse(message) : new ComponentBuilder(message).create())
						.fadeIn(DurationUtils.millisecondsToTicks(fadeInTime))
						.fadeIn(DurationUtils.millisecondsToTicks(fadeInTime))
						.fadeIn(DurationUtils.millisecondsToTicks(fadeInTime))
						.send((ProxiedPlayer) sender);
			} catch (Exception ignored) {
				plugin.getLogger().error(Constants.DEBUG_TITLE_SEND_FAILED);
			}
		}
	}
	
	@Override
	public void chat(@NotNull String messageToSend) {
		if (isPlayer() && !messageToSend.isEmpty())
			((ProxiedPlayer) sender).chat(messageToSend);
	}
	
	@Override
	public void playSound(@NotNull String sound, double volume, double pitch) {
		// Not supported
	}
	
	@Override
	public boolean isVanished() {
		return false;
	}
	
	@Override
	public @Nullable ADPLocation getLocation() {
		return null;
	}
	
	@Override
	public @NotNull ADPPlugin getPlugin() {
		return plugin;
	}
	
	/**
	 * Get original sender
	 *
	 * @return the sender
	 */
	public CommandSender getSender() {
		return sender;
	}
	
	/**
	 * Get server name of the user
	 *
	 * @return the server name
	 */
	public @NotNull String getServerName() {
		if (isPlayer())
			return ((ProxiedPlayer) sender).getServer().getInfo().getName();
		return "";
	}
	
	/**
	 * Get server info of the user
	 *
	 * @return the server info
	 */
	public @Nullable ServerInfo getServer() {
		if (isPlayer())
			return ((ProxiedPlayer) sender).getServer().getInfo();
		return null;
	}
	
	/**
	 * Force the user to connect to the given server
	 *
	 * @param serverInfo the server info
	 */
	public void connectTo(@NotNull ServerInfo serverInfo) {
		if (isPlayer())
			((ProxiedPlayer) sender).connect(serverInfo);
	}
}
