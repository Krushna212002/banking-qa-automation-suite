package com.banking.qa.listeners;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Retries a failed TestNG test at most once to absorb transient browser timing issues.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final int MAX_RETRIES = 1;
    private int attemptCount = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (attemptCount < MAX_RETRIES) {
            attemptCount++;
            return true;
        }
        return false;
    }
}
