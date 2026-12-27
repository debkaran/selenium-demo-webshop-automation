package com.ui.tests;

import static org.testng.Assert.assertEquals;

import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

@Listeners({ com.ui.listeners.TestListener.class })
public class InvalidCredLoginTest extends TestBase {

	private static final String INVALID_EMAIL_ADDRESS = "sefal18150@beykoo.com";
	private static final String INVALID_EMAIL_PASSWORD = "pas$M0rd@";

	@Test(description = "Verify if the proper error message is shown for the user when they enter invalid credentials", groups = {
			"e2e", "sanity" })
	public void loginTest() {
		assertEquals(homePage.goToLoginPage()
				.doLoginWithInvalidCredentials(INVALID_EMAIL_ADDRESS, INVALID_EMAIL_PASSWORD).getErrorMessage(),
				"Your email or password is incorrect!");
	}
}
