package com.alessiodp.core.common.storage.dispatchers;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.configuration.Constants;
import com.alessiodp.core.common.storage.StorageType;
import com.alessiodp.core.common.storage.interfaces.IDatabaseDispatcher;
import com.alessiodp.core.common.storage.sql.connection.ConnectionFactory;
import com.alessiodp.core.common.storage.sql.migrator.Migrator;
import com.alessiodp.core.common.storage.sql.migrator.MigratorConfiguration;
import com.alessiodp.core.common.utils.CommonUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jdbi.v3.core.Handle;
import org.jdbi.v3.core.statement.SqlLogger;
import org.jdbi.v3.core.statement.StatementContext;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedList;
import java.util.TreeSet;

@RequiredArgsConstructor
public abstract class SQLDispatcher implements IDatabaseDispatcher {
	@NotNull protected final ADPPlugin plugin;
	@NotNull @Getter protected final StorageType storageType;
	
	@Getter protected ConnectionFactory connectionFactory;
	
	@Override
	public final void stop() {
		if (!isFailed())
			connectionFactory.stop();
	}
	
	@Override
	public final boolean isFailed() {
		return connectionFactory == null || connectionFactory.isFailed();
	}
	
	@Override
	public void init() {
		// Initialize DAO
		connectionFactory = initConnectionFactory();
		
		// Check if initialized
		if (connectionFactory != null) {
			connectionFactory.init();
			
			// Check for failures
			if (!connectionFactory.isFailed()) {
				// Setup logger
				connectionFactory.getJdbi().setSqlLogger(new SqlLogger() {
					@Override
					public void logBeforeExecution(StatementContext context) {
						plugin.getLoggerManager().logDebug(String.format(Constants.DEBUG_DB_QUERY_EXECUTE, context.getRenderedSql()), true);
					}
				});
				
				try {
					MigratorConfiguration migratorConfiguration = prepareMigrator();
					migrateTables(migratorConfiguration.load(plugin, this));
				} catch (Exception ex) {
					throw new RuntimeException(ex);
				}
			}
		}
	}
	
	/**
	 * Initialize the SQL connection factory
	 *
	 * @return the initialized connection factory
	 */
	protected abstract ConnectionFactory initConnectionFactory();
	
	/**
	 * Prepare the Migrator class
	 *
	 * @return the Migrator configuration
	 */
	protected MigratorConfiguration prepareMigrator() {
		return Migrator.configure()
				.setConnectionFactory(connectionFactory)
				.setLocation("db/migrations/" + CommonUtils.toLowerCase(storageType.name()) + "/")
				.setScripts(lookupMigrateScripts())
				.setStorageType(storageType)
				.setStartMigration(1)
				.setBackwardMigration(getBackwardMigration());
	}
	
	/**
	 * Lookup for Migrator scripts
	 *
	 * @return a set of migrate scripts
	 */
	protected TreeSet<String> lookupMigrateScripts() {
		return new TreeSet<>();
	}
	
	/**
	 * Start Migrator.migrate
	 *
	 * @param migrator the Migrator instance
	 */
	protected void migrateTables(Migrator migrator) {
		migrator.migrate();
	}
	
	/**
	 * Get the backward migration file
	 *
	 * @return the migration file number, -1 to disable
	 */
	protected int getBackwardMigration() {
		return 0;
	}
	
	/**
	 * Perform a migration in this database
	 *
	 * @param transaction the database transaction
	 * @param queries the list of queries of the migration
	 * @param version the version of the database
	 */
	public void performMigration(Handle transaction, LinkedList<String> queries, int version) {
		queries.forEach(transaction::execute);
	}
}