package com.banking.qa.tests;

import com.banking.qa.ai.GeminiTestDataGenerator;
import com.banking.qa.ai.TransferPayload;
import com.banking.qa.base.BaseTest;
import com.banking.qa.pages.LoginPage;
import com.banking.qa.pages.TransferPage;
import com.banking.qa.utils.DatabaseHelper;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Epic("Core Money Movement")
@Feature("AI-Assisted Boundary & Negative Transfer Validation")
public class NegativeBoundaryTransferTest extends BaseTest {

    @DataProvider(name = "aiNegativeTransferPayloads")
    public Object[][] aiNegativeTransferPayloads() {
        List<TransferPayload> payloads = GeminiTestDataGenerator.getNegativeTransferPayloads();
        Object[][] data = new Object[payloads.size()][1];
        for (int i = 0; i < payloads.size(); i++) {
            data[i][0] = payloads.get(i);
        }
        return data;
    }

    @Test(dataProvider = "aiNegativeTransferPayloads",
          groups = {"regression", "negative"},
          description = "Validate negative & BVA transfer rejection with zero balance drift in MySQL")
    @Story("Boundary & Negative Financial Payloads")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Tests AI-generated/fallback BVA payloads and asserts exact UI validation banner + zero balance mutation in MySQL.")
    public void testNegativeAndBoundaryTransfers(TransferPayload payload) {
        Allure.parameter("Scenario", payload.scenarioName());
        Allure.parameter("Category", payload.category());
        Allure.parameter("From", payload.fromAccount());
        Allure.parameter("To", payload.toAccount());
        Allure.parameter("Amount", payload.amount());

        BigDecimal beforeFrom = DatabaseHelper.getAccountBalance(payload.fromAccount());
        BigDecimal beforeTo = DatabaseHelper.getAccountBalance(payload.toAccount());

        TransferPage transferPage = new LoginPage(getDriver())
                .open()
                .loginAs("admin@neobank.test", "Bank@123")
                .goToTransfer()
                .submitTransfer(payload.fromAccount(), payload.toAccount(), payload.amount());

        Assert.assertTrue(transferPage.isErrorDisplayed(),
                "Expected error banner for scenario: " + payload.scenarioName());

        String actualError = transferPage.getErrorMessage();
        Assert.assertTrue(
                actualError.toLowerCase(Locale.ROOT)
                        .contains(payload.expectedErrorSnippet().toLowerCase(Locale.ROOT)),
                String.format("Scenario '%s' error '%s' did not contain expected snippet '%s'",
                        payload.scenarioName(), actualError, payload.expectedErrorSnippet()));

        // Verify zero balance drift in MySQL after rejected transfer
        BigDecimal afterFrom = DatabaseHelper.getAccountBalance(payload.fromAccount());
        BigDecimal afterTo = DatabaseHelper.getAccountBalance(payload.toAccount());

        Assert.assertEquals(afterFrom.compareTo(beforeFrom), 0,
                "Source account balance drifted on rejected scenario: " + payload.scenarioName());
        Assert.assertEquals(afterTo.compareTo(beforeTo), 0,
                "Destination account balance drifted on rejected scenario: " + payload.scenarioName());
    }
}
