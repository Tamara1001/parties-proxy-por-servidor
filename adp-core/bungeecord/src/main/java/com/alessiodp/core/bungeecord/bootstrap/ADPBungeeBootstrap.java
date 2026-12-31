package com.alessiodp.core.bungeecord.bootstrap;

import com.alessiodp.core.bungeecord.addons.external.BungeeRedisBungeeHandler;
import com.alessiodp.core.bungeecord.user.BungeeOfflineUser;
import com.alessiodp.core.bungeecord.user.BungeeUser;
import com.alessiodp.core.bungeecord.user.redis.BungeeRedisBungeeOfflineUser;
import com.alessiodp.core.bungeecord.user.redis.BungeeRedisBungeeUser;
import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.bootstrap.ADPBootstrap;
import com.alessiodp.core.common.bootstrap.PluginPlatform;
import com.alessiodp.core.common.logging.logger.ADPLogger;
import com.alessiodp.core.common.logging.logger.JavaLogger;
import com.alessiodp.core.common.user.OfflineUser;
import com.alessiodp.core.common.user.User;
import com.alessiodp.core.common.utils.CommonUtils;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.api.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public abstract class ADPBungeeBootstrap extends Plugin implements ADPBootstrap {
	protected ADPPlugin plugin;
	
	@Override
	public void onLoad() {
		plugin.loading();
	}
	
	@Override
	public void onEnable() {
		plugin.enabling();
	}
	
	@Override
	public void onDisable() {
		plugin.disabling();
	}
	
	@Override
	public @NotNull ADPBootstrap getBootstrap() {
		return this;
	}
	
	@Override
	public @NotNull ADPLogger initializeLogger() {
		return new JavaLogger(getLogger());
	}
	
	@Override
	public @NotNull Path getFolder() {
		return Paths.get(super.getDataFolder().getAbsolutePath());
	}
	
	@Override
	public @NotNull String getAuthor() {
		return super.getDescription().getAuthor();
	}
	
	@Override
	public @NotNull PluginPlatform getPlatform() {
		return PluginPlatform.BUNGEECORD;
	}
	
	@Override
	public @NotNull String getVersion() {
		return super.getDescription().getVersion();
	}
	
	@Override
	public void stopPlugin() {
		this.onDisable();
		super.getProxy().getPluginManager().unregisterCommands(this);
		super.getProxy().getPluginManager().unregisterListeners(this);
	}
	
	@Override
	public boolean isPluginEnabled(@NotNull String pluginName) {
		return super.getProxy().getPluginManager().getPlugin(pluginName) != null;
	}
	
	@Override
	public @Nullable InputStream getResource(@NotNull String resource) {
		return super.getResourceAsStream(resource);
	}
	
	@Override
	public @Nullable User getPlayer(@NotNull UUID uuid) {
		ProxiedPlayer player = super.getProxy().getPlayer(uuid);
		if (player == null)
			return null;
		
		if (BungeeRedisBungeeHandler.isActive())
			return new BungeeRedisBungeeUser(plugin, player, uuid);
		
		return new BungeeUser(plugin, player);
	}
	
	@Override
	public @Nullable User getPlayerByName(@NotNull String name) {
		ProxiedPlayer player = super.getProxy().getPlayer(name);
		if (player == null)
			return null;
		
		if (BungeeRedisBungeeHandler.isActive()) {
			UUID uuid = BungeeRedisBungeeHandler.getPlayerUuidByName(name);
			return CommonUtils.ifNonNullReturn(uuid, (u) -> new BungeeRedisBungeeUser(plugin, player, u), null);
		}
		return new BungeeUser(plugin, player);
	}
	
	@Override
	public @Nullable OfflineUser getOfflinePlayer(@NotNull UUID uuid) {
		ProxiedPlayer player = super.getProxy().getPlayer(uuid);
		
		if (BungeeRedisBungeeHandler.isActive())
			return new BungeeRedisBungeeOfflineUser(plugin, player, uuid);
		
		return new BungeeOfflineUser(plugin, player, uuid);
	}
	
	@Override
	public @NotNull List<User> getOnlinePlayers() {
		List<User> ret = new ArrayList<>();
		for (ProxiedPlayer player : super.getProxy().getPlayers()) {
			ret.add(new BungeeUser(plugin, player));
		}
		return ret;
	}
	
	@Override
	public void executeCommand(@NotNull String command) {
		getProxy().getPluginManager().dispatchCommand(getProxy().getConsole(), command);
	}
	
	@Override
	public void executeCommandByUser(@NotNull String command, @NotNull User user) {
		getProxy().getPluginManager().dispatchCommand(((BungeeUser) user).getSender(), command);
	}
	
	@Override
	public void registerListener(@NotNull Object object) {
		getProxy().getPluginManager().registerListener(this, (Listener) object);
	}
	
	@Override
	public void unregisterListener(@NotNull Object object) {
		getProxy().getPluginManager().unregisterListener((Listener) object);
	}
	
	/**
	 * Returns the list of server names of this network
	 *
	 * @return a set of server names
	 */
	public @NotNull Set<String> getServersList() {
		return getProxy().getServers().keySet();
	}
}
