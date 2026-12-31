package com.alessiodp.core.bukkit.messaging;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.messaging.MessageDispatcher;
import com.alessiodp.core.common.messaging.bungee.BungeecordDispatcher;
import org.jetbrains.annotations.NotNull;

public class BukkitMessageDispatcher extends MessageDispatcher {
	
	public BukkitMessageDispatcher(@NotNull ADPPlugin plugin, BungeecordDispatcher bungeecordDispatcher) {
		super(plugin, bungeecordDispatcher);
	}
}
