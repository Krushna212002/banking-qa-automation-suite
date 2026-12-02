package com.banking.qa.listeners;

import com.banking.qa.framework.DriverFactory;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/**
 * TestNG listener capturing PNG screenshots and diagnostic context into Allure on test failure.
 */
public class TestListener implements ITestListener {

    private static final Logger LOG = LogManager.getLogger(TestListener.class);

    @Override
    public void onTestFailure(ITestResult result) {
        LOG.error("Test failed: {}", result.getMethod().getMethodName(), result.getThrowable());
        try {
            WebDriver driver = DriverFactory.getDriver();
            if (driver instanceof TakesScreenshot ts) {
                byte[] screenshot = ts.getScreenshotAs(OutputType.BYTES);
                Allure.addAttachment(
                        "Failure Screenshot - " + result.getMethod().getMethodName(),
                        "image/png",
                        new ByteArrayInputStream(screenshot),
                        ".png");
                Allure.addAttachment(
                        "Failure URL",
                        "text/plain",
                        new ByteArrayInputStream(driver.getCurrentUrl().getBytes(StandardCharsets.UTF_8)),
                        ".txt");
            }
        } catch (Exception e) {
            LOG.warn("Unable to capture failure screenshot: {}", e.getMessage());
        }
    }
}
