package com.banking.qa.framework;

import com.banking.qa.config.ConfigManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Thread-safe WebDriver factory supporting Chrome and Edge in headed or headless mode,
 * configured with deterministic download directory target/downloads.
 */
public final class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            driver = createDriver();
            DRIVER.set(driver);
        }
        return driver;
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                DRIVER.remove();
            }
        }
    }

    private static WebDriver createDriver() {
        Path downloadDir = ConfigManager.getDownloadDir();
        try {
            Files.createDirectories(downloadDir);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create download directory: " + downloadDir, e);
        }

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", downloadDir.toString());
        prefs.put("download.prompt_for_download", false);
        prefs.put("download.directory_upgrade", true);
        prefs.put("safebrowsing.enabled", true);

        String browser = ConfigManager.getBrowser();
        boolean headless = ConfigManager.isHeadless();

        WebDriver driver;
        if ("edge".equals(browser)) {
            EdgeOptions options = new EdgeOptions();
            options.setExperimentalOption("prefs", prefs);
            options.addArguments("--window-size=1440,960", "--no-sandbox", "--disable-dev-shm-usage");
            if (headless) {
                options.addArguments("--headless=new");
            }
            driver = new EdgeDriver(options);
        } else {
            ChromeOptions options = new ChromeOptions();
            options.setExperimentalOption("prefs", prefs);
            options.addArguments("--window-size=1440,960", "--no-sandbox", "--disable-dev-shm-usage", "--remote-allow-origins=*");
            if (headless) {
                options.addArguments("--headless=new");
            }
            driver = new ChromeDriver(options);
        }

        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        return driver;
    }
}
