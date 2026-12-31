package com.alessiodp.core.common.configuration;

import com.alessiodp.core.common.ADPPlugin;
import com.google.common.io.ByteStreams;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.simpleyaml.configuration.file.YamlFile;
import org.simpleyaml.utils.Validate;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@RequiredArgsConstructor
public abstract class ConfigurationFile {
	@NotNull protected final ADPPlugin plugin;
	@Getter private boolean outdated = false;
	@Getter protected YamlFile configuration;
	protected Path configurationPath;
	
	/**
	 * Initialize the configuration into the path of plugin folder
	 *
	 * @param pluginFolder the plugin folder path
	 */
	public void initializeConfiguration(Path pluginFolder) {
		loadDefaultOptions();
		
		configurationPath = saveDefaultConfigurationFile(pluginFolder);
		configuration = new YamlFile(new ADPSimpleYamlImplementation());
		configuration.setConfigurationFile(configurationPath.toFile());
		try {
			configuration.options().indent(2);
			configuration.options().indentList(0);
			configuration.loadWithComments();
			
			if (exists())
				loadFileOptions();
		} catch (Exception ex) {
			plugin.getLogger().error(Constants.DEBUG_CONFIG_LOAD_ERROR, ex);
		}
	}
	
	/**
	 * Check if configuration file exists
	 *
	 * @return true if exists
	 */
	public boolean exists() {
		return configuration != null && configuration.exists();
	}
	
	/**
	 * Save default configuration file to path folder, if not exists, and return the path
	 *
	 * @param path the file path
	 * @return the path of the old or new configuration file
	 */
	public Path saveDefaultConfigurationFile(@NotNull Path path) {
		Path ret = path.resolve(getFileName());
		try {
			if (!Files.exists(path)) {
				Files.createDirectories(path);
			}
			if (!Files.exists(ret)) {
				InputStream inputStream = plugin.getResource(getResourceName());
				if (inputStream != null) {
					byte[] data = ByteStreams.toByteArray(inputStream);
					
					Files.write(ret, data);
				} else {
					plugin.getLoggerManager().logError(String.format(Constants.DEBUG_CONFIG_SAVE_DEFAULT_ERROR, getResourceName()));
				}
			}
		} catch (Exception ex) {
			plugin.getLoggerManager().logError(Constants.DEBUG_CONFIG_SAVE_ERROR, ex);
		}
		return ret;
	}
	
	/**
	 * Save options
	 */
	public void saveOptions() {
		Validate.notNull(configuration, "The YAML configuration cannot be null, please initialize it first");
		
		try {
			saveCustomOptions();
			
			Field[] fs = getClass().getFields();
			for (Field f : fs) {
				ConfigOption co = f.getAnnotation(ConfigOption.class);
				if (co != null) {
					configuration.set(co.path(), f.get(null));
				}
			}
			
			configuration.save();
		} catch (Exception ex) {
			plugin.getLogger().error(Constants.DEBUG_CONFIG_SAVE_ERROR, ex);
		}
	}
	
	/**
	 * Save custom options for sub classes
	 */
	protected void saveCustomOptions() {}
	
	/**
	 * Load default config options from the resource folder
	 */
	public void loadDefaultOptions() {
		try {
			YamlFile yamlConfiguration = YamlFile.loadConfiguration(() -> plugin.getResource(getResourceName()));
			loadFromConfiguration(yamlConfiguration);
			
			loadCustomDefaultOptions();
		} catch (IOException ex) {
			plugin.getLogger().error(Constants.DEBUG_CONFIG_LOAD_DEFAULT_ERROR, ex);
		}
	}
	
	/**
	 * Load custom default options
	 */
	protected void loadCustomDefaultOptions() {}
	
	/**
	 * Load config options from the already initialized configuration file
	 */
	public void loadFileOptions() {
		Validate.notNull(configuration, "The YAML configuration cannot be null, please initialize it first");
		
		loadFromConfiguration(configuration);
		
		loadCustomFileOptions();
	}
	
	/**
	 * Load custom config options
	 */
	protected void loadCustomFileOptions() {}
	
