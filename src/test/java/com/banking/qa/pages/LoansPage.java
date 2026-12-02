package com.banking.qa.pages;

import com.banking.qa.config.ConfigManager;
import java.math.BigDecimal;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for /loans EMI calculator, application, and Admin underwriting actions.
 */
public class LoansPage extends BasePage {

    private static final By EMI_PRINCIPAL = By.cssSelector("[data-testid='emi-calc-principal']");
    private static final By EMI_RATE = By.cssSelector("[data-testid='emi-calc-rate']");
    private static final By EMI_TENURE = By.cssSelector("[data-testid='emi-calc-tenure']");
    private static final By EMI_RESULT = By.cssSelector("[data-testid='emi-calc-result']");

    private static final By LOAN_TYPE = By.cssSelector("[data-testid='loan-type-select']");
    private static final By TARGET_ACCOUNT = By.cssSelector("[data-testid='loan-target-account']");
    private static final By PRINCIPAL_INPUT = By.cssSelector("[data-testid='loan-principal-input']");
    private static final By RATE_INPUT = By.cssSelector("[data-testid='loan-rate-input']");
    private static final By TENURE_INPUT = By.cssSelector("[data-testid='loan-tenure-input']");
    private static final By PURPOSE_INPUT = By.cssSelector("[data-testid='loan-purpose-input']");
    private static final By APPLY_BTN = By.cssSelector("[data-testid='loan-apply-submit']");

    private static final By LOANS_TABLE = By.cssSelector("[data-testid='loans-table']");
    private static final By SUCCESS_BANNER = By.cssSelector("[data-testid='loan-success']");

    public LoansPage(WebDriver driver) {
        super(driver);
    }

    public LoansPage waitLoaded() {
        waitVisible(LOANS_TABLE);
        return this;
    }

    public LoansPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/loans");
        return waitLoaded();
    }

    public String calculateEmiInUi(String principal, String rate, String tenure) {
        type(EMI_PRINCIPAL, principal);
        type(EMI_RATE, rate);
        type(EMI_TENURE, tenure);
        return textOf(EMI_RESULT);
    }

    public BigDecimal calculateEmiAmountInUi(String principal, String rate, String tenure) {
        return parseInrAmount(calculateEmiInUi(principal, rate, tenure));
    }

    public LoansPage applyForLoan(String type, String targetAccount, String principal,
                                  String rate, String tenure, String purpose) {
        selectByValue(LOAN_TYPE, type);
        selectByValue(TARGET_ACCOUNT, targetAccount);
        type(PRINCIPAL_INPUT, principal);
        type(RATE_INPUT, rate);
        type(TENURE_INPUT, tenure);
        type(PURPOSE_INPUT, purpose);
        click(APPLY_BTN);
        waitVisible(SUCCESS_BANNER);
        return this;
    }

    public LoansPage approveLoan(String loanNumber) {
        click(By.cssSelector("[data-testid='loan-approve-btn-" + loanNumber + "']"));
        waitVisible(SUCCESS_BANNER);
        return this;
    }

    public LoansPage rejectLoan(String loanNumber) {
        click(By.cssSelector("[data-testid='loan-reject-btn-" + loanNumber + "']"));
        waitVisible(SUCCESS_BANNER);
        return this;
    }

    public String getLoanStatus(String loanNumber) {
        return textOf(By.cssSelector("[data-testid='loan-status-" + loanNumber + "']"));
    }

    public String getSuccessMessage() {
        return textOf(SUCCESS_BANNER);
    }
}
