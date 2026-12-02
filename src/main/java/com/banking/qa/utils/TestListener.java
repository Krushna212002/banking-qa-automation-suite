package com.banking.qa.utils;

import com.banking.qa.base.DriverFactory;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;

/**
 * TestNG listener capturing structured Log4j2 lifecycle events and Allure failure diagnostics.
 */
public class TestListener implements ITestListener {

    private static final Logger LOG = LogManager.getLogger(TestListener.class);

    @Override
    public void onStart(ITestContext context) {
        LOG.info("TestNG Context Started: {}", context.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        LOG.info("TestNG Context Finished: {} (Passed={}, Failed={}, Skipped={})",
                context.getName(),
                context.getPassedTests().size(),
                context.getFailedTests().size(),
                context.getSkippedTests().size());
    }

    @Override
    public void onTestStart(ITestResult result) {
        LOG.info("START Test: {}.{}", result.getTestClass().getName(), result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LOG.info("PASS Test: {}.{} ({} ms)",
                result.getTestClass().getName(),
                result.getMethod().getMethodName(),
                result.getEndMillis() - result.getStartMillis());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LOG.warn("SKIP Test: {}.{} - {}",
                result.getTestClass().getName(),
                result.getMethod().getMethodName(),
                result.getThrowable() != null ? result.getThrowable().getMessage() : "skipped");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getTestClass().getName() + "." + result.getMethod().getMethodName();
        String reason = result.getThrowable() != null ? result.getThrowable().toString() : "Assertion/Execution Failure";
        LOG.error("FAIL Test: {} | Reason: {}", testName, reason, result.getThrowable());

        WebDriver driver = DriverFactory.getDriver();
        if (driver != null) {
            try {
                if (driver instanceof TakesScreenshot ts) {
                    byte[] png = ts.getScreenshotAs(OutputType.BYTES);
                    Allure.addAttachment("Failure Screenshot - " + result.getMethod().getMethodName(),
                            "image/png", new ByteArrayInputStream(png), ".png");
                }
                Allure.addAttachment("Failure URL", "text/plain", driver.getCurrentUrl());
            } catch (Exception e) {
                LOG.warn("Failed to capture failure screenshot/URL: {}", e.getMessage());
            }
        }
        Allure.addAttachment("Failure Reason", "text/plain", reason);
    }
}
