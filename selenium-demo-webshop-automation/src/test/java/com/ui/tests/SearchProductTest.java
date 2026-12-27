package com.ui.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import com.ui.pages.MyAccountPage;

@Listeners({ com.ui.listeners.TestListener.class })
public class SearchProductTest extends TestBase {

	private MyAccountPage myAccountPage;
	private static final String SEARCH_TERM = "Dress";

	@BeforeMethod(description = "Valid user logged into application")
	public void setup() {
		myAccountPage = homePage.goToLoginPage().doLoginWith("sefal18150@beykoo.com", "pas$M0rd@9339");
	}

	@Test(description = "Verify if the logged in user is able to search for a product and correct products are displayed", groups = {
			"e2e", "sanity", "smoke" })
	public void verifyProductSearchTest() {

		boolean actualResult = myAccountPage.gotoProductsPage().searchForAProduct(SEARCH_TERM)
				.isSearchTermPresentInProductList(SEARCH_TERM);
		Assert.assertEquals(actualResult, true);
	}
}
