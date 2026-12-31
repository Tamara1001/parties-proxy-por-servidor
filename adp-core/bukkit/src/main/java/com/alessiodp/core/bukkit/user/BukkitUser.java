package com.alessiodp.core.bukkit.user;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.configuration.Constants;
import com.alessiodp.core.common.user.User;
import com.alessiodp.core.common.utils.ADPLocation;
import com.alessiodp.core.common.utils.Color;
import com.alessiodp.core.common.utils.DurationUtils;
import io.papermc.lib.PaperLib;
import lombok.AllArgsConstructor;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@AllArgsConstructor
public class BukkitUser implements User {
	private final ADPPlugin plugin;
	private final CommandSender sender;
	
	@Override
	public UUID getUUID() {
		return isPlayer() ? ((Player) sender).getUniqueId() : null;
	}
	
	@Override
	public boolean hasPermission(@NotNull String permission) {
		return sender.hasPermission(permission);
	}
	
	@Override
	public String getDynamicPermission(@NotNull String startsWith) {
		for (PermissionAttachmentInfo pa : sender.getEffectivePermissions()) {
			String perm = pa.getPermission();
			if (perm.startsWith(startsWith)) {
				return perm.substring(startsWith.length());
			}
		}
		return null;
	}
	
	@Override
	public boolean isOperator() {
		return sender.isOp();
	}
	
	@Override
	public boolean isPlayer() {
		return (sender instanceof Player);
	}
	
	@Override
	public boolean isBanned() {
		if (sender instanceof Player)
			return ((Player) sender).isBanned();
		return false;
	}
	
	@Override
	public @Nullable String getName() {
		return sender.getName();
	}
	
	@Override
	public @Nullable String getDisplayName() {
		if (isPlayer())
			return ((Player) sender).getDisplayName();
		return getName();
	}
	
	@Override
	public void sendMessage(@NotNull String message, boolean colorTranslation) {
		if (!message.isEmpty()) {
			if (isPlayer() && getPlugin().getJsonHandler().isJson(message))
				getPlugin().getJsonHandler().sendMessage(sender, Color.translateAlternateColorCodes(message));
			else
				sender.sendMessage(colorTranslation ? Color.translateAlternateColorCodes(message) : message);
		}
	}
	
	@Override
	public void sendTitle(@NotNull String message, int fadeInTime, int showTime, int fadeOutTime) {
		if (isPlayer() && !message.isEmpty()) {
			try {
				((Player) sender).sendTitle(
						getPlugin().getJsonHandler().isJson(message) ? getPlugin().getJsonHandler().removeJson(message) : message,
						null,
						DurationUtils.millisecondsToTicks(fadeInTime),
						DurationUtils.millisecondsToTicks(showTime),
						DurationUtils.millisecondsToTicks(fadeOutTime)
				);
			} catch (Exception ignored) {
				plugin.getLogger().error(Constants.DEBUG_TITLE_SEND_FAILED);
			}
		}
	}
	
	@Override
	public void chat(@NotNull String messageToSend) {
		if (isPlayer() && !messageToSend.isEmpty())
			((Player) sender).chat(messageToSend);
	}
	
	@Override
	public void playSound(@NotNull String sound, double volume, double pitch) {
		try {
			Sound s = Sound.valueOf(sound);
			((Player) sender).playSound(((Player) sender).getLocation(), s, (float) volume, (float) pitch);
		} catch (IllegalArgumentException ignored) {}
	}
	
	@Override
	public boolean isVanished() {
		for (MetadataValue meta : ((Player) sender).getMetadata("vanished")) {
			if (meta.asBoolean()) return true;
		}
		return false;
	}
	
	@Override
	public @Nullable ADPLocation getLocation() {
		if (sender instanceof Player) {
			return new ADPLocation(
					((Player) sender).getLocation().getWorld() != null ? ((Player) sender).getLocation().getWorld().getName() : "",
					((Player) sender).getLocation().getX(),
					((Player) sender).getLocation().getY(),
					((Player) sender).getLocation().getZ(),
					((Player) sender).getLocation().getYaw(),
					((Player) sender).getLocation().getPitch()
			);
		}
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
	public @NotNull CommandSender getSender() {
		return sender;
	}
	
	/**
	 * Teleport the player with an async teleport
	 *
	 * @param location the destination of the teleport
	 * @return the future event
	 */
	public CompletableFuture<Boolean> teleportAsync(@NotNull Location location) {
		return PaperLib.teleportAsync((Player) sender, location);
	}
}
