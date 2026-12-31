package com.alessiodp.core.common.storage.sql.migrator;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.logging.LoggerManager;
import com.alessiodp.core.common.storage.sql.connection.ConnectionFactory;
import com.alessiodp.core.common.storage.sql.dao.SchemaHistoryDao;
import com.alessiodp.core.common.storage.sql.dao.SchemaHistoryH2Dao;
import com.alessiodp.core.common.storage.sql.dao.SchemaHistorySQLiteDao;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class StorageTest {
	
	@BeforeAll
	public static void setUp() {
		ADPPlugin mockPlugin = mock(ADPPlugin.class);
		LoggerManager mockLoggerManager = mock(LoggerManager.class);
		when(mockPlugin.getLoggerManager()).thenReturn(mockLoggerManager);
		when(mockPlugin.getFolder()).thenReturn(Paths.get("./"));
	}
	
	@Test
	public void testCreate(@TempDir Path tempDir) throws IOException {
		ConnectionFactory cf = MigratorTest.getConnectionFactoryH2();
		create(cf.getJdbi().onDemand(SchemaHistoryH2Dao.class));
		cf.stop();
		
		cf = MigratorTest.getConnectionFactorySQLite(tempDir);
		create(cf.getJdbi().onDemand(SchemaHistorySQLiteDao.class));
		cf.stop();
	}
	
	private void create(SchemaHistoryDao dao) {
		dao.create();
		assertEquals(dao.higherVersion(), 0);
		
		dao.drop();
	}
	
	@Test
	public void testInsert(@TempDir Path tempDir) throws IOException {
		ConnectionFactory cf = MigratorTest.getConnectionFactoryH2();
		insert(cf.getJdbi().onDemand(SchemaHistoryH2Dao.class));
		cf.stop();
		
		cf = MigratorTest.getConnectionFactorySQLite(tempDir);
		insert(cf.getJdbi().onDemand(SchemaHistorySQLiteDao.class));
		cf.stop();
	}
	
	private void insert(SchemaHistoryDao dao) {
		dao.create();
		
		dao.insert(1, "test", "test2", 1);
		assertEquals(dao.higherVersion(), 1);
		
		dao.insert(2, "test", "test2", 1);
		dao.insert(3, "test", "test2", 1);
		assertEquals(dao.higherVersion(), 3);
		
		dao.drop();
	}
}