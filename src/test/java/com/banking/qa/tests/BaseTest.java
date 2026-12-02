package com.banking.qa.tests;

import com.banking.qa.app.BankingPortalServer;
import com.banking.qa.config.ConfigManager;
import com.banking.qa.db.DatabaseInitializer;
import com.banking.qa.framework.DriverFactory;
import com.banking.qa.listeners.TestListener;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.*;

/**
 * Suite-level lifecycle manager starting the NeoBank portal and resetting MySQL seed state.
 */
@Listeners(TestListener.class)
public abstract class BaseTest {

    private static BankingPortalServer portalServer;

    @BeforeSuite(alwaysRun = true)
    public synchronized void startPortalAndSeedDatabase() {
        DatabaseInitializer.initialize();
        if (portalServer == null) {
            portalServer = new BankingPortalServer(ConfigManager.getPortalPort());
            portalServer.start();
        }
    }

    @AfterSuite(alwaysRun = true)
    public synchronized void stopPortal() {
        if (portalServer != null) {
            portalServer.stop();
            portalServer = null;
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownBrowser() {
        DriverFactory.quitDriver();
    }

    protected WebDriver driver() {
        return DriverFactory.getDriver();
    }
}
