package com.banking.qa.pages;

import java.math.BigDecimal;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for /dashboard executive & customer overview page.
 */
public class DashboardPage extends BasePage {

    private static final By HEADING = By.cssSelector("[data-testid='dashboard-heading']");
    private static final By KPI_LIQUIDITY = By.cssSelector("[data-testid='kpi-total-liquidity']");
    private static final By CASHFLOW_CHART = By.cssSelector("[data-testid='cashflow-chart']");
    private static final By LIQUIDITY_CHART = By.cssSelector("[data-testid='liquidity-chart']");

    public DashboardPage(WebDriver driver) {
        super(driver);
        waitVisible(HEADING);
    }

    public String getHeading() {
        return textOf(HEADING);
    }

    public String getTotalLiquidity() {
        return textOf(KPI_LIQUIDITY);
    }

    public BigDecimal getTotalLiquidityAmount() {
        return parseInrAmount(getTotalLiquidity());
    }

    public boolean areChartsRendered() {
        return waitVisible(CASHFLOW_CHART).isDisplayed() && waitVisible(LIQUIDITY_CHART).isDisplayed();
    }
}
