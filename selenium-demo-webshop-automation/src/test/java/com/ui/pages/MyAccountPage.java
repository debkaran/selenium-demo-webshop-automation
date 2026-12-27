package com.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.utility.BrowserUtility;

/** Page shown after login: user name, product search and the address section. */
public final class MyAccountPage extends BrowserUtility {

	private static final By USER_NAME_LOCATOR = By.xpath("//i[@class='fa fa-user']//following-sibling::b");
	private static final By SEARCH_TEXT_BOX_LOCATOR = By.cssSelector("input[id='search_product']");
	private static final By SEARCH_BUTTON = By.cssSelector("button[id='submit_search']");
	private static final By PRODUCTS_LINK_LOCATOR = By
			.cssSelector("ul[class='nav navbar-nav'] > li > a[href='/products']");
	private static final By ADDRESS_LINK_LOCATOR = By.xpath("//a[text()='Addresses']");
	private static final By ADD_NEW_ADDRESS_LINK_LOCATOR = By.xpath("//input[@value='Add new']");

	/** Continues in the browser that is already open. */
	public MyAccountPage(WebDriver driver) {
		super(driver);
	}

	/** @return the logged-in user's name shown in the page header; tests use it to confirm a login */
	public String getUserName() {
		return getVisibleText(USER_NAME_LOCATOR);
	}

	/** Opens the Products page from the top menu. */
	public MyAccountPage gotoProductsPage() {
		clickOn(PRODUCTS_LINK_LOCATOR);
		return new MyAccountPage(getDriver());
	}

	/** Searches the catalogue for the given name and returns the results page. */
	public SearchResultPage searchForAProduct(String productName) {
		enterText(SEARCH_TEXT_BOX_LOCATOR, productName);
		clickOn(SEARCH_BUTTON);
		SearchResultPage searchResultPage = new SearchResultPage(getDriver());
		return searchResultPage;
	}

	/** Opens the Addresses section and its "Add new" form. */
	public AddressPage gotoAddAddressPage() {
		clickOn(ADDRESS_LINK_LOCATOR);
		clickOn(ADD_NEW_ADDRESS_LINK_LOCATOR);
		return new AddressPage(getDriver());
	}
}
