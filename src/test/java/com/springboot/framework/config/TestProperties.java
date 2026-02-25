package com.springboot.framework.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class TestProperties {

    private static final String CONFIG_FILE = "/framework.properties";
    private static final Properties PROPERTIES = loadProperties();

    private TestProperties() {
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream inputStream = TestProperties.class.getResourceAsStream(CONFIG_FILE)) {
            if (inputStream == null) {
                throw new IllegalStateException("Unable to load config file: " + CONFIG_FILE);
            }
            properties.load(inputStream);
            return properties;
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to read config file: " + CONFIG_FILE, exception);
        }
    }

    public static String getRequired(String key) {
        String value = PROPERTIES.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException("Missing required property: " + key);
        }
        return value.trim();
    }
}
