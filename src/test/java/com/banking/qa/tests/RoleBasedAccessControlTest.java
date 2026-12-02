package com.banking.qa.tests;

import com.banking.qa.pages.AccountsPage;
import com.banking.qa.pages.AuditLogsPage;
import com.banking.qa.pages.LoginPage;
import com.banking.qa.utils.DatabaseHelper;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.Assert;
import org.testng.annotations.Test;

@Feature("Role-Based Access Control & Compliance Controls")
public class RoleBasedAccessControlTest extends BaseTest {

    @Test(groups = {"smoke", "security", "rbac"},
            description = "Block CUSTOMER from /audit-logs (403) and verify Admin Freeze/Unfreeze modal in MySQL")
    @Severity(SeverityLevel.BLOCKER)
    public void testCustomerRbacBlockAndAdminFreezeUnfreeze() {
        // 1. Customer must receive 403 access-denied-banner on /audit-logs
        LoginPage loginPage = new LoginPage(driver()).open();
        loginPage.loginAs("atharva.kulkarni@neobank.test", "Customer@123");

        AuditLogsPage auditLogs = new AuditLogsPage(driver()).openDirect();
        Assert.assertTrue(auditLogs.isAccessDeniedDisplayed(),
                "CUSTOMER accessing /audit-logs must see [data-testid='access-denied-banner']");
        Assert.assertTrue(auditLogs.getAccessDeniedText().contains("403 FORBIDDEN"));

        // 2. Admin freezes ACC1007 via modal, verifies MySQL accounts & audit_logs, then restores ACTIVE
        AccountsPage accountsPage = auditLogs.logout()
                .loginAs("admin@neobank.test", "Bank@123")
                .goToAccounts()
                .search("ACC1007", "ALL");

        accountsPage.toggleAccountStatusWithModal("ACC1007", "Automated QA compliance hold");
        accountsPage.search("ACC1007", "ALL");
        Assert.assertTrue(accountsPage.getAccountStatus("ACC1007").contains("FROZEN"));
        Assert.assertEquals(DatabaseHelper.getAccountStatus("ACC1007"), "FROZEN");
        Assert.assertTrue(DatabaseHelper.hasAuditLog("ACCOUNT_FROZEN", "ACC1007"));

        accountsPage.toggleAccountStatusWithModal("ACC1007", "QA compliance review cleared");
        accountsPage.search("ACC1007", "ALL");
        Assert.assertTrue(accountsPage.getAccountStatus("ACC1007").contains("ACTIVE"));
        Assert.assertEquals(DatabaseHelper.getAccountStatus("ACC1007"), "ACTIVE");
        Assert.assertTrue(DatabaseHelper.hasAuditLog("ACCOUNT_UNFROZEN", "ACC1007"));
    }
}
