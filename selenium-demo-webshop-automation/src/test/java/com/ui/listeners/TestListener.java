package com.ui.listeners;

import java.util.Arrays;

import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.Status;
import com.ui.tests.TestBase;
import com.utility.BrowserUtility;
import com.utility.ExtentReportUtility;
import com.utility.LoggerUtility;

/**
 * TestNG listener that records every test in the log file and in the Extent HTML
 * report (report.html). Add it to a test class with {@code @Listeners}.
 */
public class TestListener implements ITestListener {

	private Logger logger = LoggerUtility.getLogger(this.getClass());

	// Log the test details and open a new entry for it in the HTML report
	@Override
	public void onTestStart(ITestResult result) {

		logger.info(result.getMethod().getMethodName());
		logger.info(result.getMethod().getDescription());
		logger.info(Arrays.toString(result.getMethod().getGroups()));

		ExtentReportUtility.createExtentTest(result.getMethod().getMethodName());
	}

	/** Records a passed test in the log and the HTML report. */
	@Override
	public void onTestSuccess(ITestResult result) {

		logger.info(result.getMethod().getMethodName() + " PASSED");
		ExtentReportUtility.getTest().log(Status.PASS, result.getMethod().getMethodName() + " PASSED");
	}

	// Record the failure reason, then take a screenshot and attach it to the report
	@Override
	public void onTestFailure(ITestResult result) {

		logger.info(result.getMethod().getMethodName() + " FAILED");
		logger.info(result.getThrowable().getMessage());
		ExtentReportUtility.getTest().log(Status.FAIL, result.getMethod().getMethodName() + " FAILED");
		ExtentReportUtility.getTest().log(Status.FAIL, result.getThrowable().getMessage());

		// The test class extends TestBase, which exposes the page object that owns the driver
		Object testClass = result.getInstance();
		BrowserUtility browserUtility = ((TestBase) testClass).getInstance();
		logger.info("Capturing screenshot for the failed tests");
		// A problem while taking the screenshot must not hide the real test failure
		try {
			String screenshotPath = browserUtility == null ? null
					: browserUtility.takeScreenShot(result.getMethod().getMethodName());
			if (screenshotPath != null) {
				logger.info("Attaching the screenshot to the HTML File");
				ExtentReportUtility.getTest().addScreenCaptureFromPath(screenshotPath);
			}
		} catch (Exception e) {
			logger.error("Could not capture screenshot: " + e.getMessage());
		}
	}

	/** Records a skipped test (for example after a failed setup) in the log and the HTML report. */
	@Override
	public void onTestSkipped(ITestResult result) {

		logger.info(result.getMethod().getMethodName() + " SKIPPED");
		ExtentReportUtility.getTest().log(Status.SKIP, result.getMethod().getMethodName() + " SKIPPED");
	}

	// Create the HTML report when the <test> block starts
	@Override
	public void onStart(ITestContext result) {

		logger.info("Test Suite Started");
		ExtentReportUtility.setupSparkReporter("report.html");
	}

	// Write the report to disk; without flush the HTML file would stay empty
	@Override
	public void onFinish(ITestContext result) {

		logger.info("Test Suite Completed");
		ExtentReportUtility.flushReport();
	}
}
