package com.ui.tests;

import org.apache.logging.log4j.Logger;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import com.constants.Browser;
import com.ui.pages.HomePage;
import com.utility.BrowserUtility;
import com.utility.LoggerUtility;

/**
 * Parent of every test class. Opens a fresh browser on the home page before each test
 * method and closes it afterwards, so tests never depend on each other's browser state.
 */
public class TestBase {

	// First page of the test; each test starts its navigation from here
	protected HomePage homePage;
	private Logger logger = LoggerUtility.getLogger(this.getClass());

	/**
	 * @param browser    chrome, firefox or edge; the "browser" parameter of testng.xml
	 * @param isHeadless true to run without a visible window; the "isHeadless" parameter
	 *                   of testng.xml. Both fall back to the defaults when not supplied.
	 */
	@Parameters({ "browser", "isHeadless" })
	@BeforeMethod(description = "Load the Homepage of the website")
	public void setup(@Optional("chrome") String browser, @Optional("false") boolean isHeadless) {
		System.out.println("Browser is :" + browser);
		logger.info("Load the home page of the website");
		Browser browserToUse = Browser.CHROME;
		try {
			browserToUse = Browser.valueOf(browser.trim().toUpperCase());
		} catch (IllegalArgumentException e) {
			// unresolved "${browser}" or unknown value: fall back to Chrome
			logger.warn("Unknown browser '" + browser + "', defaulting to CHROME");
		}
		homePage = new HomePage(browserToUse, isHeadless);
	}

	/** Used by TestListener to reach the browser when it needs a screenshot. */
	public BrowserUtility getInstance() {
		return homePage;
	}

	// alwaysRun = true: still close the browser when a @BeforeMethod (e.g. the login
	// step in a subclass) fails or the test is skipped, otherwise Chrome and
	// chromedriver stay alive and the console never terminates.
	@AfterMethod(description = "Tear Down the browser", alwaysRun = true)
	public void tearDown() {
		if (homePage != null && homePage.getDriver() != null) {
			homePage.quit();
		}
	}
}
