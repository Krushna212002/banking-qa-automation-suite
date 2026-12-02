package com.banking.qa.tests;

import com.banking.qa.config.ConfigManager;
import com.banking.qa.pages.DashboardPage;
import com.banking.qa.pages.LoginPage;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.Test;

@Feature("Authentication & Session Security")
public class LoginSecurityTest extends BaseTest {

    @Test(groups = {"smoke", "security"}, description = "Verify Admin login with one-click demo fill and dashboard charts")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Fills Admin demo credentials via UI button, authenticates, verifies ADMIN badge and SVG/Canvas charts.")
    public void testAdminLoginWithDemoFill() {
        LoginPage loginPage = new LoginPage(driver()).open();
        loginPage.clickDemoAdminFill();
        Assert.assertEquals(loginPage.getEmailInputValue(), "admin@neobank.test");

        DashboardPage dashboard = loginPage.submitPrefilledLogin();
        Assert.assertEquals(dashboard.getRoleBadge(), "ADMIN");
        Assert.assertTrue(dashboard.getHeaderText().contains("Omkar Pendharkar"));
        Assert.assertTrue(dashboard.getTotalLiquidity().startsWith("₹"), "Dashboard liquidity KPI must render in INR (₹)");
        Assert.assertTrue(dashboard.areChartsRendered(), "Dashboard liquidity and cashflow charts should be visible");
    }

    @Test(groups = {"smoke", "security"}, description = "Verify Customer demo fill, login and logout session invalidation")
    @Severity(SeverityLevel.CRITICAL)
    public void testCustomerLoginAndLogout() {
        LoginPage loginPage = new LoginPage(driver()).open();
        loginPage.clickDemoCustomerFill();
        Assert.assertEquals(loginPage.getEmailInputValue(), "atharva.kulkarni@neobank.test");

        DashboardPage dashboard = loginPage.submitPrefilledLogin();

        Assert.assertEquals(dashboard.getRoleBadge(), "CUSTOMER");
        Assert.assertTrue(dashboard.getHeading().contains("Personal Wealth"));
        Assert.assertTrue(dashboard.getTotalLiquidity().startsWith("₹"));

        dashboard.logout();
        driver().get(ConfigManager.getBaseUrl() + "/dashboard");
        Assert.assertTrue(driver().getCurrentUrl().contains("/login"),
                "Unauthenticated access after logout must redirect to /login");
    }

    @Test(groups = {"security"}, description = "Verify invalid credentials display error banner and deny access")
    @Severity(SeverityLevel.NORMAL)
    public void testInvalidCredentialsRejected() {
        LoginPage loginPage = new LoginPage(driver())
                .open()
                .loginExpectingError("admin@neobank.test", "WrongPass!999");

        Assert.assertTrue(loginPage.getErrorMessage().contains("Invalid email or password"));
        Assert.assertTrue(driver().getCurrentUrl().contains("/login"));
    }
}
