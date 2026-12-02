package com.banking.qa.tests;

import com.banking.qa.pages.AccountsPage;
import com.banking.qa.pages.CreateAccountPage;
import com.banking.qa.pages.LoginPage;
import com.banking.qa.utils.DatabaseHelper;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Feature("Customer Onboarding & Account Creation")
public class AccountCreationTest extends BaseTest {

    @Test(groups = {"smoke", "accounts"}, description = "Create new SAVINGS account via UI and verify MySQL INNER JOIN & GROUP BY")
    @Severity(SeverityLevel.CRITICAL)
    public void testCreateAccountAndVerifyDatabase() {
        String uniqueEmail = "kavya." + UUID.randomUUID().toString().substring(0, 6) + "@neobank.test";

        CreateAccountPage createPage = new LoginPage(driver())
                .open()
                .loginAs("admin@neobank.test", "Bank@123")
                .goToCreateAccount();

        createPage.fillAndSubmit("Kavya Reddy", uniqueEmail, "+1-415-555-0188",
                "Hyderabad", "SAVINGS", "12500.00", "30000.00");

        String success = createPage.getSuccessMessage();
        Assert.assertTrue(success.contains("created successfully"), "Expected account creation confirmation: " + success);

        Map<String, String> dbRecord = DatabaseHelper.getCustomerAccountByEmail(uniqueEmail);
        Assert.assertFalse(dbRecord.isEmpty(), "Created customer and account must exist in MySQL");
        Assert.assertEquals(dbRecord.get("full_name"), "Kavya Reddy");
        Assert.assertEquals(dbRecord.get("account_type"), "SAVINGS");
        Assert.assertEquals(dbRecord.get("balance"), "12500.00");
        Assert.assertEquals(dbRecord.get("status"), "ACTIVE");

        Map<String, BigDecimal> liquidityByType = DatabaseHelper.getLiquidityByAccountType();
        Assert.assertTrue(liquidityByType.get("SAVINGS").compareTo(new BigDecimal("12500.00")) >= 0);

        AccountsPage accountsPage = new AccountsPage(driver()).open().search(uniqueEmail, "ACTIVE");
        Assert.assertTrue(accountsPage.hasAccountRow(dbRecord.get("account_number")));

        // Verify duplicate email rejection
        createPage.open().fillAndSubmit("Kavya Duplicate", uniqueEmail, "+1-415-555-0189",
                "Hyderabad", "CURRENT", "1000.00", "10000.00");
        Assert.assertTrue(createPage.getErrorMessage().contains("already exists"));
    }

    @Test(groups = {"accounts"}, description = "Reject negative initial deposit during onboarding")
    @Severity(SeverityLevel.NORMAL)
    public void testNegativeOpeningDepositRejected() {
        String uniqueEmail = "neg." + UUID.randomUUID().toString().substring(0, 6) + "@neobank.test";

        CreateAccountPage createPage = new LoginPage(driver())
                .open()
                .loginAs("admin@neobank.test", "Bank@123")
                .goToCreateAccount()
                .fillAndSubmit("Negative Deposit User", uniqueEmail, "+1-415-555-0190",
                        "Delhi", "SAVINGS", "-500.00", "20000.00");

        Assert.assertTrue(createPage.getErrorMessage().contains("cannot be negative"));
        Assert.assertTrue(DatabaseHelper.getCustomerAccountByEmail(uniqueEmail).isEmpty());
    }
}
