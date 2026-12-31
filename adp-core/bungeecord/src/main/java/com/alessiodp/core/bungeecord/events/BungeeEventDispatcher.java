package com.alessiodp.core.bungeecord.events;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.events.EventDispatcher;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.plugin.Event;
import net.md_5.bungee.api.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
public class BungeeEventDispatcher implements EventDispatcher {
	@NotNull private final ADPPlugin plugin;
	
	@Override
	public void callEvent(@NotNull Object event) {
		if (event instanceof Event && !plugin.isPluginDisabled()) {
			((Plugin) plugin.getBootstrap()).getProxy().getPluginManager().callEvent((Event) event);
		}
	}
}
