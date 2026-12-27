package com.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

import com.utility.BrowserUtility;

public class ShoppingCartPage extends BrowserUtility {

	public static final By PLACE_ORDER_BUTTON = By.cssSelector("a[class='btn btn-default check_out']");

	public ShoppingCartPage(WebDriver driver) {
		super(driver);
	}

	public PaymentPage clickOnPlaceOrder() {
		((JavascriptExecutor) getDriver()).executeScript(
				"document.querySelectorAll('iframe[id^=\"aswift_\"], .adsbygoogle, #ad_position_box').forEach(el => el.remove());");
		clickOn(PLACE_ORDER_BUTTON);
		return new PaymentPage(getDriver());
	}
}
