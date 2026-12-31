package com.alessiodp.core.velocity.events;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.events.EventDispatcher;
import com.alessiodp.core.velocity.bootstrap.ADPVelocityBootstrap;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
public class VelocityEventDispatcher implements EventDispatcher {
	@NotNull private final ADPPlugin plugin;
	
	@Override
	public void callEvent(@NotNull Object event) {
		if (!plugin.isPluginDisabled()){
			((ADPVelocityBootstrap) plugin.getBootstrap()).getServer().getEventManager().fireAndForget(event);
		}
	}
}
