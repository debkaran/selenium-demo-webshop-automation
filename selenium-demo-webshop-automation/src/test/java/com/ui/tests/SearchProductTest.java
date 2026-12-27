package com.ui.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import com.ui.pages.MyAccountPage;
import com.utility.Credentials;

/** Checks that a logged-in user's product search returns products matching the search term. */
@Listeners({ com.ui.listeners.TestListener.class })
public class SearchProductTest extends TestBase {

	private MyAccountPage myAccountPage;
	private static final String SEARCH_TERM = "Dress";

	/** Logs in with the valid test user before each test. */
	@BeforeMethod(description = "Valid user logged into application")
	public void setup() {
		myAccountPage = homePage.goToLoginPage().doLoginWith(Credentials.get(Credentials.VALID_EMAIL), Credentials.get(Credentials.VALID_PASSWORD));
	}

	/** Searches for a product and checks that the results contain the search term. */
	@Test(description = "Verify if the logged in user is able to search for a product and correct products are displayed", groups = {
			"e2e", "sanity", "smoke" })
	public void verifyProductSearchTest() {

		boolean actualResult = myAccountPage.gotoProductsPage().searchForAProduct(SEARCH_TERM)
				.isSearchTermPresentInProductList(SEARCH_TERM);
		Assert.assertEquals(actualResult, true);
	}
}
