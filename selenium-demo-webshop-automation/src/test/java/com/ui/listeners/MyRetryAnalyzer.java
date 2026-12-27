package com.ui.listeners;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Re-runs a failed test. Attach it to a test with
 * {@code @Test(retryAnalyzer = MyRetryAnalyzer.class)}.
 *
 * TestNG creates a separate analyzer object for each test it retries, so the counter
 * below is kept per test: one flaky test cannot use up the retries of another.
 */
public class MyRetryAnalyzer implements IRetryAnalyzer {

	private static final int MAX_NUMBER_OF_ATTEMPTS = 3;
	private int currentAttempt = 1;

	/**
	 * Called by TestNG after a test fails.
	 *
	 * @return true to run the test again, false to accept the failure
	 */
	@Override
	public boolean retry(ITestResult result) {
		if (currentAttempt <= MAX_NUMBER_OF_ATTEMPTS) {
			currentAttempt++;
			return true;
		}
		return false;
	}

}
