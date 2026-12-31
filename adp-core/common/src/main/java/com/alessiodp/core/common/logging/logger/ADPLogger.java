package com.alessiodp.core.common.logging.logger;

import org.jetbrains.annotations.NotNull;

public interface ADPLogger {
	void info(@NotNull String message);
	void info(@NotNull String message, @NotNull Throwable throwable);
	void warn(@NotNull String message);
	void warn(@NotNull String message, @NotNull Throwable throwable);
	void error(@NotNull String message);
	void error(@NotNull String message, @NotNull Throwable throwable);
}
