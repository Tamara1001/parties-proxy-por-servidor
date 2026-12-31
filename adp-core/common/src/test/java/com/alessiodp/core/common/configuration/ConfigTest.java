package com.alessiodp.core.common.configuration;

import com.alessiodp.core.common.ADPPlugin;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ConfigTest extends ConfigurationFile {
	@Getter @Setter private int latestVersion = 1;
	
	@ConfigOption(path = "this.is.a-test")
	public static boolean A_TEST;
	@ConfigOption(path = "this.is.b-test")
	public static boolean B_TEST;
	@ConfigOption(path = "this.is.c-test")
	public static boolean C_TEST;
	@ConfigOption(path = "this.not-a-test")
	public static String NOT_A_TEST;
	@ConfigOption(path = "this.parameterized-list-double")
	public static List<Double> DOUBLE_LIST;
	
	public ConfigTest(@NotNull ADPPlugin plugin) {
		super(plugin);
	}
	
	@Override
	public String getFileName() {
		return "test.yml";
	}
	
	@Override
	public String getResourceName() {
		return "configs/test.yml";
	}
}
