package com.ui.pages;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;

import com.constants.Browser;
import com.constants.Env;
import com.utility.BrowserUtility;
import com.utility.JSONUtility;
import com.utility.LoggerUtility;

/**
 * First page of every test. Creating it launches the browser and opens the website,
 * so tests begin with {@code homePage.goToLoginPage()...}.
 */
public final class HomePage extends BrowserUtility {

	private Logger logger = LoggerUtility.getLogger(this.getClass());
	// The "|" lets one locator match the sign-in link of both supported sites
	private static final By SIGN_IN_LINK_LOCATOR = By
			.xpath("//a[contains(text(), ' Signup / Login')] | //a[text()='Log in']");

	/**
	 * Starts the browser and opens the URL of the selected environment from
	 * config/config.json. Choose it with -Denv=QA|UAT|REG; the default is REG.
	 */
	public HomePage(Browser browserName, boolean isHeadless) {
		super(browserName, isHeadless);
		goToWebsite(JSONUtility.readJson(resolveEnvironment()));
	}

	// An empty, unresolved or unknown value falls back to REG instead of failing the run
	private Env resolveEnvironment() {
		String requested = System.getProperty("env", Env.REG.name());
		try {
			return Env.valueOf(requested.trim().toUpperCase());
		} catch (IllegalArgumentException e) {
			logger.warn("Unknown environment '" + requested + "', defaulting to REG");
			return Env.REG;
		}
	}

	/** Clicks the sign-in link on the home page. */
	public LoginPage goToLoginPage() {
		logger.info("Trying to perform login on the login page");
		clickOn(SIGN_IN_LINK_LOCATOR);
		return new LoginPage(getDriver());
	}

	/** Closes the browser and its driver process; does nothing if no browser is open. */
	public void quit() {
		if (getDriver() != null) {
			getDriver().quit();
		}
	}
}
