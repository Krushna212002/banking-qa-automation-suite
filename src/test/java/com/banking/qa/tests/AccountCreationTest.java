package com.banking.qa.tests;

import com.banking.qa.base.BaseTest;
import com.banking.qa.pages.CreateAccountPage;
import com.banking.qa.pages.DashboardPage;
import com.banking.qa.pages.LoginPage;
import com.banking.qa.utils.DatabaseHelper;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.UUID;

@Epic("Customer Onboarding")
@Feature("Account Creation & MySQL Persistence")
public class AccountCreationTest extends BaseTest {

    @Test(groups = {"smoke", "regression", "e2e"},
          description = "Create a new SAVINGS account via UI and verify Dashboard + JDBC INNER JOIN persistence")
    @Story("Valid Account Creation")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Creates a customer & SAVINGS account with 12500.00 initial deposit and verifies Dashboard + MySQL INNER JOIN.")
    public void testCreateSavingsAccountAndVerifyDb() {
        String uniqueEmail = "meera." + UUID.randomUUID().toString().substring(0, 6) + "@neobank.test";

        CreateAccountPage createPage = new LoginPage(getDriver())
                .open()
                .loginAs("admin@neobank.test", "Bank@123")
                .goToCreateAccount()
                .submitAccountForm("Meera Krishnan", uniqueEmail, "+91-9810099111", "SAVINGS", "12500.00");

        String createdAccNum = createPage.extractCreatedAccountNumber();
        Assert.assertTrue(createPage.getSuccessMessage().contains("created successfully"),
                "Success banner should confirm account creation.");

        DashboardPage dashboard = createPage.goToDashboard();
        Assert.assertTrue(dashboard.isAccountVisible(createdAccNum),
                "Newly created account should appear on Dashboard.");
        Assert.assertEquals(dashboard.getAccountBalance(createdAccNum), "12500.00",
                "Dashboard balance should match initial deposit.");

        DatabaseHelper.JoinedAccountRecord dbRecord = DatabaseHelper.getJoinedCustomerAccountByEmail(uniqueEmail)
                .orElseThrow(() -> new AssertionError("Expected INNER JOIN record for " + uniqueEmail));

        Assert.assertEquals(dbRecord.accountNumber(), createdAccNum, "DB account number mismatch.");
        Assert.assertEquals(dbRecord.accountType(), "SAVINGS", "DB account type mismatch.");
        Assert.assertEquals(dbRecord.balance().compareTo(new BigDecimal("12500.00")), 0,
                "DB balance mismatch.");
        Assert.assertEquals(dbRecord.status(), "ACTIVE", "New account must default to ACTIVE.");
        Assert.assertEquals(dbRecord.latestTxAmount().compareTo(new BigDecimal("12500.00")), 0,
                "Opening deposit transaction amount mismatch.");
    }

    @Test(groups = {"regression", "negative"},
          description = "Reject duplicate customer email and verify zero duplicate DB records")
    @Story("Duplicate Customer Email Rejection")
    @Severity(SeverityLevel.NORMAL)
    public void testRejectDuplicateCustomerEmail() {
        String existingEmail = "aarav.sharma@neobank.test";
        int beforeCount = DatabaseHelper.countCustomersByEmail(existingEmail);

        CreateAccountPage createPage = new LoginPage(getDriver())
                .open()
                .loginAs("admin@neobank.test", "Bank@123")
                .goToCreateAccount()
                .submitAccountForm("Duplicate Aarav", existingEmail, "+91-9810011999", "CURRENT", "5000.00");

        Assert.assertTrue(createPage.getErrorMessage().contains("already exists"),
                "Duplicate email error should be rendered.");
        Assert.assertEquals(DatabaseHelper.countCustomersByEmail(existingEmail), beforeCount,
                "Customer row count must not change on duplicate email rejection.");
    }

    @Test(groups = {"regression", "negative"},
          description = "Reject negative initial deposit during account creation")
    @Story("Negative Deposit Validation")
    @Severity(SeverityLevel.NORMAL)
    public void testRejectNegativeInitialDeposit() {
        String uniqueEmail = "neg." + UUID.randomUUID().toString().substring(0, 6) + "@neobank.test";
        int beforeCustomers = DatabaseHelper.getRowCount("customers");

        CreateAccountPage createPage = new LoginPage(getDriver())
                .open()
                .loginAs("admin@neobank.test", "Bank@123")
                .goToCreateAccount()
                .submitAccountForm("Invalid Deposit User", uniqueEmail, "+91-9810088000", "SAVINGS", "-500.00");

        Assert.assertTrue(createPage.getErrorMessage().contains("cannot be negative"),
                "Negative deposit validation error should be rendered.");
        Assert.assertEquals(DatabaseHelper.countCustomersByEmail(uniqueEmail), 0,
                "Rejected customer must not be persisted in MySQL.");
        Assert.assertTrue(DatabaseHelper.getRowCount("customers") >= beforeCustomers);
    }
}
