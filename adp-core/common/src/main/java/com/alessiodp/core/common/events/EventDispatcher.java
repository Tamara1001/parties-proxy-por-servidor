package com.alessiodp.core.common.events;

import org.jetbrains.annotations.NotNull;

public interface EventDispatcher {
	void callEvent(@NotNull Object event);
}
