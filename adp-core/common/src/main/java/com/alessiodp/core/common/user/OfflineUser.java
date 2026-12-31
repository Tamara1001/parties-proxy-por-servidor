package com.alessiodp.core.common.user;

import com.alessiodp.core.common.ADPPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public interface OfflineUser {
	/**
	 * Get UUID of the user. Returns null if its not a player
	 *
	 * @return the UUID of the user, null if not player
	 */
	UUID getUUID();
	
	/**
	 * Is the user online?
	 *
	 * @return true if the user is online
	 */
	boolean isOnline();
	
	/**
	 * Is the player an operator?
	 *
	 * @return true if is an operator
	 */
	boolean isOperator();
	
	/**
	 * Is the player banned?
	 *
	 * @return true if is banned
	 */
	boolean isBanned();
	
	/**
	 * Get the name of the user
	 *
	 * @return the name of the user
	 */
	@Nullable String getName();
	
	/**
	 * Get plugin instance
	 *
	 * @return the plugin instance
	 */
	@NotNull ADPPlugin getPlugin();
}