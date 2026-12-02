package com.banking.qa.pages;

import com.banking.qa.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Page Object for /transactions ledger filtering and CSV statement downloads.
 */
public class TransactionsPage extends BasePage {

    private static final By SEARCH_INPUT = By.cssSelector("[data-testid='tx-search-input']");
    private static final By ACCOUNT_FILTER = By.cssSelector("[data-testid='tx-account-filter']");
    private static final By TYPE_FILTER = By.cssSelector("[data-testid='tx-type-filter']");
    private static final By FILTER_BTN = By.cssSelector("[data-testid='tx-filter-submit']");
    private static final By EXPORT_CSV_BTN = By.cssSelector("[data-testid='export-csv-btn']");
    private static final By TABLE = By.cssSelector("[data-testid='transactions-table']");

    public TransactionsPage(WebDriver driver) {
        super(driver);
    }

    public TransactionsPage waitLoaded() {
        waitVisible(TABLE);
        return this;
    }

    public TransactionsPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/transactions");
        return waitLoaded();
    }

    public TransactionsPage filter(String query, String accountNumber, String txType) {
        type(SEARCH_INPUT, query == null ? "" : query);
        type(ACCOUNT_FILTER, accountNumber == null ? "" : accountNumber);
        selectByValue(TYPE_FILTER, txType == null ? "ALL" : txType);
        click(FILTER_BTN);
        waitVisible(TABLE);
        return this;
    }

    public Path downloadCsvStatement() {
        Path csvPath = ConfigManager.getDownloadDir().resolve("neobank-statement.csv");
        try {
            Files.createDirectories(csvPath.getParent());
            Files.deleteIfExists(csvPath);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to prepare download path: " + csvPath, e);
        }

        click(EXPORT_CSV_BTN);
        wait.until(d -> {
            try {
                return Files.exists(csvPath) && Files.size(csvPath) > 0;
            } catch (IOException e) {
                return false;
            }
        });
        return csvPath;
    }

    public String getTableText() {
        return textOf(TABLE);
    }
}
