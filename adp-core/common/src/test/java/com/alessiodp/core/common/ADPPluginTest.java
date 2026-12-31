package com.alessiodp.core.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.spy;

public class ADPPluginTest {
	
	@Test
	public void testJavaVersion() {
		ADPPlugin plugin = spy(ADPPlugin.class);
		assertEquals(8, plugin.getJavaVersion("1.8"));
		assertEquals(11, plugin.getJavaVersion("11"));
		assertEquals(16, plugin.getJavaVersion("16"));
		assertEquals(16, plugin.getJavaVersion("16-ea"));
	}
}
