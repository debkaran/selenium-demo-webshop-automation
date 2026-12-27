package com.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.utility.BrowserUtility;

/**
 * Login form. Each locator uses "|" in its XPath so the same page object works for
 * both supported sites (automationexercise.com and the Demo Web Shop).
 */
public final class LoginPage extends BrowserUtility {

	private static final By EMAIL_TEXT_BOX_LOCATOR = By
			.xpath("//input[@data-qa='login-email'] | //input[@class='email']");
	private static final By PASSWORD_TEXT_BOX_LOCATOR = By
			.xpath("//input[@data-qa='login-password'] | //input[@id='Password']");
	private static final By SUBMIT_BUTTON_LOCATOR = By
			.xpath("//button[@data-qa='login-button'] | //input[@value='Log in']");
	private static final By ERROR_MESSAGE_LOCATOR = By.cssSelector("form[action='/login'] > p");

	/** Continues in the browser that is already open. */
	public LoginPage(WebDriver driver) {
		super(driver);
	}

	/**
	 * Logs in with a valid account.
	 *
	 * @return the account page shown after a successful login
	 */
	public MyAccountPage doLoginWith(String emailAddress, String password) {
		enterText(EMAIL_TEXT_BOX_LOCATOR, emailAddress);
		enterText(PASSWORD_TEXT_BOX_LOCATOR, password);
		clickOn(SUBMIT_BUTTON_LOCATOR);

		return new MyAccountPage(getDriver());
	}

	/**
	 * Submits the form with wrong credentials. The user stays on the login page, so
	 * a LoginPage is returned to let the test read the error message.
	 */
	public LoginPage doLoginWithInvalidCredentials(String emailAddress, String password) {
		enterText(EMAIL_TEXT_BOX_LOCATOR, emailAddress);
		enterText(PASSWORD_TEXT_BOX_LOCATOR, password);
		clickOn(SUBMIT_BUTTON_LOCATOR);

		return new LoginPage(getDriver());
	}

	/** @return the error text shown above the login form after a failed login */
	public String getErrorMessage() {
		return getVisibleText(ERROR_MESSAGE_LOCATOR);
	}
}
