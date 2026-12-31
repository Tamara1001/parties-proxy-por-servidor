package com.alessiodp.core.common.utils;

import net.objecthunter.exp4j.ExpressionBuilder;

public class FormulaUtils {
	private static boolean active = false;
	
	public static void initializeEngine() {
		try {
			Class.forName("net.objecthunter.exp4j.Expression");
			active = true;
		} catch (Exception ignored) {
			active = false;
			throw new RuntimeException("Failed to load expression engine (exp4j)");
		}
	}
	
	public static double calculateAsDouble(String formula) {
		if (active) {
			return new ExpressionBuilder(formula)
					.build()
					.evaluate();
		}
		return 0;
	}
	
	public static int calculateAsInteger(String formula) {
		return (int) calculateAsDouble(formula);
	}
	
	public static String calculateAsString(String formula) {
		if (active) {
			double result = calculateAsDouble(formula);
			if (result % 1 == 0)
				return Integer.toString((int) result);
			return Double.toString(result);
		}
		return null;
	}
}
