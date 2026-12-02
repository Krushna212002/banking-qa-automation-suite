package com.banking.qa.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Fluent Page Object for /create-account.
 */
public class CreateAccountPage extends BasePage {

    private static final By FULL_NAME_INPUT = By.cssSelector("[data-testid='full-name-input']");
    private static final By EMAIL_INPUT = By.cssSelector("[data-testid='customer-email-input']");
    private static final By PHONE_INPUT = By.cssSelector("[data-testid='phone-input']");
    private static final By ACCOUNT_TYPE_SELECT = By.cssSelector("[data-testid='account-type-select']");
    private static final By INITIAL_DEPOSIT_INPUT = By.cssSelector("[data-testid='initial-deposit-input']");
    private static final By SUBMIT_BUTTON = By.cssSelector("[data-testid='create-account-submit']");
    private static final By SUCCESS_MESSAGE = By.cssSelector("[data-testid='success-message']");
    private static final By ERROR_MESSAGE = By.cssSelector("[data-testid='error-message']");
    private static final By NAV_DASHBOARD = By.cssSelector("[data-testid='nav-dashboard']");

    private static final Pattern ACCOUNT_NUM_PATTERN = Pattern.compile("(ACC\\d+)");

    public CreateAccountPage(WebDriver driver) {
        super(driver);
    }

    @Step("Submit Create Account form for '{fullName}' ({accountType}, deposit={initialDeposit})")
    public CreateAccountPage submitAccountForm(String fullName, String email, String phone,
                                               String accountType, String initialDeposit) {
        type(FULL_NAME_INPUT, fullName);
        type(EMAIL_INPUT, email);
        type(PHONE_INPUT, phone);
        selectByValue(ACCOUNT_TYPE_SELECT, accountType);
        type(INITIAL_DEPOSIT_INPUT, initialDeposit);
        click(SUBMIT_BUTTON);
        return this;
    }

    public String getSuccessMessage() {
        return getText(SUCCESS_MESSAGE);
    }

    public String getErrorMessage() {
        return getText(ERROR_MESSAGE);
    }

    public String extractCreatedAccountNumber() {
        String msg = getSuccessMessage();
        Matcher matcher = ACCOUNT_NUM_PATTERN.matcher(msg);
        if (matcher.find()) {
            return matcher.group(1);
        }
        throw new IllegalStateException("Could not parse created account number from message: " + msg);
    }

    @Step("Return to Dashboard from Create Account page")
    public DashboardPage goToDashboard() {
        click(NAV_DASHBOARD);
        waitForUrlContains("/dashboard");
        return new DashboardPage(driver);
    }
}
