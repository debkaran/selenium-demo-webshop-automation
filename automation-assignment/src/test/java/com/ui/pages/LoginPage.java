package com.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.utility.BrowserUtility;

public final class LoginPage extends BrowserUtility {

	static final By EMAIL_TEXT_BOX_LOCATOR = By.cssSelector("input[data-qa='login-email']");
	static final By PASSWORD_TEXT_BOX_LOCATOR = By.cssSelector("input[data-qa='login-password']");
	static final By SUBMIT_BUTTON_LOCATOR = By.cssSelector("button[data-qa='login-button']");

	public LoginPage(WebDriver driver) {
		super(driver);
	}

	public MyAccountPage doLoginWith(String emailAddress, String password) {
		enterText(EMAIL_TEXT_BOX_LOCATOR, emailAddress);
		enterText(PASSWORD_TEXT_BOX_LOCATOR, password);
		clickOn(SUBMIT_BUTTON_LOCATOR);

		return new MyAccountPage(getDriver());
	}
}
