package com.alessiodp.core.velocity.user;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.configuration.Constants;
import com.alessiodp.core.common.user.User;
import com.alessiodp.core.common.utils.ADPLocation;
import com.alessiodp.core.common.utils.Color;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import lombok.AllArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.title.Title;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

@AllArgsConstructor
public class VelocityUser implements User {
	protected final ADPPlugin plugin;
	protected final CommandSource sender;
	
	@Override
	public UUID getUUID() {
		return isPlayer() ? ((Player) sender).getUniqueId() : null;
	}
	
	@Override
	public boolean hasPermission(@NotNull String permission) {
		return sender.hasPermission(permission);
	}
	
	@Override
	public @Nullable String getDynamicPermission(@NotNull String startsWith) {
		// Not supported by velocity
		return null;
	}
	
	@Override
	public boolean isOperator() {
		return false;
	}
	
	@Override
	public boolean isPlayer() {
		return (sender instanceof Player);
	}
	
	@Override
	public boolean isBanned() {
		return false;
	}
	
	@Override
	public @Nullable String getName() {
		return isPlayer() ? ((Player) sender).getUsername() : "Console";
	}
	
	@Override
	public @Nullable String getDisplayName() {
		return getName();
	}
	
	@Override
	public void sendMessage(@NotNull String message, boolean colorTranslation) {
		if (!message.isEmpty()) {
			if (isPlayer() && getPlugin().getJsonHandler().isJson(message))
				getPlugin().getJsonHandler().sendMessage(sender, message);
			else
				sender.sendMessage(Component.text(colorTranslation ? Color.translateAlternateColorCodes(message) : message));
		}
	}
	
	@Override
	public void sendTitle(@NotNull String message, int fadeInTime, int showTime, int fadeOutTime) {
		if (isPlayer() && !message.isEmpty()) {
			try {
				Title.Times times = Title.Times.of(Duration.ofMillis(fadeInTime), Duration.ofMillis(showTime), Duration.ofMillis(fadeOutTime));
				Title title = Title.title(
						getPlugin().getJsonHandler().isJson(message) ? GsonComponentSerializer.gson().deserialize(message) : Component.text(message),
						Component.empty(),
						times
				);
				sender.showTitle(title);
			} catch (Exception ignored) {
				plugin.getLogger().error(Constants.DEBUG_TITLE_SEND_FAILED);
			}
		}
	}
	
	@Override
	public void chat(@NotNull String messageToSend) {
		if (isPlayer() && !messageToSend.isEmpty())
			((Player) sender).spoofChatInput(messageToSend);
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
	public @NotNull CommandSource getSender() {
		return sender;
	}
	
	/**
	 * Get server name of the user
	 *
	 * @return the server name
	 */
	public @NotNull String getServerName() {
		if (isPlayer()) {
			Optional<ServerConnection> sc = ((Player) sender).getCurrentServer();
			if (sc.isPresent())
				return sc.get().getServerInfo().getName();
		}
		return "";
	}
	
	/**
	 * Get registered server of the user
	 *
	 * @return the registered server
	 */
	public @Nullable RegisteredServer getServer() {
		if (isPlayer()) {
			Optional<ServerConnection> sc = ((Player) sender).getCurrentServer();
			if (sc.isPresent())
				return sc.get().getServer();
		}
		return null;
	}
	
	/**
	 * Force the user to connect to the given server
	 *
	 * @param registeredServer the registered server
	 */
	public void connectTo(@NotNull RegisteredServer registeredServer) {
		if (isPlayer())
			((Player) sender).createConnectionRequest(registeredServer);
	}
}
