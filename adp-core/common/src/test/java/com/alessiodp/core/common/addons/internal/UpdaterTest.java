package com.alessiodp.core.common.addons.internal;

import com.alessiodp.core.common.ADPPlugin;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

public class UpdaterTest {
	private final static ADPUpdater updater = new ADPUpdater(mock(ADPPlugin.class));
	private final static String currentVersion = "2.5.10";
	
	@Test
	public void testCheckVersionMajor() {
		assertTrue(updater.checkVersion("3.0.0", currentVersion));
		assertFalse(updater.checkVersion("0.0.0", currentVersion));
	}
	
	@Test
	public void testCheckVersionMinor() {
		assertTrue(updater.checkVersion("2.10.0", currentVersion));
		assertFalse(updater.checkVersion("2.0.0", currentVersion));
	}
	
	@Test
	public void testCheckVersionPatch() {
		assertTrue(updater.checkVersion("2.5.20", currentVersion));
		assertFalse(updater.checkVersion("2.5.0", currentVersion));
	}
	
	@Test
	public void testCheckVersionSnapshot() {
		assertTrue(updater.checkVersion("2.5.20", currentVersion + "-SNAPSHOT"));
		assertFalse(updater.checkVersion("2.5.0", currentVersion + "-SNAPSHOT"));
	}
	
	@Test
	public void testCheckVersionReleaseCandidate() {
		assertFalse(updater.checkVersion("3.0.0-rc.1", currentVersion));
		assertTrue(updater.checkVersion("3.0.0-rc.1", currentVersion + "-rc.1"));
		assertTrue(updater.checkVersion("3.0.0-rc.3", currentVersion + "-rc.2"));
		assertFalse(updater.checkVersion("3.0.0-rc.2", "3.0.0-rc.2"));
		assertFalse(updater.checkVersion("3.0.0-rc.1", "3.0.0-rc.2"));
	}
}
