package com.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

import com.utility.BrowserUtility;

public class ProductDetailsPage extends BrowserUtility {

	private static final By ADD_TO_CART_BUTTON_LOCATOR = By.xpath("//button[@class='btn btn-default cart']");
	private static final By VIEW_CART_LOCATOR = By.xpath("//p[@class='text-center']/a/u");
	private static final By PROCEED_TO_CHECKOUT_BUTTON_LOCATOR = By.xpath("//a[text()='Proceed To Checkout']");

	public ProductDetailsPage(WebDriver driver) {
		super(driver);
	}

	public ProductDetailsPage addProductToCart() {
		((JavascriptExecutor) getDriver()).executeScript(
				"document.querySelectorAll('iframe[id^=\"aswift_\"], .adsbygoogle, #ad_position_box').forEach(el => el.remove());");
		clickOn(ADD_TO_CART_BUTTON_LOCATOR);
		return new ProductDetailsPage(getDriver());
	}

	public ProductDetailsPage viewCart() {
		clickOn(VIEW_CART_LOCATOR);
		return new ProductDetailsPage(getDriver());
	}

	public ShoppingCartPage proceedToCheckout() {
		((JavascriptExecutor) getDriver()).executeScript(
				"document.querySelectorAll('iframe[id^=\"aswift_\"], .adsbygoogle, #ad_position_box').forEach(el => el.remove());");
		clickOn(PROCEED_TO_CHECKOUT_BUTTON_LOCATOR);
		return new ShoppingCartPage(getDriver());
	}
}
