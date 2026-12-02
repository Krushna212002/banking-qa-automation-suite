package com.banking.qa.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Retries transient test failures at most once (maxRetryCount = 1).
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger LOG = LogManager.getLogger(RetryAnalyzer.class);
    private static final int MAX_RETRY_COUNT = 1;
    private int retryCount = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < MAX_RETRY_COUNT) {
            retryCount++;
            LOG.warn("Retrying test '{}' (attempt {}/{}) due to: {}",
                    result.getName(),
                    retryCount,
                    MAX_RETRY_COUNT,
                    result.getThrowable() != null ? result.getThrowable().getMessage() : "unknown failure");
            return true;
        }
        return false;
    }
}
