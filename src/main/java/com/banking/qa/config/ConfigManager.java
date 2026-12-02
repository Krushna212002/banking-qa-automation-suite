package com.banking.qa.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Centralized configuration loader combining classpath config.properties,
 * JVM system properties, and required runtime environment variables.
 */
public final class ConfigManager {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = ConfigManager.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                PROPS.load(in);
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Failed to load config.properties: " + e.getMessage());
        }
    }

    private ConfigManager() {
    }

    public static String get(String key, String defaultValue) {
        String sysVal = System.getProperty(key);
        if (sysVal != null && !sysVal.isBlank()) {
            return sysVal.trim();
        }
        String fileVal = PROPS.getProperty(key);
        if (fileVal != null && !fileVal.isBlank()) {
            return fileVal.trim();
        }
        return defaultValue;
    }

    public static String getDbUrl() {
        String envUrl = System.getenv("DB_URL");
        if (envUrl != null && !envUrl.isBlank()) {
            return envUrl.trim();
        }
        return get("db.url",
                "jdbc:mysql://localhost:3306/banking_qa?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    }

    public static String getDbUser() {
        String envUser = System.getenv("DB_USER");
        if (envUser != null && !envUser.isBlank()) {
            return envUser.trim();
        }
        return get("db.user", "root");
    }

    public static String getDbPassword() {
        String password = System.getenv("DB_PASSWORD");
        if (password == null) {
            throw new IllegalStateException(
                    "Environment variable DB_PASSWORD must be set before connecting to MySQL.");
        }
        return password;
    }

    public static int getPortalPort() {
        String envPort = System.getenv("PORTAL_PORT");
        if (envPort != null && !envPort.isBlank()) {
            return Integer.parseInt(envPort.trim());
        }
        return Integer.parseInt(get("portal.port", "8085"));
    }

    public static String getBaseUrl() {
        String host = get("portal.host", "localhost");
        return "http://" + host + ":" + getPortalPort();
    }

    public static String getBrowser() {
        return get("browser", "chrome").toLowerCase();
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(get("headless", "true"));
    }

    public static int getExplicitWaitSeconds() {
        return Integer.parseInt(get("explicit.wait.seconds", "15"));
    }

    public static Path getDownloadDir() {
        return Paths.get(get("download.dir", "target/downloads")).toAbsolutePath().normalize();
    }

    public static String getGeminiApiKey() {
        String key = System.getenv("GEMINI_API_KEY");
        return key == null ? "" : key.trim();
    }

    public static String getGeminiModel() {
        String envModel = System.getenv("GEMINI_MODEL");
        if (envModel != null && !envModel.isBlank()) {
            return envModel.trim();
        }
        return get("gemini.model", "gemini-3.8-flash");
    }
}
