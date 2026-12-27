package com.ui.tests;

import static org.testng.Assert.assertEquals;

import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import com.utility.Credentials;

/** Negative login test: a valid email with a wrong password must show the error message. */
@Listeners({ com.ui.listeners.TestListener.class })
public class InvalidCredLoginTest extends TestBase {

	// The email is the real account; only the password is wrong, so the site rejects the login
	private static final String INVALID_EMAIL_ADDRESS = Credentials.get(Credentials.VALID_EMAIL);
	private static final String INVALID_EMAIL_PASSWORD = Credentials.get(Credentials.INVALID_PASSWORD);

	/** Logs in with a wrong password and checks the error message. */
	@Test(description = "Verify if the proper error message is shown for the user when they enter invalid credentials", groups = {
			"e2e", "sanity" })
	public void invalidCredentialsLoginTest() {
		assertEquals(homePage.goToLoginPage()
				.doLoginWithInvalidCredentials(INVALID_EMAIL_ADDRESS, INVALID_EMAIL_PASSWORD).getErrorMessage(),
				"Your email or password is incorrect!");
	}
}
