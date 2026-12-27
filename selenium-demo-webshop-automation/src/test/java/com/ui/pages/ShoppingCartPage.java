package com.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.utility.BrowserUtility;

/** Cart page: the step between choosing a product and paying. */
public class ShoppingCartPage extends BrowserUtility {

	public static final By PLACE_ORDER_BUTTON = By.cssSelector("a[class='btn btn-default check_out']");

	/** Continues in the browser that is already open. */
	public ShoppingCartPage(WebDriver driver) {
		super(driver);
	}

	/** Clicks "Place Order" and returns the payment page. */
	public PaymentPage clickOnPlaceOrder() {
		clickOn(PLACE_ORDER_BUTTON);
		return new PaymentPage(getDriver());
	}
}
