package com.banking.qa.pages;

import com.banking.qa.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for /create-account onboarding form.
 */
public class CreateAccountPage extends BasePage {

    private static final By FULL_NAME = By.cssSelector("[data-testid='create-full-name']");
    private static final By EMAIL = By.cssSelector("[data-testid='create-email']");
    private static final By PHONE = By.cssSelector("[data-testid='create-phone']");
    private static final By CITY = By.cssSelector("[data-testid='create-city']");
    private static final By TYPE = By.cssSelector("[data-testid='create-account-type']");
    private static final By DEPOSIT = By.cssSelector("[data-testid='create-initial-deposit']");
    private static final By DAILY_LIMIT = By.cssSelector("[data-testid='create-daily-limit']");
    private static final By SUBMIT = By.cssSelector("[data-testid='create-account-submit']");
    private static final By SUCCESS_BANNER = By.cssSelector("[data-testid='create-account-success']");
    private static final By ERROR_BANNER = By.cssSelector("[data-testid='create-account-error']");

    public CreateAccountPage(WebDriver driver) {
        super(driver);
    }

    public CreateAccountPage waitLoaded() {
        waitVisible(FULL_NAME);
        return this;
    }

    public CreateAccountPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/create-account");
        return waitLoaded();
    }

    public CreateAccountPage fillAndSubmit(String fullName, String email, String phone, String city,
                                           String accountType, String initialDeposit, String dailyLimit) {
        waitLoaded();
        type(FULL_NAME, fullName);
        type(EMAIL, email);
        type(PHONE, phone);
        type(CITY, city);
        selectByValue(TYPE, accountType);
        type(DEPOSIT, initialDeposit);
        type(DAILY_LIMIT, dailyLimit);
        click(SUBMIT);
        wait.until(d -> isPresent(SUCCESS_BANNER) || isPresent(ERROR_BANNER));
        return this;
    }

    public String getSuccessMessage() {
        return textOf(SUCCESS_BANNER);
    }

    public String getErrorMessage() {
        return textOf(ERROR_BANNER);
    }
}
