package com.banking.qa.pages;

import com.banking.qa.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for /audit-logs (Admin-only) and RBAC 403 verification.
 */
public class AuditLogsPage extends BasePage {

    private static final By TABLE = By.cssSelector("[data-testid='audit-logs-table']");
    private static final By ACCESS_DENIED_BANNER = By.cssSelector("[data-testid='access-denied-banner']");
    private static final By SEARCH_INPUT = By.cssSelector("[data-testid='audit-search-input']");
    private static final By ACTION_FILTER = By.cssSelector("[data-testid='audit-action-filter']");
    private static final By FILTER_BTN = By.cssSelector("[data-testid='audit-filter-submit']");

    public AuditLogsPage(WebDriver driver) {
        super(driver);
    }

    public AuditLogsPage openDirect() {
        driver.get(ConfigManager.getBaseUrl() + "/audit-logs");
        return this;
    }

    public boolean isAccessDeniedDisplayed() {
        return waitVisible(ACCESS_DENIED_BANNER).isDisplayed();
    }

    public String getAccessDeniedText() {
        return textOf(ACCESS_DENIED_BANNER);
    }

    public AuditLogsPage filter(String query, String action) {
        waitVisible(TABLE);
        type(SEARCH_INPUT, query == null ? "" : query);
        selectByValue(ACTION_FILTER, action == null ? "ALL" : action);
        click(FILTER_BTN);
        waitVisible(TABLE);
        return this;
    }

    public String getAuditTableText() {
        return textOf(TABLE);
    }
}
