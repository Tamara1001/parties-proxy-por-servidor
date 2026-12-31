package com.alessiodp.core.common.bootstrap;

import com.alessiodp.core.common.logging.logger.ADPLogger;
import com.alessiodp.core.common.user.OfflineUser;
import com.alessiodp.core.common.user.User;
import lombok.AllArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
public abstract class AbstractADPPlugin implements ADPBootstrap {
	private final ADPBootstrap bootstrap;
	
	@Override
	public @NotNull ADPBootstrap getBootstrap() {
		return bootstrap;
	}
	
	@Override
	public @NotNull ADPLogger initializeLogger() {
		return bootstrap.initializeLogger();
	}
	
	@Override
	public @NotNull Path getFolder() {
		return bootstrap.getFolder();
	}
	
	@Override
	public @NotNull String getAuthor() {
		return bootstrap.getAuthor();
	}
	
	@Override
	public @NotNull PluginPlatform getPlatform() {
		return bootstrap.getPlatform();
	}
	
	@Override
	public @NotNull String getVersion() {
		return bootstrap.getVersion();
	}
	
	@Override
	public void stopPlugin() {
		bootstrap.stopPlugin();
	}
	
	@Override
	public @Nullable InputStream getResource(@NotNull String resource) {
		return bootstrap.getResource(resource);
	}
	
	@Override
	public boolean isPluginEnabled(@NotNull String pluginName) {
		return bootstrap.isPluginEnabled(pluginName);
	}
	
	@Override
	public @Nullable User getPlayer(@NotNull UUID uuid) {
		return bootstrap.getPlayer(uuid);
	}
	
	@Override
	public @Nullable User getPlayerByName(@NotNull String name) {
		return bootstrap.getPlayerByName(name);
	}
	
	@Override
	public @Nullable OfflineUser getOfflinePlayer(@NotNull UUID uuid) {
		return bootstrap.getOfflinePlayer(uuid);
	}
	
	@Override
	public @NotNull List<User> getOnlinePlayers() {
		return bootstrap.getOnlinePlayers();
	}
	
	@Override
	public void executeCommand(@NotNull String command) {
		bootstrap.executeCommand(command);
	}
	
	@Override
	public void executeCommandByUser(@NotNull String command, @NotNull User user) {
		bootstrap.executeCommandByUser(command, user);
	}
	
	@Override
	public void registerListener(@NotNull Object object) {
		bootstrap.registerListener(object);
	}
	
	@Override
	public void unregisterListener(@NotNull Object object) {
		bootstrap.unregisterListener(object);
	}
	
	/**
	 * Get plugin name
	 *
	 * @return the name of the plugin
	 */
	public abstract @NotNull String getPluginName();
	
	/**
	 * Get plugin fallback name
	 *
	 * @return the fallback name of the plugin
	 */
	public abstract @NotNull String getPluginFallbackName();
	
	/**
	 * Get bStats plugin id
	 *
	 * @return the id of the plugin
	 */
	public abstract int getBstatsId();
	
	/**
	 * Get the package name
	 *
	 * @return the package name
	 */
	public abstract @NotNull String getPackageName();
}