	private void loadFromConfiguration(@NotNull YamlFile yamlConfiguration) {
		Field[] fields = getClass().getFields();
		for (Field field : fields) {
			ConfigOption co = field.getAnnotation(ConfigOption.class);
			if (co != null) {
				try {
					Object value = null;
					
					// If are lists, better use direct get
					if (field.getType() == List.class && field.getGenericType() instanceof ParameterizedType) {
						Type type = ((ParameterizedType) field.getGenericType()).getActualTypeArguments()[0];
						if (type == Integer.class) {
							value = yamlConfiguration.getIntegerList(co.path());
						} else if (type == Double.class) {
							value = yamlConfiguration.getDoubleList(co.path());
						} else if (type == Float.class) {
							value = yamlConfiguration.getFloatList(co.path());
						} else if (type == Short.class) {
							value = yamlConfiguration.getShortList(co.path());
						} else if (type == String.class) {
							value = yamlConfiguration.getStringList(co.path());
						}
					}
					
					// Otherwise get it normally
					if (value == null)
						value = yamlConfiguration.get(co.path());
					
					if (value != null) {
						field.set(null, value);
					} else if (!co.nullable()) {
						plugin.getLoggerManager().logWarn(String.format(Constants.DEBUG_CONFIG_NOTFOUND, co.path(), getFileName()));
					}
				} catch (Exception ex) {
					plugin.getLogger().error(Constants.DEBUG_CONFIG_LOAD_ERROR, ex);
				}
			}
		}
	}
	
	private void loadFromOutdatedConfiguration(@NotNull YamlFile yamlConfiguration) {
		try {
			Field[] fields = getClass().getFields();
			for (Field field : fields) {
				ConfigOption co = field.getAnnotation(ConfigOption.class);
				if (co != null && yamlConfiguration.get(co.path()) != null) {
					configuration.set(co.path(), yamlConfiguration.get(co.path()));
				}
			}
			
			configuration.save();
			
			// Reload options from the file
			loadFileOptions();
		} catch (Exception ex) {
			plugin.getLogger().error(Constants.DEBUG_CONFIG_SAVE_ERROR, ex);
		}
	}
	
	/**
	 * Check the version of the configuration and upgrade it if outdated
	 *
	 * @param autoUpgrade true to auto upgrade configuration file if outdated
	 */
	public void checkVersion(boolean autoUpgrade) {
		Validate.notNull(configuration, "The YAML configuration cannot be null, please initialize it first");
		
		outdated = configuration.getInt("dont-edit-this.version", -1) < getLatestVersion();
		if (outdated && autoUpgrade) {
			plugin.getLogger().info(String.format(Constants.DEBUG_CONFIG_UPGRADING,
					getFileName(), configuration.getInt("dont-edit-this.version", -1), getLatestVersion()));
			
			Path outdatedPath = configurationPath.getParent();
			String outdatedFileName = getFileName() + ".outdated";
			int counter = 1;
			while (outdatedPath.resolve(outdatedFileName).toFile().exists()) {
				outdatedFileName = getFileName() + ".outdated" + counter;
				counter++;
			}
			if (outdatedPath.resolve(getFileName()).toFile().renameTo(outdatedPath.resolve(outdatedFileName).toFile())) {
				initializeConfiguration(outdatedPath);
				
				try {
					YamlFile outdatedConfiguration = new YamlFile(outdatedPath.resolve(outdatedFileName).toFile());
					outdatedConfiguration.load();
					
					loadFromOutdatedConfiguration(outdatedConfiguration);
					
					outdated = false;
					plugin.getLogger().info(String.format(Constants.DEBUG_CONFIG_UPGRADED, getFileName()));
				} catch (Exception ex) {
					plugin.getLogger().error(Constants.DEBUG_CONFIG_LOAD_ERROR, ex);
				}
			} else
				plugin.getLogger().error(String.format(Constants.DEBUG_CONFIG_UPGRADE_RENAME_FAILED, getFileName(), outdatedFileName));
		}
	}
	
	/**
	 * Get the configuration file name
	 *
	 * @return the configuration file name
	 */
	public abstract String getFileName();
	
	/**
	 * Get the configuration file path
	 *
	 * @return the configuration resource name
	 */
	public abstract String getResourceName();
	
	/**
	 * Get latest version of the configuration
	 *
	 * @return the latest configuration version
	 */
	public abstract int getLatestVersion();
}
