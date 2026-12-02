package com.banking.qa.tests;

import com.banking.qa.pages.BasePage;
import com.banking.qa.pages.LoansPage;
import com.banking.qa.pages.LoginPage;
import com.banking.qa.utils.DatabaseHelper;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.Map;

@Feature("Loan Origination, EMI & Admin Underwriting")
public class LoanApprovalE2ETest extends BaseTest {

    @Test(groups = {"smoke", "loans"},
            description = "Customer applies for loan -> Admin approves -> MySQL status, balance credit & LOAN_DISBURSAL verified")
    @Severity(SeverityLevel.BLOCKER)
    public void testCustomerLoanApplyAndAdminApprovalDisbursal() {
        BigDecimal principal = new BigDecimal("8000.00");

        // 1. Customer tests live JS EMI calculator and applies for a new PERSONAL loan
        LoansPage customerLoans = new LoginPage(driver())
                .open()
                .loginAs("atharva.kulkarni@neobank.test", "Customer@123")
                .goToLoans();

        String calculatedEmi = customerLoans.calculateEmiInUi("12000", "12", "12");
        Assert.assertEquals(calculatedEmi, "₹1066.19", "JS EMI calculator must compute exact reducing-balance EMI in INR");
        Assert.assertEquals(BasePage.parseInrAmount(calculatedEmi), new BigDecimal("1066.19"));

        customerLoans.applyForLoan("PERSONAL", "ACC1001", principal.toPlainString(), "10.00", "24",
                "Automated E2E loan underwriting verification");
        Assert.assertTrue(customerLoans.getSuccessMessage().contains("submitted"));

        String loanNumber = DatabaseHelper.getLatestLoanNumberForApplicant("atharva.kulkarni@neobank.test");
        Assert.assertNotNull(loanNumber);
        Assert.assertEquals(customerLoans.getLoanStatus(loanNumber), "PENDING");

        // 2. Admin approves the loan and verifies atomic balance credit + LOAN_DISBURSAL + audit_logs
        LoansPage adminLoans = customerLoans.logout()
                .loginAs("admin@neobank.test", "Bank@123")
                .goToLoans();

        BigDecimal beforeBalance = DatabaseHelper.getAccountBalance("ACC1001");
        adminLoans.approveLoan(loanNumber);

        Assert.assertEquals(adminLoans.getLoanStatus(loanNumber), "APPROVED");
        BigDecimal afterBalance = DatabaseHelper.getAccountBalance("ACC1001");
        Assert.assertEquals(afterBalance, beforeBalance.add(principal),
                "Approved loan principal must be credited atomically into target account ACC1001");

        Map<String, String> dbLoan = DatabaseHelper.getLoanDetails(loanNumber);
        Assert.assertEquals(dbLoan.get("status"), "APPROVED");
        Assert.assertEquals(dbLoan.get("reviewed_by"), "admin@neobank.test");
        Assert.assertTrue(DatabaseHelper.hasTransaction("LOAN_DISBURSAL", "ACC1001", principal),
                "LOAN_DISBURSAL row must exist in transactions table");
        Assert.assertTrue(DatabaseHelper.hasAuditLog("LOAN_APPROVED", loanNumber),
                "LOAN_APPROVED audit entry must exist in audit_logs");
    }
}
