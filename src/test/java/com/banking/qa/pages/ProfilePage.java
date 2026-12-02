package com.banking.qa.pages;

import com.banking.qa.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Page Object for /profile and 2FA / notification security settings.
 */
public class ProfilePage extends BasePage {

    private static final By FULL_NAME = By.cssSelector("[data-testid='profile-fullname-input']");
    private static final By PHONE = By.cssSelector("[data-testid='profile-phone-input']");
    private static final By CITY = By.cssSelector("[data-testid='profile-city-input']");
    private static final By TWO_FA = By.cssSelector("[data-testid='profile-2fa-toggle']");
    private static final By ALERTS = By.cssSelector("[data-testid='profile-alerts-toggle']");
    private static final By SAVE_BTN = By.cssSelector("[data-testid='profile-save-submit']");

    public ProfilePage(WebDriver driver) {
        super(driver);
    }

    public ProfilePage waitLoaded() {
        waitVisible(FULL_NAME);
        return this;
    }

    public ProfilePage open() {
        driver.get(ConfigManager.getBaseUrl() + "/profile");
        return waitLoaded();
    }

    public ProfilePage updatePreferences(String phone, String city, boolean enable2Fa, boolean enableAlerts) {
        type(PHONE, phone);
        type(CITY, city);
        setCheckbox(TWO_FA, enable2Fa);
        setCheckbox(ALERTS, enableAlerts);
        click(SAVE_BTN);
        return this;
    }

    private void setCheckbox(By locator, boolean checked) {
        WebElement el = waitClickable(locator);
        if (el.isSelected() != checked) {
            el.click();
        }
    }
}
