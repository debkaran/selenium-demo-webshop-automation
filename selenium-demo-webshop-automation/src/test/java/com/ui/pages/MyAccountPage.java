package com.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.utility.BrowserUtility;

public final class MyAccountPage extends BrowserUtility {

	private static final By USER_NAME_LOCATOR = By.xpath("//i[@class='fa fa-user']//following-sibling::b");
	private static final By SEARCH_TEXT_BOX_LOCATOR = By.cssSelector("input[id='search_product']");
	private static final By SEARCH_BUTTON = By.cssSelector("button[id='submit_search']");
	private static final By PRODUCTS_LINK_LOCATOR = By
			.cssSelector("ul[class='nav navbar-nav'] > li > a[href='/products']");
	private static final By ADDRESS_LINK_LOCATOR = By.xpath("//a[text()='Addresses']");
	private static final By ADD_NEW_ADDRESS_LINK_LOCATOR = By.xpath("//input[@value='Add new']");

	public MyAccountPage(WebDriver driver) {
		super(driver);
	}

	public String getUserName() {
		return getVisibleText(USER_NAME_LOCATOR);
	}

	public MyAccountPage gotoProductsPage() {
		clickOn(PRODUCTS_LINK_LOCATOR);
		return new MyAccountPage(getDriver());
	}

	public SearchResultPage searchForAProduct(String productName) {
		enterText(SEARCH_TEXT_BOX_LOCATOR, productName);
		clickOn(SEARCH_BUTTON);
		SearchResultPage searchResultPage = new SearchResultPage(getDriver());
		return searchResultPage;
	}

	public AddressPage gotoAddAddressPage() {
		clickOn(ADDRESS_LINK_LOCATOR);
		clickOn(ADD_NEW_ADDRESS_LINK_LOCATOR);
		return new AddressPage(getDriver());
	}
}
