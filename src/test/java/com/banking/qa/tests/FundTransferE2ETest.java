package com.banking.qa.tests;

import com.banking.qa.pages.LoginPage;
import com.banking.qa.pages.TransferPage;
import com.banking.qa.utils.DatabaseHelper;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.math.BigDecimal;

@Feature("Core Ledger Fund Transfers")
public class FundTransferE2ETest extends BaseTest {

    @Test(groups = {"smoke", "transfers"}, description = "Execute atomic fund transfer and verify debit/credit balances and audit trail in MySQL")
    @Severity(SeverityLevel.BLOCKER)
    public void testAtomicFundTransferE2E() {
        String fromAcct = "ACC1002";
        String toAcct = "ACC1006";
        BigDecimal transferAmount = new BigDecimal("350.25");

        BigDecimal beforeFrom = DatabaseHelper.getAccountBalance(fromAcct);
        BigDecimal beforeTo = DatabaseHelper.getAccountBalance(toAcct);

        TransferPage transferPage = new LoginPage(driver())
                .open()
                .loginAs("admin@neobank.test", "Bank@123")
                .goToTransfer()
                .submitTransfer(fromAcct, toAcct, transferAmount.toPlainString(), "E2E atomic wire settlement");

        String msg = transferPage.getSuccessMessage();
        Assert.assertTrue(msg.contains("completed") && msg.contains("₹"),
                "Expected INR transfer success message, got: " + msg);

        BigDecimal afterFrom = DatabaseHelper.getAccountBalance(fromAcct);
        BigDecimal afterTo = DatabaseHelper.getAccountBalance(toAcct);

        Assert.assertEquals(afterFrom, beforeFrom.subtract(transferAmount), "Source balance must decrease atomically");
        Assert.assertEquals(afterTo, beforeTo.add(transferAmount), "Target balance must increase atomically");
        Assert.assertTrue(DatabaseHelper.hasTransaction("TRANSFER", toAcct, transferAmount),
                "TRANSFER ledger entry must exist in MySQL");
    }
}
