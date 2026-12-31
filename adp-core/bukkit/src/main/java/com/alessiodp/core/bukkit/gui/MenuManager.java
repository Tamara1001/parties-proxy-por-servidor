package com.alessiodp.core.bukkit.gui;

import com.alessiodp.core.bukkit.gui.menu.Menu;
import com.alessiodp.core.common.ADPPlugin;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.UUID;

public class MenuManager {
	@NotNull protected final ADPPlugin plugin;
	@Getter private final HashMap<UUID, Menu> activeMenus;
	
	public MenuManager(ADPPlugin plugin) {
		this.plugin = plugin;
		activeMenus = new HashMap<>();
		Bukkit.getPluginManager().registerEvents(new MenuListener(this), ((Plugin) plugin.getBootstrap()));
	}
}
