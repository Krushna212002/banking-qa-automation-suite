package com.banking.qa.pages;

import com.banking.qa.utils.ConfigReader;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Fluent Page Object for /transfer.
 */
public class TransferPage extends BasePage {

    private static final By FROM_ACCOUNT_SELECT = By.cssSelector("[data-testid='from-account-select']");
    private static final By TO_ACCOUNT_SELECT = By.cssSelector("[data-testid='to-account-select']");
    private static final By AMOUNT_INPUT = By.cssSelector("[data-testid='amount-input']");
    private static final By SUBMIT_BUTTON = By.cssSelector("[data-testid='transfer-submit']");
    private static final By SUCCESS_MESSAGE = By.cssSelector("[data-testid='success-message']");
    private static final By ERROR_MESSAGE = By.cssSelector("[data-testid='error-message']");
    private static final By NAV_DASHBOARD = By.cssSelector("[data-testid='nav-dashboard']");
    private static final By NAV_TRANSACTIONS = By.cssSelector("[data-testid='nav-transactions']");

    private static final Pattern TXN_REF_PATTERN = Pattern.compile("(TXN-[A-Z0-9]+)");

    public TransferPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open Transfer Page directly")
    public TransferPage open() {
        driver.get(ConfigReader.getAppBaseUrl() + "/transfer");
        return this;
    }

    @Step("Execute fund transfer: {fromAccount} -> {toAccount} amount={amount}")
    public TransferPage submitTransfer(String fromAccount, String toAccount, String amount) {
        selectByValue(FROM_ACCOUNT_SELECT, fromAccount);
        selectByValue(TO_ACCOUNT_SELECT, toAccount);
        type(AMOUNT_INPUT, amount);
        click(SUBMIT_BUTTON);
        return this;
    }

    public String getSuccessMessage() {
        return getText(SUCCESS_MESSAGE);
    }

    public String getErrorMessage() {
        return getText(ERROR_MESSAGE);
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(ERROR_MESSAGE);
    }

    public String extractTransactionReference() {
        String msg = getSuccessMessage();
        Matcher matcher = TXN_REF_PATTERN.matcher(msg);
        if (matcher.find()) {
            return matcher.group(1);
        }
        throw new IllegalStateException("Could not parse transaction reference from message: " + msg);
    }

    @Step("Navigate to Dashboard from Transfer page")
    public DashboardPage goToDashboard() {
        click(NAV_DASHBOARD);
        waitForUrlContains("/dashboard");
        return new DashboardPage(driver);
    }

    @Step("Navigate to Transactions Ledger from Transfer page")
    public TransactionsPage goToTransactions() {
        click(NAV_TRANSACTIONS);
        waitForUrlContains("/transactions");
        return new TransactionsPage(driver);
    }
}
