package com.banking.qa.tests;

import com.banking.qa.db.DatabaseConnectionFactory;
import com.banking.qa.pages.LoginPage;
import com.banking.qa.pages.TransferPage;
import com.banking.qa.utils.GeminiTestDataGenerator;
import com.banking.qa.utils.GeminiTestDataGenerator.NegativeTransferCase;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Feature("Boundary Value & Negative Transfer Validation")
public class NegativeBoundaryTransferTest extends BaseTest {

    @DataProvider(name = "negativeTransferCases")
    public Object[][] negativeTransferCases() {
        List<NegativeTransferCase> cases = GeminiTestDataGenerator.generateNegativeTransferCases();
        Object[][] data = new Object[cases.size()][1];
        for (int i = 0; i < cases.size(); i++) {
            data[i][0] = cases.get(i);
        }
        return data;
    }

    @Test(dataProvider = "negativeTransferCases", groups = {"negative", "transfers"},
            description = "Verify AI-augmented & BVA negative transfer payloads are rejected without ledger mutation")
    @Severity(SeverityLevel.CRITICAL)
    public void testNegativeAndBoundaryTransfersRejected(NegativeTransferCase testCase) throws SQLException {
        String markerDesc = "BVA Reject: " + testCase.caseName();

        TransferPage transferPage = new LoginPage(driver())
                .open()
                .loginAs("admin@neobank.test", "Bank@123")
                .goToTransfer()
                .submitTransfer(testCase.fromAccount(), testCase.toAccount(), testCase.amount(), markerDesc);

        String error = transferPage.getErrorMessage();
        Assert.assertTrue(
                error.toLowerCase().contains(testCase.expectedErrorFragment().toLowerCase()),
                "Case [" + testCase.caseName() + "] expected error containing '"
                        + testCase.expectedErrorFragment() + "', got: " + error);

        try (Connection conn = DatabaseConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM transactions WHERE description = ?")) {
            ps.setString(1, markerDesc);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                Assert.assertEquals(rs.getInt(1), 0,
                        "Rejected transfer [" + testCase.caseName() + "] must never persist a transaction row");
            }
        }
    }
}
