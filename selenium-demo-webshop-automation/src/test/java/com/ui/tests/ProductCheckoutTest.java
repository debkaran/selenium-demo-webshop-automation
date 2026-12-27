package com.ui.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import com.ui.pages.SearchResultPage;
import com.utility.Credentials;

/** End-to-end purchase: login, search, pick a product, add to cart, pay and check the confirmation. */
@Listeners({ com.ui.listeners.TestListener.class })
public class ProductCheckoutTest extends TestBase {

	private static final String SEARCH_TERM = "dress";
	private SearchResultPage searchResultPage;

	/** Logs in and searches for the product before each test. */
	@BeforeMethod(description = "Valid logs into application and searches for a product")
	public void setup() {
		searchResultPage = homePage.goToLoginPage().doLoginWith(Credentials.get(Credentials.VALID_EMAIL), Credentials.get(Credentials.VALID_PASSWORD))
				.gotoProductsPage().searchForAProduct(SEARCH_TERM);
	}

	/** Buys the third search result with fake card details and checks the order confirmation. */
	@Test(description = "Verify if the logged in User is able to buy a dress", groups = { "e2e", "sanity", "smoke" })
	public void productCheckoutTest() {

		// Index 2 = the third product in the search results
		String result = searchResultPage.clickOnTheProductAtIndex(2).addProductToCart().viewCart().proceedToCheckout()
				.clickOnPlaceOrder().enterPaymentDetails().clickOnPayAndConfirmOrder();

		Assert.assertTrue(result.equals("Congratulations! Your order has been confirmed!"));
	}
}
