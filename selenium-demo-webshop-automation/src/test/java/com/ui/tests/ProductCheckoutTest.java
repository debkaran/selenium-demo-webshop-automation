package com.ui.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.ui.pages.SearchResultPage;

public class ProductCheckoutTest extends TestBase {

	private static final String SEARCH_TERM = "dress";
	private SearchResultPage searchResultPage;

	@BeforeMethod(description = "Valid logs into application and searches for a product")
	public void setup() {
		searchResultPage = homePage.goToLoginPage().doLoginWith("sefal18150@beykoo.com", "pas$M0rd@9339")
				.gotoProductsPage().searchForAProduct(SEARCH_TERM);
	}

	@Test(description = "Verify if the logged in User is able to buy a dress", groups = { "e2e", "sanity", "smoke" })
	public void addNewAddress() {

		String result = searchResultPage.clickOnTheProductAtIndex(2).addProductToCart().viewCart().proceedToCheckout()
				.clickOnPlaceOrder().enterPaymentDetails().clickOnPayAndConfirmOrder();

		Assert.assertTrue(result.equals("Congratulations! Your order has been confirmed!"));
	}
}
