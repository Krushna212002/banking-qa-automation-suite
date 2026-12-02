package com.banking.qa.tests;

import com.banking.qa.base.BaseTest;
import com.banking.qa.pages.DashboardPage;
import com.banking.qa.pages.LoginPage;
import com.banking.qa.pages.TransferPage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Security & Authentication")
@Feature("Session Cookie Auth & Route Protection")
public class LoginSecurityTest extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "Verify valid corporate admin login lands on Dashboard")
    @Story("Valid Login")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Logs in with valid demo credentials and verifies KPI cards & seeded accounts are loaded.")
    public void testValidLogin() {
        DashboardPage dashboard = new LoginPage(getDriver())
                .open()
                .loginAs("admin@neobank.test", "Bank@123");

        Assert.assertTrue(dashboard.isLoaded(), "Dashboard should be loaded after valid login.");
        Assert.assertTrue(dashboard.getTotalAccountsKpi() >= 5, "At least 5 seeded accounts should be present.");
        Assert.assertTrue(dashboard.isAccountVisible("ACC1001"), "Seeded account ACC1001 should appear on Dashboard.");
    }

    @Test(groups = {"regression", "negative"}, description = "Verify invalid password is rejected with clear UI error")
    @Story("Invalid Credentials Rejection")
    @Severity(SeverityLevel.CRITICAL)
    public void testInvalidPasswordRejected() {
        LoginPage loginPage = new LoginPage(getDriver())
                .open()
                .loginExpectingError("admin@neobank.test", "WrongPass@999");

        Assert.assertTrue(loginPage.isAtLoginPage(), "User should remain on /login after invalid credentials.");
        Assert.assertTrue(loginPage.getErrorMessage().contains("Invalid email or password"),
                "Expected clear invalid credentials error message.");
    }

    @Test(groups = {"regression", "negative"}, description = "Verify unauthenticated access to protected routes redirects to /login")
    @Story("Protected Route Guard")
    @Severity(SeverityLevel.CRITICAL)
    public void testUnauthenticatedRedirectToLogin() {
        DashboardPage dashboard = new DashboardPage(getDriver()).open();
        Assert.assertTrue(dashboard.getCurrentUrl().contains("/login"),
                "Unauthenticated /dashboard request should redirect to /login.");

        TransferPage transfer = new TransferPage(getDriver()).open();
        Assert.assertTrue(transfer.getCurrentUrl().contains("/login"),
                "Unauthenticated /transfer request should redirect to /login.");
    }

    @Test(groups = {"smoke", "regression"}, description = "Verify logout invalidates session cookie and blocks protected routes")
    @Story("Logout Session Invalidation")
    @Severity(SeverityLevel.CRITICAL)
    public void testLogoutInvalidatesSession() {
        DashboardPage dashboard = new LoginPage(getDriver())
                .open()
                .loginAs("admin@neobank.test", "Bank@123");
        Assert.assertTrue(dashboard.isLoaded(), "Dashboard should be loaded before logout.");

        LoginPage loginAfterLogout = dashboard.logout();
        Assert.assertTrue(loginAfterLogout.isAtLoginPage(), "Logout should redirect to /login.");

        new DashboardPage(getDriver()).open();
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/login"),
                "Accessing /dashboard after logout must redirect back to /login.");
    }
}
