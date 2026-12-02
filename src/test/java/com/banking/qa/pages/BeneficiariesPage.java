package com.banking.qa.pages;

import com.banking.qa.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for /beneficiaries payee management.
 */
public class BeneficiariesPage extends BasePage {

    private static final By NAME = By.cssSelector("[data-testid='ben-name-input']");
    private static final By ACCOUNT = By.cssSelector("[data-testid='ben-account-input']");
    private static final By BANK = By.cssSelector("[data-testid='ben-bank-input']");
    private static final By ROUTING = By.cssSelector("[data-testid='ben-routing-input']");
    private static final By NICKNAME = By.cssSelector("[data-testid='ben-nickname-input']");
    private static final By ADD_BTN = By.cssSelector("[data-testid='ben-add-submit']");
    private static final By TABLE = By.cssSelector("[data-testid='beneficiaries-table']");

    public BeneficiariesPage(WebDriver driver) {
        super(driver);
    }

    public BeneficiariesPage waitLoaded() {
        waitVisible(TABLE);
        return this;
    }

    public BeneficiariesPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/beneficiaries");
        return waitLoaded();
    }

    public BeneficiariesPage addBeneficiary(String name, String accountNumber, String bankName,
                                            String routingCode, String nickname) {
        type(NAME, name);
        type(ACCOUNT, accountNumber);
        type(BANK, bankName);
        type(ROUTING, routingCode);
        type(NICKNAME, nickname);
        click(ADD_BTN);
        waitVisible(TABLE);
        return this;
    }

    public boolean hasBeneficiaryForAccount(String accountNumber) {
        return isPresent(By.cssSelector("[data-testid='ben-row-" + accountNumber + "']"));
    }
}
