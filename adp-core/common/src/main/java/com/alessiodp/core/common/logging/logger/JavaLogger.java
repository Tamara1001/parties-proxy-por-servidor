package com.alessiodp.core.common.logging.logger;

import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.logging.Level;
import java.util.logging.Logger;

@RequiredArgsConstructor
public class JavaLogger implements ADPLogger {
	private final Logger logger;
	
	@Override
	public void info(@NotNull String message) {
		logger.log(Level.INFO, message);
	}
	
	@Override
	public void info(@NotNull String message, @NotNull Throwable throwable) {
		logger.log(Level.INFO, message, throwable);
	}
	
	@Override
	public void warn(@NotNull String message) {
		logger.log(Level.WARNING, message);
	}
	
	@Override
	public void warn(@NotNull String message, @NotNull Throwable throwable) {
		logger.log(Level.WARNING, message, throwable);
	}
	
	@Override
	public void error(@NotNull String message) {
		logger.log(Level.SEVERE, message);
	}
	
	@Override
	public void error(@NotNull String message, @NotNull Throwable throwable) {
		logger.log(Level.SEVERE, message, throwable);
	}
}
