package com.alessiodp.core.common.configuration;

import com.alessiodp.core.common.ADPPlugin;
import com.alessiodp.core.common.logging.logger.ADPLogger;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.simpleyaml.configuration.file.YamlFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ConfigurationFileTest {
	private final static ADPPlugin plugin = mock(ADPPlugin.class);
	
	@BeforeAll
	public static void setUp() {
		when(plugin.getResource(anyString())).thenAnswer((a) -> ClassLoader.getSystemResourceAsStream(a.getArgument(0)));
		ADPLogger testLogger = mock(ADPLogger.class);
		doNothing().when(testLogger).info(anyString());
		when(plugin.getLogger()).thenReturn(testLogger);
	}
	
	@Test
	public void testDefaultLoad() throws IOException {
		YamlFile yaml = YamlFile.loadConfiguration(
				() -> new InputStreamReader(plugin.getResource("configs/test.yml"))
		);
		assertNotNull(yaml);
		validateYaml(yaml);
	}
	
	@Test
	public void testLoad(@TempDir Path tempDir) throws IOException {
		ConfigTest config = new ConfigTest(plugin);
		config.initializeConfiguration(tempDir);
		assertTrue(config.exists());
		config.loadFileOptions();
		
		validateYaml(config.getConfiguration());
		assertEquals(14, countLines(config.getConfiguration().saveToString()));
	}
	
	@Test
	public void testSave(@TempDir Path tempDir) {
		ConfigTest config = new ConfigTest(plugin);
		config.initializeConfiguration(tempDir);
		assertTrue(config.exists());
		config.loadFileOptions();
		ConfigTest.C_TEST = true;
		
		config.saveOptions();
		
		assertTrue(config.getConfiguration().getBoolean("this.is.c-test"));
	}
	
	@Test
	public void testLoadConfiguration(@TempDir Path tempDir) {
		ConfigTest config = new ConfigTest(plugin);
		config.initializeConfiguration(tempDir);
		assertTrue(config.exists());
		config.loadFileOptions();
		
		assertTrue(ConfigTest.A_TEST);
		assertFalse(ConfigTest.B_TEST);
		assertEquals("test", ConfigTest.NOT_A_TEST);
		assertEquals((Double) 10.0D, ConfigTest.DOUBLE_LIST.get(0));
		assertEquals((Double) 20.0D, ConfigTest.DOUBLE_LIST.get(1));
	}
	
	@Test
	public void testUpgradeConfiguration(@TempDir Path tempDir) {
		ConfigTest config = new ConfigTest(plugin);
		config.initializeConfiguration(tempDir);
		assertTrue(config.exists());
		config.checkVersion(true);
		
		config.loadFileOptions();
		assertTrue(ConfigTest.A_TEST);
		ConfigTest.A_TEST = false;
		config.saveOptions();
		
		config.setLatestVersion(2);
		config.initializeConfiguration(tempDir);
		assertTrue(config.exists());
		config.checkVersion(true);
		
		config.loadFileOptions();
		assertFalse(ConfigTest.A_TEST);
	}
	
	private void validateYaml(YamlFile yaml) {
		assertTrue(yaml.getBoolean("this.is.a-test"));
		assertFalse(yaml.getBoolean("this.is.b-test"));
		assertEquals("test", yaml.getString("this.not-a-test"));
	}
	
	private int countLines(String str){
		String[] lines = str.split("\r\n|\r|\n");
		return lines.length;
	}
	
}
