package com.banking.qa.pages;

import com.banking.qa.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object for /login split-screen authentication page.
 */
public class LoginPage extends BasePage {

    private static final By EMAIL_INPUT = By.cssSelector("[data-testid='email-input']");
    private static final By PASSWORD_INPUT = By.cssSelector("[data-testid='password-input']");
    private static final By SUBMIT_BTN = By.cssSelector("[data-testid='login-submit']");
    private static final By ERROR_BANNER = By.cssSelector("[data-testid='login-error']");
    private static final By DEMO_ADMIN_BTN = By.cssSelector("[data-testid='demo-admin-btn']");
    private static final By DEMO_CUSTOMER_BTN = By.cssSelector("[data-testid='demo-customer-btn']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/login");
        waitVisible(EMAIL_INPUT);
        return this;
    }

    public DashboardPage loginAs(String email, String password) {
        type(EMAIL_INPUT, email);
        type(PASSWORD_INPUT, password);
        click(SUBMIT_BTN);
        wait.until(ExpectedConditions.urlContains("/dashboard"));
        return new DashboardPage(driver);
    }

    public LoginPage loginExpectingError(String email, String password) {
        type(EMAIL_INPUT, email);
        type(PASSWORD_INPUT, password);
        click(SUBMIT_BTN);
        waitVisible(ERROR_BANNER);
        return this;
    }

    public LoginPage clickDemoAdminFill() {
        click(DEMO_ADMIN_BTN);
        return this;
    }

    public LoginPage clickDemoCustomerFill() {
        click(DEMO_CUSTOMER_BTN);
        return this;
    }

    public DashboardPage submitPrefilledLogin() {
        click(SUBMIT_BTN);
        wait.until(ExpectedConditions.urlContains("/dashboard"));
        return new DashboardPage(driver);
    }

    public String getErrorMessage() {
        return textOf(ERROR_BANNER);
    }

    public String getEmailInputValue() {
        return waitVisible(EMAIL_INPUT).getAttribute("value");
    }
}
