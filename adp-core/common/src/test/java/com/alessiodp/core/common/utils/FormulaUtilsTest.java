package com.alessiodp.core.common.utils;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class FormulaUtilsTest {
	
	@BeforeAll
	public static void setUp() {
		FormulaUtils.initializeEngine();
	}
	
	@Test
	public void testSumOperation() {
		assertEquals(2, FormulaUtils.calculateAsInteger("1+1"));
	}
	
	@Test
	public void testMultOperation() {
		assertEquals(4, FormulaUtils.calculateAsInteger("2*2"));
		assertEquals(4, FormulaUtils.calculateAsInteger("2.0*2"));
	}
	
	@Test
	public void testDivOperation() {
		assertEquals(3, FormulaUtils.calculateAsInteger("6/2"));
		assertEquals("3", FormulaUtils.calculateAsString("6/2"));
	}
	
	@Test
	public void testDivOperationFloating() {
		assertEquals("2.5", FormulaUtils.calculateAsString("5/2"));
		assertEquals(2.5D, FormulaUtils.calculateAsDouble("5/2"));
		assertEquals(2502.5D, FormulaUtils.calculateAsDouble("5005/2"));
	}
	
	@Test
	public void testLogOperation() {
		assertEquals(0, FormulaUtils.calculateAsDouble("log(1)"));
	}
}
