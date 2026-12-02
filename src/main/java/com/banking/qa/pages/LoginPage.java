package com.banking.qa.pages;

import com.banking.qa.utils.ConfigReader;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Fluent Page Object for /login.
 */
public class LoginPage extends BasePage {

    private static final By LOGIN_HEADING = By.cssSelector("[data-testid='login-heading']");
    private static final By EMAIL_INPUT = By.cssSelector("[data-testid='email-input']");
    private static final By PASSWORD_INPUT = By.cssSelector("[data-testid='password-input']");
    private static final By LOGIN_BUTTON = By.cssSelector("[data-testid='login-button']");
    private static final By ERROR_MESSAGE = By.cssSelector("[data-testid='error-message']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Open Login Page")
    public LoginPage open() {
        driver.get(ConfigReader.getAppBaseUrl() + "/login");
        waitForVisible(LOGIN_HEADING);
        return this;
    }

    @Step("Enter email '{email}'")
    public LoginPage enterEmail(String email) {
        type(EMAIL_INPUT, email);
        return this;
    }

    @Step("Enter password")
    public LoginPage enterPassword(String password) {
        type(PASSWORD_INPUT, password);
        return this;
    }

    @Step("Login with valid credentials for '{email}'")
    public DashboardPage loginAs(String email, String password) {
        enterEmail(email);
        enterPassword(password);
        click(LOGIN_BUTTON);
        waitForUrlContains("/dashboard");
        return new DashboardPage(driver);
    }

    @Step("Attempt login expecting failure for '{email}'")
    public LoginPage loginExpectingError(String email, String password) {
        enterEmail(email);
        enterPassword(password);
        click(LOGIN_BUTTON);
        waitForVisible(ERROR_MESSAGE);
        return this;
    }

    @Step("Verify Login Page is displayed")
    public boolean isAtLoginPage() {
        return getCurrentUrl().contains("/login") && isDisplayed(LOGIN_HEADING);
    }

    public String getErrorMessage() {
        return getText(ERROR_MESSAGE);
    }
}
