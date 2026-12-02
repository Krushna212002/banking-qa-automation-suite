package com.banking.qa.tests;

import com.banking.qa.pages.BeneficiariesPage;
import com.banking.qa.pages.LoginPage;
import com.banking.qa.pages.TransactionsPage;
import com.banking.qa.pages.TransferPage;
import com.banking.qa.utils.DatabaseHelper;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@Feature("Beneficiaries & CSV Statement Export")
public class BeneficiaryAndStatementTest extends BaseTest {

    @Test(groups = {"smoke", "statements"},
            description = "Add beneficiary -> Transfer -> Filter -> Download neobank-statement.csv -> Verify exact match vs MySQL")
    @Severity(SeverityLevel.CRITICAL)
    public void testBeneficiaryTransferAndCsvStatementMatch() throws IOException {
        String benAccount = "ACC1010";
        String transferAmt = "175.50";

        // 1. Customer adds a new beneficiary
        BeneficiariesPage benPage = new LoginPage(driver())
                .open()
                .loginAs("atharva.kulkarni@neobank.test", "Customer@123")
                .goToBeneficiaries()
                .addBeneficiary("Kalyani Oak", benAccount, "HDFC Bank", "HDFC0000148", "Kalyani Mumbai Payee");

        Assert.assertTrue(benPage.hasBeneficiaryForAccount(benAccount),
                "Newly added beneficiary must appear in beneficiaries table");

        // 2. Customer executes transfer using quick beneficiary selector
        TransferPage transferPage = benPage.goToTransfer()
                .submitTransferUsingBeneficiary("ACC1001", benAccount, transferAmt, "Beneficiary statement E2E");
        Assert.assertTrue(transferPage.getSuccessMessage().contains("completed"));

        // 3. Filter transactions and download CSV statement
        TransactionsPage txPage = transferPage.goToTransactions()
                .filter("", "ACC1001", "TRANSFER");

        Path csvPath = txPage.downloadCsvStatement();
        List<String> lines = Files.readAllLines(csvPath);
        Assert.assertTrue(lines.size() > 1, "Downloaded CSV must contain header and at least one transaction row");
        Assert.assertEquals(lines.get(0),
                "Reference,Type,FromAccount,ToAccount,Amount (INR),Status,Description,InitiatedBy,CreatedAt");

        // 4. Compare every row in CSV against MySQL filtered transactions
        List<Map<String, String>> dbRows = DatabaseHelper.getTransactionsForAccountAndType("ACC1001", "TRANSFER");
        Assert.assertEquals(lines.size() - 1, dbRows.size(),
                "CSV row count must match MySQL filtered TRANSFER rows for ACC1001");

        for (int i = 0; i < dbRows.size(); i++) {
            String[] cols = lines.get(i + 1).split(",", -1);
            Map<String, String> db = dbRows.get(i);
            Assert.assertEquals(cols[0], db.get("reference"), "CSV Reference mismatch");
            Assert.assertEquals(cols[1], db.get("type"), "CSV Type mismatch");
            Assert.assertEquals(cols[2], db.get("from"), "CSV FromAccount mismatch");
            Assert.assertEquals(cols[3], db.get("to"), "CSV ToAccount mismatch");
            Assert.assertEquals(cols[4], db.get("amount"), "CSV Amount mismatch");
            Assert.assertEquals(cols[5], db.get("status"), "CSV Status mismatch");
        }
    }
}
