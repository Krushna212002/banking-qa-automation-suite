package com.banking.qa.pages;

import com.banking.qa.utils.ConfigReader;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Fluent Page Object for /dashboard.
 */
public class DashboardPage extends BasePage {

    private static final By DASHBOARD_HEADING = By.cssSelector("[data-testid='dashboard-heading']");
    private static final By KPI_TOTAL_ACCOUNTS = By.cssSelector("[data-testid='kpi-total-accounts']");
    private static final By KPI_ACTIVE_ACCOUNTS = By.cssSelector("[data-testid='kpi-active-accounts']");
    private static final By KPI_TOTAL_LIQUIDITY = By.cssSelector("[data-testid='kpi-total-liquidity']");
    private static final By NAV_CREATE_ACCOUNT = By.cssSelector("[data-testid='nav-create-account']");
    private static final By NAV_TRANSFER = By.cssSelector("[data-testid='nav-transfer']");
    private static final By NAV_TRANSACTIONS = By.cssSelector("[data-testid='nav-transactions']");
    private static final By NAV_LOGOUT = By.cssSelector("[data-testid='nav-logout']");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    @Step("Navigate directly to Dashboard")
    public DashboardPage open() {
        driver.get(ConfigReader.getAppBaseUrl() + "/dashboard");
        return this;
    }

    public boolean isLoaded() {
        return getCurrentUrl().contains("/dashboard") && isDisplayed(DASHBOARD_HEADING);
    }

    public int getTotalAccountsKpi() {
        return Integer.parseInt(getText(KPI_TOTAL_ACCOUNTS));
    }

    public int getActiveAccountsKpi() {
        return Integer.parseInt(getText(KPI_ACTIVE_ACCOUNTS));
    }

    public String getTotalLiquidityKpi() {
        return getText(KPI_TOTAL_LIQUIDITY);
    }

    @Step("Read balance for account '{accountNumber}' from Dashboard table")
    public String getAccountBalance(String accountNumber) {
        By balanceCell = By.xpath(
                "//tr[@data-testid='account-row-" + accountNumber + "']//td[@data-testid='account-balance-" + accountNumber + "']");
        return getText(balanceCell);
    }

    @Step("Check if account '{accountNumber}' is visible on Dashboard")
    public boolean isAccountVisible(String accountNumber) {
        By row = By.cssSelector("[data-testid='account-row-" + accountNumber + "']");
        return isDisplayed(row);
    }

    @Step("Navigate to Create Account page")
    public CreateAccountPage goToCreateAccount() {
        click(NAV_CREATE_ACCOUNT);
        waitForUrlContains("/create-account");
        return new CreateAccountPage(driver);
    }

    @Step("Navigate to Transfer Funds page")
    public TransferPage goToTransfer() {
        click(NAV_TRANSFER);
        waitForUrlContains("/transfer");
        return new TransferPage(driver);
    }

    @Step("Navigate to Transactions Ledger page")
    public TransactionsPage goToTransactions() {
        click(NAV_TRANSACTIONS);
        waitForUrlContains("/transactions");
        return new TransactionsPage(driver);
    }

    @Step("Logout from NeoBank Portal")
    public LoginPage logout() {
        click(NAV_LOGOUT);
        waitForUrlContains("/login");
        return new LoginPage(driver);
    }
}
