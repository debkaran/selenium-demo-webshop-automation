package com.utility;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

/** Helper around the Extent HTML report used by TestListener. */
public class ExtentReportUtility {

	private static ExtentReports extentReports;
	// One report entry per thread, so parallel tests do not write into each other's entry
	private static ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

	/** Creates the report; the file is written to the project folder under the given name. */
	public static void setupSparkReporter(String reportName) {

		ExtentSparkReporter extentSparkReporter = new ExtentSparkReporter(
				System.getProperty("user.dir") + "/" + reportName);
		extentReports = new ExtentReports();
		extentReports.attachReporter(extentSparkReporter);
	}

	/** Adds an entry for a test to the report and makes it the current one for this thread. */
	public static void createExtentTest(String testName) {
		ExtentTest test = extentReports.createTest(testName);
		extentTest.set(test);
	}

	/** Returns the report entry of the test running on the current thread. */
	public static ExtentTest getTest() {
		return extentTest.get();
	}

	/** Writes everything collected so far to the HTML file; call once when the run ends. */
	public static void flushReport() {
		extentReports.flush();
	}
}
