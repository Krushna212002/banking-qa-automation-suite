package com.banking.qa.tests;

import com.banking.qa.base.BaseTest;
import com.banking.qa.pages.DashboardPage;
import com.banking.qa.pages.LoginPage;
import com.banking.qa.pages.TransactionsPage;
import com.banking.qa.pages.TransferPage;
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

@Epic("Core Money Movement")
@Feature("Atomic Fund Transfer E2E")
public class FundTransferE2ETest extends BaseTest {

    private static final String SOURCE_ACCOUNT = "ACC2001";
    private static final String DEST_ACCOUNT = "ACC2002";

    @Test(groups = {"smoke", "regression", "e2e"},
          description = "Execute valid atomic transfer via UI and verify Dashboard, Ledger, and MySQL GROUP BY totals")
    @Story("Inter-Account Atomic Transfer")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Transfers 2500.00 from ACC2001 to ACC2002, validates UI balances, Transactions ledger, and JDBC GROUP BY totals.")
    public void testValidAtomicFundTransferE2E() {
        BigDecimal transferAmount = new BigDecimal("2500.00");
        BigDecimal beforeSourceBalance = DatabaseHelper.getAccountBalance(SOURCE_ACCOUNT);
        BigDecimal beforeDestBalance = DatabaseHelper.getAccountBalance(DEST_ACCOUNT);
        BigDecimal beforeDebits = DatabaseHelper.getTotalDebitsByAccount(SOURCE_ACCOUNT).totalAmount();
        BigDecimal beforeCredits = DatabaseHelper.getTotalCreditsByAccount(DEST_ACCOUNT).totalAmount();

        TransferPage transferPage = new LoginPage(getDriver())
                .open()
                .loginAs("admin@neobank.test", "Bank@123")
                .goToTransfer()
                .submitTransfer(SOURCE_ACCOUNT, DEST_ACCOUNT, "2500.00");

        String refId = transferPage.extractTransactionReference();
        Assert.assertTrue(transferPage.getSuccessMessage().contains("Transfer successful"),
                "Transfer confirmation banner should display.");

        BigDecimal expectedSourceBalance = beforeSourceBalance.subtract(transferAmount);
        BigDecimal expectedDestBalance = beforeDestBalance.add(transferAmount);

        DashboardPage dashboard = transferPage.goToDashboard();
        Assert.assertEquals(new BigDecimal(dashboard.getAccountBalance(SOURCE_ACCOUNT)).compareTo(expectedSourceBalance), 0,
                "Dashboard sender balance mismatch.");
        Assert.assertEquals(new BigDecimal(dashboard.getAccountBalance(DEST_ACCOUNT)).compareTo(expectedDestBalance), 0,
                "Dashboard receiver balance mismatch.");

        TransactionsPage transactionsPage = dashboard.goToTransactions()
                .filterTransactions(SOURCE_ACCOUNT, "SUCCESS", refId);
        Assert.assertTrue(transactionsPage.isLoaded(), "Transactions page should load.");
        Assert.assertTrue(transactionsPage.isTransactionPresent(refId),
                "Reference " + refId + " should appear in filtered Transactions ledger.");
        Assert.assertEquals(transactionsPage.getTransactionStatus(refId), "SUCCESS");
        Assert.assertEquals(transactionsPage.getTransactionAmount(refId), "2500.00");

        // Database atomic & GROUP BY reconciliation
        Assert.assertEquals(DatabaseHelper.getAccountBalance(SOURCE_ACCOUNT).compareTo(expectedSourceBalance), 0,
                "MySQL atomic sender balance mismatch.");
        Assert.assertEquals(DatabaseHelper.getAccountBalance(DEST_ACCOUNT).compareTo(expectedDestBalance), 0,
                "MySQL atomic receiver balance mismatch.");

        BigDecimal afterDebits = DatabaseHelper.getTotalDebitsByAccount(SOURCE_ACCOUNT).totalAmount();
        BigDecimal afterCredits = DatabaseHelper.getTotalCreditsByAccount(DEST_ACCOUNT).totalAmount();
        Assert.assertEquals(afterDebits.compareTo(beforeDebits.add(transferAmount)), 0,
                "GROUP BY total debits mismatch for " + SOURCE_ACCOUNT);
        Assert.assertEquals(afterCredits.compareTo(beforeCredits.add(transferAmount)), 0,
                "GROUP BY total credits mismatch for " + DEST_ACCOUNT);
    }
}
