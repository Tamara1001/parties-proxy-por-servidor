package com.alessiodp.core.common.configuration;

import org.simpleyaml.configuration.file.YamlConfigurationOptions;
import org.simpleyaml.configuration.implementation.SimpleYamlImplementation;

public class ADPSimpleYamlImplementation extends SimpleYamlImplementation {
	@Override
	public void configure(YamlConfigurationOptions options) {
		super.configure(options);
		
		// Increase YAML line width from 80 (default) to 10000
		// Fixes a rare issue that causes the save() to write wrongly a really long line
		this.getDumperOptions().setWidth(10000);
	}
}
