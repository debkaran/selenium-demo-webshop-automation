package com.ui.tests;

import static org.testng.Assert.assertEquals;

import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import com.utility.Credentials;

/** Negative login test: a valid email with a wrong password must show the error message. */
@Listeners({ com.ui.listeners.TestListener.class })
public class InvalidCredLoginTest extends TestBase {

	// Not secrets: any wrong email / password gives the same error, so safe defaults are
	// used when no credentials are configured (for example on a CI server). They are read
	// inside the test, not in static fields, so a missing value can never stop the class loading.
	private static final String DEFAULT_EMAIL = "invalid.user@example.com";
	private static final String DEFAULT_WRONG_PASSWORD = "WrongPassword@123";

	/** Logs in with a wrong password and checks the error message. */
	@Test(description = "Verify if the proper error message is shown for the user when they enter invalid credentials", groups = {
			"e2e", "sanity" })
	public void invalidCredentialsLoginTest() {
		String email = Credentials.getOrDefault(Credentials.VALID_EMAIL, DEFAULT_EMAIL);
		String wrongPassword = Credentials.getOrDefault(Credentials.INVALID_PASSWORD, DEFAULT_WRONG_PASSWORD);

		assertEquals(homePage.goToLoginPage().doLoginWithInvalidCredentials(email, wrongPassword).getErrorMessage(),
				"Your email or password is incorrect!");
	}
}
