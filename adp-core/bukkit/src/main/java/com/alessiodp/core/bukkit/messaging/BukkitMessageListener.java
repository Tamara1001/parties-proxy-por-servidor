package com.alessiodp.core.bukkit.messaging;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.messaging.MessageListener;
import com.alessiodp.core.common.messaging.bungee.BungeecordListener;
import org.jetbrains.annotations.NotNull;

public abstract class BukkitMessageListener extends MessageListener {
	public BukkitMessageListener(@NotNull ADPPlugin plugin, BungeecordListener bungeecordListener) {
		super(plugin, bungeecordListener);
	}
}
