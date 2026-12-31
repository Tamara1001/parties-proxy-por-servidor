package com.alessiodp.core.common.storage.sql.connection;

import com.alessiodp.core.common.storage.StorageType;
import com.zaxxer.hikari.HikariConfig;

public class MariaDBConnectionFactory extends HikariConfiguration {
	
	@Override
	public void setupCredentials(HikariConfig config) {
		config.setDataSourceClassName("org.mariadb.jdbc.MariaDbDataSource");
		config.addDataSourceProperty("url",
				String.format("jdbc:mariadb://%s:%s/%s%s",
						serverName,
						port,
						databaseName,
						!additionalParameters.isEmpty() ? "?" + additionalParameters : ""
				)
		);
		
		config.setUsername(username);
		config.setPassword(password);
	}
	
	@Override
	public void setupProperties(HikariConfig config) {
		// Nothing to do
	}
	
	@Override
	public StorageType getType() {
		return StorageType.MARIADB;
	}
}
