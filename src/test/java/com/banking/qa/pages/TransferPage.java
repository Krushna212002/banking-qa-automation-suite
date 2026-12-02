package com.banking.qa.pages;

import com.banking.qa.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for /transfer instant & scheduled transfers.
 */
public class TransferPage extends BasePage {

    private static final By FROM_ACCOUNT = By.cssSelector("[data-testid='transfer-from-account']");
    private static final By BENEFICIARY_PICKER = By.cssSelector("[data-testid='transfer-beneficiary-select']");
    private static final By TO_ACCOUNT = By.cssSelector("[data-testid='transfer-to-account']");
    private static final By AMOUNT = By.cssSelector("[data-testid='transfer-amount']");
    private static final By SCHEDULED_DATE = By.cssSelector("[data-testid='transfer-scheduled-date']");
    private static final By DESCRIPTION = By.cssSelector("[data-testid='transfer-description']");
    private static final By SUBMIT = By.cssSelector("[data-testid='transfer-submit']");
    private static final By SUCCESS_BANNER = By.cssSelector("[data-testid='transfer-success']");
    private static final By ERROR_BANNER = By.cssSelector("[data-testid='transfer-error']");

    public TransferPage(WebDriver driver) {
        super(driver);
    }

    public TransferPage waitLoaded() {
        waitVisible(FROM_ACCOUNT);
        return this;
    }

    public TransferPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/transfer");
        return waitLoaded();
    }

    public TransferPage selectBeneficiary(String accountNumber) {
        selectByValue(BENEFICIARY_PICKER, accountNumber);
        return this;
    }

    public TransferPage submitTransfer(String fromAcct, String toAcct, String amount, String description) {
        waitLoaded();
        selectByValue(FROM_ACCOUNT, fromAcct);
        type(TO_ACCOUNT, toAcct);
        type(AMOUNT, amount);
        type(DESCRIPTION, description);
        click(SUBMIT);
        wait.until(d -> isPresent(SUCCESS_BANNER) || isPresent(ERROR_BANNER));
        return this;
    }

    public TransferPage submitTransferUsingBeneficiary(String fromAcct, String benAcct, String amount, String description) {
        waitLoaded();
        selectByValue(FROM_ACCOUNT, fromAcct);
        selectByValue(BENEFICIARY_PICKER, benAcct);
        type(AMOUNT, amount);
        type(DESCRIPTION, description);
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
