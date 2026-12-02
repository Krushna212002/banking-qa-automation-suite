package com.banking.qa.pages;

import com.banking.qa.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.math.BigDecimal;
import java.time.Duration;

/**
 * Base fluent Page Object providing explicit WebDriverWait primitives (zero Thread.sleep)
 * and persistent sidebar navigation across all NeoBank modules.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigManager.getExplicitWaitSeconds()));
    }

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void type(By locator, String value) {
        WebElement el = waitVisible(locator);
        el.clear();
        el.sendKeys(value);
    }

    protected void click(By locator) {
        waitClickable(locator).click();
    }

    protected void selectByValue(By locator, String value) {
        WebElement el = waitVisible(locator);
        new Select(el).selectByValue(value);
    }

    protected String textOf(By locator) {
        return waitVisible(locator).getText().trim();
    }

    protected boolean isPresent(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    public String getRoleBadge() {
        return textOf(By.cssSelector("[data-testid='user-role-badge']"));
    }

    public String getHeaderText() {
        return textOf(By.cssSelector("[data-testid='top-header']"));
    }

    public String getToastMessage() {
        return textOf(By.cssSelector("[data-testid='toast-banner']"));
    }

    public static BigDecimal parseInrAmount(String formatted) {
        if (formatted == null || formatted.isBlank()) {
            throw new IllegalArgumentException("Cannot parse blank INR amount");
        }
        String cleaned = formatted.replace("₹", "")
                .replace("INR", "")
                .replace(",", "")
                .trim();
        return new BigDecimal(cleaned);
    }

    public LoginPage logout() {
        click(By.cssSelector("[data-testid='logout-btn']"));
        wait.until(ExpectedConditions.urlContains("/login"));
        return new LoginPage(driver);
    }

    public DashboardPage goToDashboard() {
        click(By.cssSelector("[data-testid='nav-dashboard']"));
        return new DashboardPage(driver);
    }

    public AccountsPage goToAccounts() {
        click(By.cssSelector("[data-testid='nav-accounts']"));
        return new AccountsPage(driver).waitLoaded();
    }

    public CreateAccountPage goToCreateAccount() {
        click(By.cssSelector("[data-testid='nav-create-account']"));
        return new CreateAccountPage(driver).waitLoaded();
    }

    public BeneficiariesPage goToBeneficiaries() {
        click(By.cssSelector("[data-testid='nav-beneficiaries']"));
        return new BeneficiariesPage(driver).waitLoaded();
    }

    public TransferPage goToTransfer() {
        click(By.cssSelector("[data-testid='nav-transfer']"));
        return new TransferPage(driver).waitLoaded();
    }

    public LoansPage goToLoans() {
        click(By.cssSelector("[data-testid='nav-loans']"));
        return new LoansPage(driver).waitLoaded();
    }

    public TransactionsPage goToTransactions() {
        click(By.cssSelector("[data-testid='nav-transactions']"));
        return new TransactionsPage(driver).waitLoaded();
    }

    public AuditLogsPage goToAuditLogs() {
        click(By.cssSelector("[data-testid='nav-audit-logs']"));
        return new AuditLogsPage(driver);
    }

    public ProfilePage goToProfile() {
        click(By.cssSelector("[data-testid='nav-profile']"));
        return new ProfilePage(driver).waitLoaded();
    }
}
