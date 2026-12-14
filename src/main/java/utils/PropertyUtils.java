package utils;

import config.FrameworkConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Thread-safe configuration reader for {@code configuration.properties}.
 * JVM system properties ({@code -Dkey=value}) take precedence over file values.
 */
public final class PropertyUtils {

    private static final Logger LOG = LogManager.getLogger(PropertyUtils.class);
    private static final Properties PROPERTIES = new Properties();
    private static volatile boolean loaded = false;

    private PropertyUtils() {
    }

    private static synchronized void loadIfNeeded() {
        if (loaded) {
            return;
        }
        String configPath = FrameworkConstants.getConfigFilePath();
        try (InputStream input = new FileInputStream(configPath)) {
            PROPERTIES.load(input);
            loaded = true;
            LOG.info("Loaded configuration from {}", configPath);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load configuration file: " + configPath, e);
        }
    }

    public static synchronized void reload() {
        loaded = false;
        PROPERTIES.clear();
        loadIfNeeded();
    }

    public static String get(String key) {
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isBlank()) {
            return sysProp.trim();
        }
        loadIfNeeded();
        String value = PROPERTIES.getProperty(key);
        return value != null ? value.trim() : null;
    }

    public static String get(String key, String defaultValue) {
        String value = get(key);
        return (value == null || value.isEmpty()) ? defaultValue : value;
    }

    public static int getInt(String key, int defaultValue) {
        String value = get(key);
        if (value == null || value.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            LOG.warn("Invalid integer property '{}'='{}', using default {}", key, value, defaultValue);
            return defaultValue;
        }
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key);
        if (value == null || value.isEmpty()) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value);
    }
}
