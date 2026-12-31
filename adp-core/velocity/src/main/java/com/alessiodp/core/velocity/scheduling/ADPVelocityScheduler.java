package com.alessiodp.core.velocity.scheduling;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.scheduling.ADPScheduler;
import com.alessiodp.core.common.scheduling.CancellableTask;
import com.alessiodp.core.velocity.bootstrap.ADPVelocityBootstrap;
import com.velocitypowered.api.scheduler.ScheduledTask;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

// Velocity is thread safe, just run task directly on Velocity thread
public class ADPVelocityScheduler extends ADPScheduler {
	private final Executor velocitySync;
	
	public ADPVelocityScheduler(ADPPlugin plugin) {
		super(plugin);
		ADPVelocityBootstrap velocityPlugin = ((ADPVelocityBootstrap) plugin.getBootstrap());
		velocitySync = r -> velocityPlugin.getServer().getScheduler().buildTask(velocityPlugin, r).schedule();
	}
	
	@Override
	public Executor getAsyncExecutor() {
		return velocitySync;
	}
	
	@Override
	public Executor getSyncExecutor() {
		return velocitySync;
	}
	
	
	@Override
	public CancellableTask scheduleAsyncLater(@NotNull Runnable runnable, long delay, TimeUnit unit) {
		ADPVelocityBootstrap velocityPlugin = ((ADPVelocityBootstrap) plugin.getBootstrap());
		// Use Velocity scheduler instead of mine
		ScheduledTask future = velocityPlugin.getServer().getScheduler().buildTask(velocityPlugin, runnable)
				.delay(delay, unit)
				.schedule();
		return future::cancel;
	}
	
	@Override
	public CancellableTask scheduleAsyncRepeating(@NotNull Runnable runnable, long delay, long period, TimeUnit unit) {
		ADPVelocityBootstrap velocityPlugin = ((ADPVelocityBootstrap) plugin.getBootstrap());
		// Use Velocity scheduler instead of mine
		ScheduledTask future = velocityPlugin.getServer().getScheduler().buildTask(velocityPlugin, runnable)
				.delay(delay, unit)
				.repeat(period, unit)
				.schedule();
		return future::cancel;
	}
}