package com.alessiodp.core.common.utils;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

public class CommonUtilsTest {
	
	@Test
	public void testGetOrNonNull() {
		assertEquals(Integer.valueOf(1), CommonUtils.getOr(1, 2));
	}
	
	@Test
	public void testGetOrNull() {
		assertEquals(Integer.valueOf(2), CommonUtils.getOr(null, 2));
	}
	
	@Test
	public void testGetNoEmptyOrNonEmpty() {
		assertEquals("1", CommonUtils.getNoEmptyOr("1", "2"));
	}
	
	@Test
	public void testGetNoEmptyOrEmpty() {
		assertEquals("2", CommonUtils.getNoEmptyOr("", "2"));
		assertEquals("2", CommonUtils.getNoEmptyOr(null, "2"));
	}
	
	@Test
	public void testIfNonNullDo() {
		CommonUtils.ifNonNullDo(null, (t) -> fail());
	}
	
	@Test
	public void testIfNonEmptyDoConsumer() {
		CommonUtils.ifNonEmptyDo("", (t) -> fail());
		CommonUtils.ifNonEmptyDo(null, (t) -> fail());
	}
	
	@Test
	public void testIfNonEmptyDoRunnable() {
		CommonUtils.ifNonEmptyDo("", (Runnable) Assertions::fail);
		CommonUtils.ifNonEmptyDo(null, (Runnable) Assertions::fail);
	}
	
	@Test
	public void testToUpperCase() {
		assertEquals("1AB", CommonUtils.toUpperCase("1aB"));
		assertEquals("AABB CCDD", CommonUtils.toUpperCase("AaBb CcDd"));
	}
	
	@Test
	public void testToLowerCase() {
		assertEquals("1ab", CommonUtils.toLowerCase("1aB"));
		assertEquals("aabb ccdd", CommonUtils.toLowerCase("AaBb CcDd"));
	}
	
	@Test
	public void testFormatInteger() {
		assertEquals("0", CommonUtils.formatInteger(0));
		assertEquals("1", CommonUtils.formatInteger(1));
		assertEquals("1,234", CommonUtils.formatInteger(1234));
		assertEquals("1,234,567", CommonUtils.formatInteger(1234567));
	}
	
	@Test
	public void testFormatDouble() {
		assertEquals("0", CommonUtils.formatDouble(0D));
		assertEquals("1", CommonUtils.formatDouble(1D));
		assertEquals("1", CommonUtils.formatDouble(1.0D));
		assertEquals("1.123", CommonUtils.formatDouble(1.123D));
		assertEquals("1.123", CommonUtils.formatDouble(1.12300D));
		assertEquals("12,345", CommonUtils.formatDouble(12345.0D));
		assertEquals("12,345,678", CommonUtils.formatDouble(12345678.0D));
	}
}
