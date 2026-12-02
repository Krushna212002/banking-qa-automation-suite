package com.banking.qa.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Fluent Page Object for /transactions ledger page.
 */
public class TransactionsPage extends BasePage {

    private static final By TRANSACTIONS_HEADING = By.cssSelector("[data-testid='transactions-heading']");
    private static final By FILTER_ACCOUNT_INPUT = By.cssSelector("[data-testid='filter-account-input']");
    private static final By FILTER_STATUS_SELECT = By.cssSelector("[data-testid='filter-status-select']");
    private static final By FILTER_SEARCH_INPUT = By.cssSelector("[data-testid='filter-search-input']");
    private static final By FILTER_SUBMIT = By.cssSelector("[data-testid='filter-submit']");
    private static final By NAV_DASHBOARD = By.cssSelector("[data-testid='nav-dashboard']");

    public TransactionsPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        return getCurrentUrl().contains("/transactions") && isDisplayed(TRANSACTIONS_HEADING);
    }

    @Step("Filter ledger by account='{account}', status='{status}', search='{search}'")
    public TransactionsPage filterTransactions(String account, String status, String search) {
        type(FILTER_ACCOUNT_INPUT, account);
        selectByValue(FILTER_STATUS_SELECT, status);
        type(FILTER_SEARCH_INPUT, search);
        click(FILTER_SUBMIT);
        return this;
    }

    @Step("Verify transaction reference '{referenceId}' is displayed in ledger")
    public boolean isTransactionPresent(String referenceId) {
        By row = By.cssSelector("[data-testid='tx-row-" + referenceId + "']");
        return isDisplayed(row);
    }

    public String getTransactionStatus(String referenceId) {
        By statusBadge = By.cssSelector("[data-testid='tx-status-" + referenceId + "']");
        return getText(statusBadge);
    }

    public String getTransactionAmount(String referenceId) {
        By amountCell = By.cssSelector("[data-testid='tx-amount-" + referenceId + "']");
        return getText(amountCell);
    }

    @Step("Return to Dashboard from Transactions page")
    public DashboardPage goToDashboard() {
        click(NAV_DASHBOARD);
        waitForUrlContains("/dashboard");
        return new DashboardPage(driver);
    }
}
