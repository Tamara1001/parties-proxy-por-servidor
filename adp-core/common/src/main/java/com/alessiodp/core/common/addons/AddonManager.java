package com.alessiodp.core.common.addons;

import com.alessiodp.core.common.ADPPlugin;
import lombok.AllArgsConstructor;
import org.jetbrains.annotations.NotNull;

@AllArgsConstructor
public abstract class AddonManager {
	@NotNull protected final ADPPlugin plugin;
	
	/**
	 * Load all addons
	 */
	public abstract void loadAddons();
}