package com.alessiodp.core.common.storage;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.storage.interfaces.IDatabaseDispatcher;
import com.alessiodp.core.common.configuration.Constants;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.function.Supplier;

public abstract class DatabaseManager {
	protected final ADPPlugin plugin;
	protected final ScheduledThreadPoolExecutor databaseScheduler;
	protected IDatabaseDispatcher database;
	@Getter @Setter private StorageType databaseType;
	
	public DatabaseManager(@NotNull ADPPlugin plugin) {
		this.plugin = plugin;
		
		databaseScheduler = new ScheduledThreadPoolExecutor(1, new ThreadFactoryBuilder()
				.setNameFormat(plugin.getPluginFallbackName() + "-database-pool")
				.setDaemon(true)
				.setUncaughtExceptionHandler((t, e) -> plugin.getLoggerManager().logError(Constants.DEBUG_DB_EXCEPTION, e))
				.build()
		);
		//databaseScheduler.setExecuteExistingDelayedTasksAfterShutdownPolicy(false);
	}
	
	/**
	 * Initialize database manager
	 *
	 * @param storageType the storage type to initialize
	 * @return the database dispatcher initialized
	 */
	protected IDatabaseDispatcher init(StorageType storageType) {
		// Initialize the correct dispatcher (File/SQL)
		IDatabaseDispatcher ret = initializeDispatcher(storageType);
		
		// Check if supported
		if (ret != null) {
			// Initialize it
			ret.init();
			if (ret.isFailed())
				return null;
		}
		return ret;
	}
	
	/**
	 * Initialize database dispatcher
	 *
	 * @param storageType the storage type to initialize
	 * @return the database dispatcher initialized
	 */
	protected abstract IDatabaseDispatcher initializeDispatcher(StorageType storageType);
	
	public CompletableFuture<Void> executeSafelyAsync(Runnable runnable) {
		return CompletableFuture.runAsync(runnable, databaseScheduler);
	}
	
	public <T> CompletableFuture<T> executeSafelySupplyAsync(Supplier<T> supplier) {
		return CompletableFuture.supplyAsync(supplier, databaseScheduler);
	}
	
	/**
	 * Reload database manager
	 */
	public void reload() {
		// Stop if already initialized
		stop();
		
		// Check if storages are valid
		if (getDatabaseType() == null) {
			plugin.getLoggerManager().logError(Constants.DEBUG_DB_INIT_FAILED_NOTFOUND);
			plugin.setPluginDisabled(true);
			return;
		}
		
		plugin.getLoggerManager().logDebug(String.format(Constants.DEBUG_DB_INIT, getDatabaseType().getFormattedName()), true);
		
		// Initialize storages
		database = init(getDatabaseType());
		
		// Check if something gone wrong, if so stop the plugin
		if (database == null) {
			plugin.getLoggerManager().logError(Constants.DEBUG_DB_INIT_FAILED);
			plugin.setPluginDisabled(true);
		}
	}
	
	/**
	 * Stop all databases
	 */
	public final void stop() {
		if (database != null) {
			database.stop();
		}
	}
}
