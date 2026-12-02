package com.banking.qa.base;

import com.banking.qa.app.BankingPortalServer;
import com.banking.qa.app.DatabaseInitializer;
import com.banking.qa.utils.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

/**
 * Base TestNG lifecycle manager: boots embedded portal & resets MySQL once per suite,
 * and manages isolated ThreadLocal WebDriver instances per test method.
 */
public abstract class BaseTest {

    protected final Logger log = LogManager.getLogger(getClass());
    private static BankingPortalServer portalServer;
    private static volatile boolean suiteReady = false;
    private static final Object SUITE_LOCK = new Object();

    @BeforeSuite(alwaysRun = true)
    public void suiteSetUp() {
        synchronized (SUITE_LOCK) {
            log.info("=== Starting Banking QA Automation Suite ===");
            DatabaseInitializer.resetAndSeedData();
            if (portalServer == null) {
                int port = ConfigReader.getAppPort();
                portalServer = new BankingPortalServer(port);
                portalServer.start();
            }
            suiteReady = true;
            log.info("Suite environment ready at {}", ConfigReader.getAppBaseUrl());
        }
    }

    @BeforeMethod(alwaysRun = true)
    public void methodSetUp() {
        if (!suiteReady) {
            throw new org.testng.SkipException("Suite initialization did not complete; skipping browser launch.");
        }
        DriverFactory.initDriver();
        WebDriver driver = DriverFactory.getDriver();
        String loginUrl = ConfigReader.getAppBaseUrl() + "/login";
        driver.get(loginUrl);
        log.info("Opened {} on thread {}", loginUrl, Thread.currentThread().getName());
    }

    @AfterMethod(alwaysRun = true)
    public void methodTearDown() {
        DriverFactory.quitDriver();
    }

    @AfterSuite(alwaysRun = true)
    public void suiteTearDown() {
        synchronized (SUITE_LOCK) {
            suiteReady = false;
            if (portalServer != null) {
                portalServer.stop();
                portalServer = null;
            }
            log.info("=== Banking QA Automation Suite Completed ===");
        }
    }

    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }
}
