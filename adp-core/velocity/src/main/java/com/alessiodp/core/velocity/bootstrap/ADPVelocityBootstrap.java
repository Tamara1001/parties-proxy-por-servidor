package com.alessiodp.core.velocity.bootstrap;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.bootstrap.ADPBootstrap;
import com.alessiodp.core.common.bootstrap.PluginPlatform;
import com.alessiodp.core.common.logging.logger.ADPLogger;
import com.alessiodp.core.common.user.OfflineUser;
import com.alessiodp.core.common.user.User;
import com.alessiodp.core.common.utils.CommonUtils;
import com.alessiodp.core.velocity.addons.external.VelocityRedisBungeeHandler;
import com.alessiodp.core.velocity.logging.logger.SLF4JLogger;
import com.alessiodp.core.velocity.user.VelocityOfflineUser;
import com.alessiodp.core.velocity.user.VelocityUser;
import com.alessiodp.core.velocity.user.redis.VelocityRedisBungeeOfflineUser;
import com.alessiodp.core.velocity.user.redis.VelocityRedisBungeeUser;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import lombok.Getter;
import org.bstats.velocity.Metrics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public abstract class ADPVelocityBootstrap implements ADPBootstrap {
	@NotNull protected final ADPPlugin plugin;
	@Getter private final ProxyServer server;
	private final Logger logger;
	private final Path dataDirectory;
	@Getter private final Metrics.Factory metricsFactory;
	
	public ADPVelocityBootstrap(ProxyServer server, Logger logger, @DataDirectory Path dataDirectory, Metrics.Factory metricsFactory) {
		this.server = server;
		this.logger = logger;
		this.dataDirectory = dataDirectory;
		this.metricsFactory = metricsFactory;
		
		plugin = initializePlugin();
		plugin.loading();
	}
	
	protected abstract ADPPlugin initializePlugin();
	
	@Subscribe
	public void onProxyInitialization(ProxyInitializeEvent ignored) {
		plugin.enabling();
	}
	
	@Subscribe
	public void onProxyShutdown(ProxyShutdownEvent ignored) {
		plugin.disabling();
	}
	
	@Override
	public @Nullable InputStream getResource(@NotNull String resource) {
		return getClass().getResourceAsStream("/" + resource);
	}
	
	@Override
	public @NotNull ADPBootstrap getBootstrap() {
		return this;
	}
	
	@Override
	public @NotNull ADPLogger initializeLogger() {
		return new SLF4JLogger(logger);
	}
	
	@Override
	public @NotNull Path getFolder() {
		return dataDirectory;
	}
	
	@Override
	public @NotNull PluginPlatform getPlatform() {
		return PluginPlatform.VELOCITY;
	}
	
	@Override
	public void stopPlugin() {
		// Not supported
	}
	
	@Override
	public boolean isPluginEnabled(@NotNull String pluginName) {
		// Lower case the pluginName
		return server.getPluginManager().getPlugin(pluginName.toLowerCase()).isPresent();
	}
	
	@Override
	public @Nullable User getPlayer(@NotNull UUID uuid) {
		Player player = server.getPlayer(uuid).orElse(null);
		if (player == null)
			return null;
		
		if (VelocityRedisBungeeHandler.isActive())
			return new VelocityRedisBungeeUser(plugin, player, uuid);
		
		return new VelocityUser(plugin, player);
	}
	
	@Override
	public @Nullable User getPlayerByName(@NotNull String name) {
		Player player = server.getPlayer(name).orElse(null);
		if (player == null)
			return null;
		
		if (VelocityRedisBungeeHandler.isActive()) {
			UUID uuid = VelocityRedisBungeeHandler.getPlayerUuidByName(name);
			return CommonUtils.ifNonNullReturn(uuid, (u) -> new VelocityRedisBungeeUser(plugin, player, u), null);
		}
		return new VelocityUser(plugin, player);
	}
	
	@Override
	public @Nullable OfflineUser getOfflinePlayer(@NotNull UUID uuid) {
		Player player = server.getPlayer(uuid).orElse(null);
		
		if (VelocityRedisBungeeHandler.isActive())
			return new VelocityRedisBungeeOfflineUser(plugin, player, uuid);
		
		return new VelocityOfflineUser(plugin, server.getPlayer(uuid).orElse(null), uuid);
	}
	
	@Override
	public @NotNull List<User> getOnlinePlayers() {
		List<User> ret = new ArrayList<>();
		for (Player player : server.getAllPlayers()) {
			ret.add(new VelocityUser(plugin, player));
		}
		return ret;
	}
	
	@Override
	public void executeCommand(@NotNull String command) {
		server.getCommandManager().executeAsync(server.getConsoleCommandSource(), command);
	}
	
	@Override
	public void executeCommandByUser(@NotNull String command, @NotNull User user) {
		server.getCommandManager().executeAsync(((VelocityUser) user).getSender(), command);
	}
	
	@Override
	public void registerListener(@NotNull Object object) {
		server.getEventManager().register(this, object);
	}
	
	@Override
	public void unregisterListener(@NotNull Object object) {
		server.getEventManager().unregisterListener(this, object);
	}
	
}
