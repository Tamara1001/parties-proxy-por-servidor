package com.alessiodp.core.common.bootstrap;

import com.alessiodp.core.common.logging.logger.ADPLogger;
import com.alessiodp.core.common.user.OfflineUser;
import com.alessiodp.core.common.user.User;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

public interface ADPBootstrap {
	/**
	 * Get bootstrap
	 *
	 * @return the bootstrap
	 */
	@NotNull ADPBootstrap getBootstrap();
	
	/**
	 * Initialize plugin logger
	 *
	 * @return the logger
	 */
	@NotNull ADPLogger initializeLogger();
	
	/**
	 * Get plugin folder
	 *
	 * @return the plugin folder path
	 */
	@NotNull Path getFolder();
	
	/**
	 * Get plugin author
	 *
	 * @return the author of the plugin
	 */
	@NotNull String getAuthor();
	
	/**
	 * Get plugin platform
	 *
	 * @return the {@link PluginPlatform}
	 */
	@NotNull PluginPlatform getPlatform();
	
	/**
	 * Get plugin version
	 *
	 * @return the version of the plugin
	 */
	@NotNull String getVersion();
	
	/**
	 * Stop the plugin
	 */
	void stopPlugin();
	
	/**
	 * Get resource from plugin resources
	 *
	 * @param resource the resource name
	 * @return the resource found
	 */
	@Nullable InputStream getResource(@NotNull String resource);
	
	/**
	 * Is the plugin enabled?
	 *
	 * @param pluginName the name of the plugin
	 * @return true if the given plugin is enabled
	 */
	boolean isPluginEnabled(@NotNull String pluginName);
	
	/**
	 * Get player with given uuid
	 *
	 * @param uuid uuid of the player
	 * @return the player found
	 */
	@Nullable User getPlayer(@NotNull UUID uuid);
	
	/**
	 * Get player with given name
	 *
	 * @param name name of the player
	 * @return the player found
	 */
	@Nullable User getPlayerByName(@NotNull String name);
	
	/**
	 * Get offline player with given uuid
	 *
	 * @param uuid uuid of the player
	 * @return the offline player found
	 */
	@Nullable OfflineUser getOfflinePlayer(@NotNull UUID uuid);
	
	/**
	 * Get online players list
	 *
	 * @return a list of online players
	 */
	@NotNull List<User> getOnlinePlayers();
	
	/**
	 * Execute the command via console
	 * @param command the command to execute
	 */
	void executeCommand(@NotNull String command);
	
	/**
	 * Execute the command via console
	 * @param command the command to execute
	 * @param user the user executor
	 */
	void executeCommandByUser(@NotNull String command, @NotNull User user);
	
	/**
	 * Register a listener
	 *
	 * @param object the listener to register
	 */
	void registerListener(@NotNull Object object);
	
	/**
	 * Unregister a listener
	 *
	 * @param object the listener to unregister
	 */
	void unregisterListener(@NotNull Object object);
}
