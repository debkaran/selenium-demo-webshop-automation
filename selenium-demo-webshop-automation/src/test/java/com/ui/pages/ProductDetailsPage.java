package com.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.utility.BrowserUtility;

/** Single product page: add the product to the cart and move on to checkout. */
public class ProductDetailsPage extends BrowserUtility {

	private static final By ADD_TO_CART_BUTTON_LOCATOR = By.xpath("//button[@class='btn btn-default cart']");
	private static final By VIEW_CART_LOCATOR = By.xpath("//p[@class='text-center']/a/u");
	private static final By PROCEED_TO_CHECKOUT_BUTTON_LOCATOR = By.xpath("//a[text()='Proceed To Checkout']");

	/** Continues in the browser that is already open. */
	public ProductDetailsPage(WebDriver driver) {
		super(driver);
	}

	/** Clicks "Add to cart" on the product page. */
	public ProductDetailsPage addProductToCart() {
		clickOn(ADD_TO_CART_BUTTON_LOCATOR);
		return new ProductDetailsPage(getDriver());
	}

	/** Clicks "View Cart" in the confirmation pop-up shown after adding a product. */
	public ProductDetailsPage viewCart() {
		clickOn(VIEW_CART_LOCATOR);
		return new ProductDetailsPage(getDriver());
	}

	/** Clicks "Proceed To Checkout" and returns the cart page. */
	public ShoppingCartPage proceedToCheckout() {
		clickOn(PROCEED_TO_CHECKOUT_BUTTON_LOCATOR);
		return new ShoppingCartPage(getDriver());
	}
}
