package com.banking.qa.pages;

import com.banking.qa.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for /accounts directory, filtering, pagination, and Freeze/Unfreeze modal.
 */
public class AccountsPage extends BasePage {

    private static final By SEARCH_INPUT = By.cssSelector("[data-testid='accounts-search-input']");
    private static final By STATUS_FILTER = By.cssSelector("[data-testid='accounts-status-filter']");
    private static final By FILTER_BTN = By.cssSelector("[data-testid='accounts-filter-submit']");
    private static final By TABLE = By.cssSelector("[data-testid='accounts-table']");
    private static final By MODAL = By.cssSelector("[data-testid='confirm-status-modal']");
    private static final By REASON_INPUT = By.cssSelector("[data-testid='freeze-reason-input']");
    private static final By CONFIRM_BTN = By.cssSelector("[data-testid='confirm-status-submit']");

    public AccountsPage(WebDriver driver) {
        super(driver);
    }

    public AccountsPage waitLoaded() {
        waitVisible(TABLE);
        return this;
    }

    public AccountsPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/accounts");
        return waitLoaded();
    }

    public AccountsPage search(String query, String status) {
        waitVisible(SEARCH_INPUT);
        type(SEARCH_INPUT, query);
        selectByValue(STATUS_FILTER, status);
        click(FILTER_BTN);
        waitVisible(TABLE);
        return this;
    }

    public boolean hasAccountRow(String accountNumber) {
        waitVisible(TABLE);
        return isPresent(By.cssSelector("[data-testid='account-row-" + accountNumber + "']"));
    }

    public String getAccountStatus(String accountNumber) {
        return textOf(By.cssSelector("[data-testid='account-status-" + accountNumber + "']"));
    }

    public AccountsPage toggleAccountStatusWithModal(String accountNumber, String reason) {
        click(By.cssSelector("[data-testid='toggle-status-btn-" + accountNumber + "']"));
        waitVisible(MODAL);
        type(REASON_INPUT, reason);
        click(CONFIRM_BTN);
        waitVisible(By.cssSelector("[data-testid='toast-banner']"));
        waitVisible(TABLE);
        return this;
    }
}
