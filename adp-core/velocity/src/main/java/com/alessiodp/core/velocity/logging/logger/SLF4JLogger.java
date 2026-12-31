package com.alessiodp.core.velocity.logging.logger;


import com.alessiodp.core.common.logging.logger.ADPLogger;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

@RequiredArgsConstructor
public class SLF4JLogger implements ADPLogger {
	private final Logger logger;
	
	@Override
	public void info(@NotNull String message) {
		logger.info(message);
	}
	
	@Override
	public void info(@NotNull String message, @NotNull Throwable throwable) {
		logger.info(message, throwable);
	}
	
	@Override
	public void warn(@NotNull String message) {
		logger.warn(message);
	}
	
	@Override
	public void warn(@NotNull String message, @NotNull Throwable throwable) {
		logger.warn(message, throwable);
	}
	
	@Override
	public void error(@NotNull String message) {
		logger.error(message);
	}
	
	@Override
	public void error(@NotNull String message, @NotNull Throwable throwable) {
		logger.error(message, throwable);
	}
}
