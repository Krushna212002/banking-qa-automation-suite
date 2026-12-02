package com.banking.qa.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Properties;

/**
 * Thread-safe configuration reader implementing strict lookup priority:
 * System Property (-Dkey=val) -> Environment Variable (KEY_NAME) -> config.properties.
 */
public final class ConfigReader {

    private static final Logger LOG = LogManager.getLogger(ConfigReader.class);
    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream is = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (is != null) {
                PROPERTIES.load(is);
                LOG.info("Loaded config.properties successfully.");
            } else {
                LOG.warn("config.properties not found on classpath; relying on system/env configuration.");
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Failed to load config.properties: " + e.getMessage());
        }
    }

    private ConfigReader() {
    }

    /**
     * Resolves configuration value using System Property -> Environment Variable -> config.properties.
     */
    public static String get(String key) {
        String sysVal = System.getProperty(key);
        if (sysVal != null && !sysVal.isBlank()) {
            return sysVal.trim();
        }

        String envKey = toEnvKey(key);
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }

        String directEnv = System.getenv(key);
        if (directEnv != null && !directEnv.isBlank()) {
            return directEnv.trim();
        }

        String propVal = PROPERTIES.getProperty(key);
        return propVal != null ? propVal.trim() : "";
    }

    public static String get(String key, String defaultValue) {
        String val = get(key);
        return val.isBlank() ? defaultValue : val;
    }

    public static int getInt(String key, int defaultValue) {
        String val = get(key);
        if (val.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            LOG.warn("Invalid integer for key '{}': '{}'. Using default {}.", key, val, defaultValue);
            return defaultValue;
        }
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String val = get(key);
        return val.isBlank() ? defaultValue : Boolean.parseBoolean(val);
    }

    public static String getBrowser() {
        return get("browser", "chrome").toLowerCase(Locale.ROOT);
    }

    public static boolean isHeadless() {
        return getBoolean("headless", false);
    }

    public static int getAppPort() {
        return getInt("app.port", 8085);
    }

    public static String getAppBaseUrl() {
        String sysOrEnvUrl = System.getProperty("app.base.url");
        if (sysOrEnvUrl != null && !sysOrEnvUrl.isBlank()) {
            return sysOrEnvUrl.trim();
        }
        String envUrl = System.getenv("APP_BASE_URL");
        if (envUrl != null && !envUrl.isBlank()) {
            return envUrl.trim();
        }
        String host = get("app.host", "localhost");
        return "http://" + host + ":" + getAppPort();
    }

    public static String getDbUrl() {
        return get("db.url",
                "jdbc:mysql://localhost:3306/banking_qa?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    }

    public static String getDbUser() {
        return get("db.user", "root");
    }

    public static String getDbPassword() {
        return get("db.password", "");
    }

    public static String getGeminiApiKey() {
        return get("gemini.api.key", "");
    }

    public static String getGeminiModel() {
        return get("gemini.model", "gemini-3.8-flash");
    }

    private static String toEnvKey(String key) {
        return key.toUpperCase(Locale.ROOT).replace('.', '_');
    }
}
