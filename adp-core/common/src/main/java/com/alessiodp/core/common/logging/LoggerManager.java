package com.alessiodp.core.common.logging;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.configuration.Constants;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.locks.ReentrantLock;

public class LoggerManager {
	private final ADPPlugin plugin;
	private final ReentrantLock lock = new ReentrantLock();
	
	// General
	@Getter private boolean debugEnabled;
	
	// Save to file
	private boolean saveToFile;
	private Path filePath;
	private String logFormat;
	
	public LoggerManager(@NotNull ADPPlugin instance) {
		plugin = instance;
		debugEnabled = false;
		saveToFile = false;
	}
	
	/**
	 * Reload logger manager
	 *
	 * @param debugEnabled toggle debug log
	 * @param saveToFile toggle save to file
	 * @param file file name
	 * @param logFormat format of the log output
	 */
	public void reload(boolean debugEnabled, boolean saveToFile, String file, String logFormat) {
		this.debugEnabled = debugEnabled;
		this.saveToFile = saveToFile;
		this.logFormat = logFormat;
		try {
			this.filePath = plugin.getFolder().resolve(file);
		} catch (Exception ex) {
			plugin.getLogger().error(Constants.DEBUG_LOG_LOAD_FAILED, ex);
			this.saveToFile = false;
		}
		logDebug(Constants.DEBUG_LOG_LOADED, true);
	}
	
	/**
	 * Send a log message
	 *
	 * @param message the message to save
	 */
	public void log(@NotNull String message) {
		log(message, true);
	}
	
	/**
	 * Send a log info message
	 *
	 * @param message the message to save
	 * @param printConsole print the message on console
	 */
	public void log(@NotNull String message, boolean printConsole) {
		if (printConsole) {
			// Print it on the console
			plugin.getLogger().info(message);
		}
		
		if (saveToFile) {
			saveLogToFile(message);
		}
	}
	
	/**
	 * Send a log info message
	 *
	 * @param message the message to save
	 * @param throwable the error message to print
	 * @param printConsole print the message on console
	 */
	public void log(@NotNull String message, @NotNull Throwable throwable, boolean printConsole) {
		if (printConsole) {
			// Print it on the console
			plugin.getLogger().info(message);
		}
		
		if (saveToFile) {
			StringWriter sw = new StringWriter();
			sw.write(message + "\n");
			throwable.printStackTrace(new PrintWriter(sw));
			saveLogToFile(sw.toString());
		}
	}
	
	/**
	 * Send a log warning message
	 *
	 * @param message the message to save
	 */
	public void logWarn(@NotNull String message) {
		plugin.getLogger().warn(message);
		
		if (saveToFile) {
			saveLogToFile(message);
		}
	}
	
	/**
	 * Send a log warning message
	 *
	 * @param message the message to save
	 * @param throwable the error to print
	 */
	public void logWarn(@NotNull String message, Throwable throwable) {
		plugin.getLogger().warn(message);
		
		if (saveToFile) {
			StringWriter sw = new StringWriter();
			sw.write(message + "\n");
			throwable.printStackTrace(new PrintWriter(sw));
			saveLogToFile(sw.toString());
		}
	}
	
	/**
	 * Send a log error message
	 *
	 * @param message the message to save
	 */
	public void logError(@NotNull String message) {
		plugin.getLogger().error(message);
		
		if (saveToFile) {
			saveLogToFile(message);
		}
	}
	
	/**
	 * Send a log error message
	 *
	 * @param message the message to save
	 * @param throwable the error to print
	 */
	public void logError(@NotNull String message, @NotNull Throwable throwable) {
		plugin.getLogger().error(message, throwable);
		
		if (saveToFile) {
			StringWriter sw = new StringWriter();
			sw.write(message + "\n");
			throwable.printStackTrace(new PrintWriter(sw));
			saveLogToFile(sw.toString());
		}
	}
	
	/**
	 * Send a debug log message
	 *
	 * @param message the message to save
	 * @param printConsole print the message on console
	 */
	public void logDebug(@NotNull String message, boolean printConsole) {
		if (debugEnabled)
			log(message, printConsole);
	}
	
	/**
	 * Save a log message into a file
	 *
	 * @param message the message to save
	 */
	private void saveLogToFile(@NotNull String message) {
		Date calendar = Calendar.getInstance().getTime();
		String date = new SimpleDateFormat("yyyy-MM-dd").format(calendar);
		String time = new SimpleDateFormat("HH:mm:ss").format(calendar);
		
		lock.lock();
		try {
			if (!Files.exists(filePath))
				Files.createFile(filePath);
			
			try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardOpenOption.APPEND)) {
				writer.write(logFormat
						.replace("%date%", date)
						.replace("%time%", time)
						.replace("%message%", message));
			}
		} catch (IOException ex) {
			plugin.getLogger().error(Constants.DEBUG_LOG_SAVE_FAILED, ex);
		} finally {
			lock.unlock();
		}
	}
}
