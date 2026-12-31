package com.alessiodp.core.common.scheduler;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.logging.LoggerManager;
import com.alessiodp.core.common.storage.DatabaseManager;
import com.alessiodp.core.common.storage.StorageType;
import com.alessiodp.core.common.storage.interfaces.IDatabaseDispatcher;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Paths;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class SchedulerTest {
	private final static ADPPlugin mockPlugin = mock(ADPPlugin.class);
	private final static DatabaseManager databaseManager = new DatabaseManager(mockPlugin) {
		@Override
		protected IDatabaseDispatcher initializeDispatcher(StorageType storageType) {
			return null;
		}
	};
	
	@BeforeAll
	public static void setUp() {
		LoggerManager mockLoggerManager = mock(LoggerManager.class);
		when(mockPlugin.getLoggerManager()).thenReturn(mockLoggerManager);
		when(mockPlugin.getFolder()).thenReturn(Paths.get("./"));
	}
	
	@Test
	public void testSafelyAsync() throws Exception {
		ReentrantLock lock = new ReentrantLock();
		
		Runnable checker = () -> {
			assertFalse(lock.isLocked());
			lock.lock();
			assertTrue(lock.isLocked());
			try {
				Thread.sleep(200);
			} catch (InterruptedException e) {
				e.printStackTrace();
				fail(e.getMessage());
			}
			lock.unlock();
			assertFalse(lock.isLocked());
		};
		
		CompletableFuture<Void> cf1 = CompletableFuture.runAsync(() -> databaseManager.executeSafelyAsync(checker));
		CompletableFuture<Void> cf2 = CompletableFuture.runAsync(() -> databaseManager.executeSafelyAsync(checker));
		CompletableFuture<Void> cf3 = CompletableFuture.runAsync(() -> databaseManager.executeSafelyAsync(checker));
		
		cf1.get();
		cf2.get();
		cf3.get();
	}
}
