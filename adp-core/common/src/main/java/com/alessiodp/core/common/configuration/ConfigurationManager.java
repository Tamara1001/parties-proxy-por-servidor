package com.alessiodp.core.common.configuration;

import com.alessiodp.core.common.ADPPlugin;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public abstract class ConfigurationManager {
	protected final ADPPlugin plugin;
	@Getter private final List<ConfigurationFile> configs = new ArrayList<>();
	
	public ConfigurationManager(@NotNull ADPPlugin plugin) {
		this.plugin = plugin;
	}
	
	/**
	 * Reload configuration files
	 */
	public final void reload() {
		// Load defaults
		for (ConfigurationFile cf : configs) {
			cf.initializeConfiguration(plugin.getFolder());
		}
		
		// Check versions
		for (ConfigurationFile cf : configs) {
			if (cf.exists()) {
				cf.checkVersion(isAutoUpgradeEnabled());
			}
		}
		
		performChanges();
	}
	
	/**
	 * Is the automatic upgrade of configs enabled?
	 *
	 * @return true if enabled
	 */
	protected abstract boolean isAutoUpgradeEnabled();
	
	/**
	 * Perform any change to the settings or other classes at the end of configuration load
	 */
	protected abstract void performChanges();
	
	/**
	 * Check for outdated configs
	 *
	 * @param outdatedMessage the outdated message to print
	 */
	protected void checkOutdatedConfigs(String outdatedMessage) {
		// Check if outdated
		for (ConfigurationFile cf : configs) {
			if (cf.isOutdated()) {
				plugin.getLoginAlertsManager().getLoginAlerts().add(outdatedMessage
						.replace("%config%", cf.getFileName()));
				
				plugin.getLoggerManager().logWarn(String.format(Constants.DEBUG_CONFIG_OUTDATED, cf.getFileName()));
			}
		}
	}
}
