package com.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

import com.utility.BrowserUtility;

public final class LoginPage extends BrowserUtility {

	private static final By EMAIL_TEXT_BOX_LOCATOR = By
			.xpath("//input[@data-qa='login-email'] | //input[@class='email']");
	private static final By PASSWORD_TEXT_BOX_LOCATOR = By
			.xpath("//input[@data-qa='login-password'] | //input[@id='Password']");
	private static final By SUBMIT_BUTTON_LOCATOR = By
			.xpath("//button[@data-qa='login-button'] | //input[@value='Log in']");
	private static final By ERROR_MESSAGE_LOCATOR = By.cssSelector("form[action='/login'] > p");

	public LoginPage(WebDriver driver) {
		super(driver);
	}

	public MyAccountPage doLoginWith(String emailAddress, String password) {
		enterText(EMAIL_TEXT_BOX_LOCATOR, emailAddress);
		enterText(PASSWORD_TEXT_BOX_LOCATOR, password);
		clickOn(SUBMIT_BUTTON_LOCATOR);

		((JavascriptExecutor) getDriver()).executeScript(
				"document.querySelectorAll('iframe[id^=\"aswift_\"], .adsbygoogle, #ad_position_box').forEach(el => el.remove());");
		return new MyAccountPage(getDriver());
	}

	public LoginPage doLoginWithInvalidCredentials(String emailAddress, String password) {
		enterText(EMAIL_TEXT_BOX_LOCATOR, emailAddress);
		enterText(PASSWORD_TEXT_BOX_LOCATOR, password);
		clickOn(SUBMIT_BUTTON_LOCATOR);

		return new LoginPage(getDriver());
	}

	public String getErrorMessage() {
		return getVisibleText(ERROR_MESSAGE_LOCATOR);
	}
}
