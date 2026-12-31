package com.alessiodp.core.bukkit.bootstrap;

import com.alessiodp.core.bukkit.user.BukkitOfflineUser;
import com.alessiodp.core.bukkit.user.BukkitUser;
import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.bootstrap.ADPBootstrap;
import com.alessiodp.core.common.bootstrap.PluginPlatform;
import com.alessiodp.core.common.logging.logger.ADPLogger;
import com.alessiodp.core.common.logging.logger.JavaLogger;
import com.alessiodp.core.common.user.OfflineUser;
import com.alessiodp.core.common.user.User;
import com.alessiodp.core.common.utils.CommonUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public abstract class ADPBukkitBootstrap extends JavaPlugin implements ADPBootstrap {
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
		return super.getDescription().getAuthors().get(0);
	}
	
	@Override
	public @NotNull PluginPlatform getPlatform() {
		return PluginPlatform.BUKKIT;
	}
	
	@Override
	public @NotNull String getVersion() {
		return super.getDescription().getVersion();
	}
	
	@Override
	public void stopPlugin() {
		super.getPluginLoader().disablePlugin(this);
	}
	
	@Override
	public boolean isPluginEnabled(@NotNull String pluginName) {
		return super.getServer().getPluginManager().isPluginEnabled(pluginName);
	}
	
	@Override
	public @Nullable InputStream getResource(@NotNull String resource) {
		return super.getResource(resource);
	}
	
	@Override
	public @Nullable User getPlayer(@NotNull UUID uuid) {
		return CommonUtils.ifNonNullReturn(Bukkit.getPlayer(uuid), (player) -> new BukkitUser(plugin, player), null);
	}
	
	@Override
	public @Nullable User getPlayerByName(@NotNull String name) {
		return CommonUtils.ifNonNullReturn(Bukkit.getPlayer(name), (player) -> new BukkitUser(plugin, player), null);
	}
	
	@Override
	public @Nullable OfflineUser getOfflinePlayer(@NotNull UUID uuid) {
		return new BukkitOfflineUser(plugin, Bukkit.getOfflinePlayer(uuid));
	}
	
	@Override
	public @NotNull List<User> getOnlinePlayers() {
		List<User> ret = new ArrayList<>();
		for (Player player : Bukkit.getOnlinePlayers()) {
			ret.add(new BukkitUser(plugin, player));
		}
		return ret;
	}
	
	@Override
	public void executeCommand(@NotNull String command) {
		Bukkit.dispatchCommand(getServer().getConsoleSender(), command);
	}
	
	@Override
	public void executeCommandByUser(@NotNull String command, @NotNull User user) {
		Bukkit.dispatchCommand(((BukkitUser) user).getSender(), command);
	}
	
	@Override
	public void registerListener(@NotNull Object object) {
		Bukkit.getServer().getPluginManager().registerEvents((Listener) object, this);
	}
	
	@Override
	public void unregisterListener(@NotNull Object object) {
		HandlerList.unregisterAll((Listener) object);
	}
	
	/**
	 * Check if is running Spigot
	 *
	 * @return true if Spigot API works
	 */
	public boolean isSpigot() {
		boolean ret = false;
		try {
			Class.forName("net.md_5.bungee.chat.ComponentSerializer");
			ret = true;
		} catch (ClassNotFoundException ignored) {}
		return ret;
	}
}
