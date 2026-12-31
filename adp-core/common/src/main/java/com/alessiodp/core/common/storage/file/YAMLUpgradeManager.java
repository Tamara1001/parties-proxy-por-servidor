package com.alessiodp.core.common.storage.file;

import com.alessiodp.core.common.ADPPlugin;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
public abstract class YAMLUpgradeManager {
	@NotNull protected final ADPPlugin plugin;
	@NotNull protected final YAMLDao databaseFile;
	
	public void checkForUpgrades() {
		int version = databaseFile.getYaml().getInt("database-version", -1);
		if (version >= 0) {
			upgradeDatabase(version);
		}
	}
	
	/**
	 * Upgrade the database
	 *
	 * @param currentVersion the current version of the database
	 */
	protected abstract void upgradeDatabase(int currentVersion);
}
