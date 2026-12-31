package com.alessiodp.core.bukkit.events;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.configuration.Constants;
import com.alessiodp.core.common.events.EventDispatcher;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CountDownLatch;

@RequiredArgsConstructor
public class BukkitEventDispatcher implements EventDispatcher {
	@NotNull private final ADPPlugin plugin;
	
	@Override
	public void callEvent(@NotNull Object event) {
		if (event instanceof Event && !plugin.isPluginDisabled()) {
			if (!((Event) event).isAsynchronous() && !Bukkit.isPrimaryThread()) {
				CountDownLatch cl = new CountDownLatch(1);
				plugin.getScheduler().getSyncExecutor().execute(() -> {
					try {
						Bukkit.getPluginManager().callEvent((Event) event);
					} catch (Exception ex) {
						plugin.getLoggerManager().logError(Constants.DEBUG_EVENT_CALL_FAILED, ex);
					} finally {
						cl.countDown();
					}
				});
				try {
					cl.await();
				} catch (InterruptedException ex) {
					plugin.getLoggerManager().logError(Constants.DEBUG_EVENT_CALL_TIMEOUT, ex);
				}
			} else {
				Bukkit.getPluginManager().callEvent((Event) event);
			}
		}
	}
}
