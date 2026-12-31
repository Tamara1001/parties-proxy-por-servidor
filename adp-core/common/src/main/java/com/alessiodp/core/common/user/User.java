package com.alessiodp.core.common.user;

import com.alessiodp.core.common.commands.utils.ADPPermission;
import com.alessiodp.core.common.utils.ADPLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface User extends OfflineUser {
	@Override
	default boolean isOnline() {
		return true;
	}
	
	/**
	 * Does the user have the permission?
	 *
	 * @param permission the permission to check
	 * @return true if the user have the given permission
	 */
	default boolean hasPermission(@NotNull ADPPermission permission) {
		return this.hasPermission(permission.toString());
	}
	
	/**
	 * Does the user have the permission?
	 *
	 * @param permission the permission to check
	 * @return true if the user have the given permission
	 */
	boolean hasPermission(@NotNull String permission);
	
	/**
	 * Get a specific permission that starts with given string
	 * and returns that permission without the starter part
	 *
	 * @param startsWith the start of the permission to find
	 * @return permission name
	 */
	@Nullable String getDynamicPermission(@NotNull String startsWith);
	
	/**
	 * Is a player? (Check if is a player or a console user)
	 *
	 * @return true if is a player
	 */
	boolean isPlayer();
	
	/**
	 * Get the display name of the user
	 *
	 * @return the display name of the user
	 */
	@Nullable String getDisplayName();
	
	/**
	 * Send a message to the user
	 *
	 * @param message the message to send
	 * @param colorTranslation toggle color translation
	 */
	void sendMessage(@NotNull String message, boolean colorTranslation);
	
	/**
	 * Send a title to the user
	 *
	 * @param message the message to send
	 * @param fadeInTime fade time in milliseconds
	 * @param showTime show time in milliseconds
	 * @param fadeOutTime fade out time in milliseconds
	 */
	void sendTitle(@NotNull String message, int fadeInTime, int showTime, int fadeOutTime);
	
	/**
	 * Perform a chat message by the user
	 *
	 * @param message the message to send
	 */
	void chat(@NotNull String message);
	
	/**
	 * Play a sound
	 *
	 * @param sound the name of the sound
	 * @param volume the volume of the sound
	 * @param pitch the pitch of the sound
	 */
	void playSound(@NotNull String sound, double volume, double pitch);
	
	/**
	 * Is the player vanished?
	 *
	 * @return true if the player is vanished
	 */
	boolean isVanished();
	
	/**
	 * Get the user location, if possible
	 *
	 * @return the location otherwise null
	 */
	@Nullable ADPLocation getLocation();
	
	/**
	 * Is the user inside the current network?
	 *
	 * @return true if the user is inside the current network
	 */
	default boolean isInsideNetwork() {
		return true;
	}
}
