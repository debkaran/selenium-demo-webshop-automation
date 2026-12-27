package com.ui.pages;

import java.util.Arrays;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.utility.BrowserUtility;

/** Product search results: title, product names and opening a product. */
public class SearchResultPage extends BrowserUtility {

	private static final By PRODUCT_LISTING_TITLE_LOCATOR = By.cssSelector("h2[class='title text-center']");
	private static final By ALL_PRODUCT_LISTS_NAME = By.cssSelector("div[class='productinfo text-center'] > p");
	private static final By VIEW_PRODUCT_LOCATOR = By.xpath("//ul[@class='nav nav-pills nav-justified']/li/a");

	/** Continues in the browser that is already open. */
	public SearchResultPage(WebDriver driver) {
		super(driver);
	}

	/** Returns the heading shown above the product list. */
	public String getSearchResultTitle() {
		return getVisibleText(PRODUCT_LISTING_TITLE_LOCATOR);
	}

	/**
	 * Checks that at least one listed product name contains at least one word of the
	 * search term (case-insensitive), e.g. "blue top" matches "Blue Top" or "Top Dress".
	 */
	public boolean isSearchTermPresentInProductList(String searchTerm) {
		List<String> keywords = Arrays.asList(searchTerm.toLowerCase().split(" "));
		List<String> productNamesList = getAllVisibleText(ALL_PRODUCT_LISTS_NAME);
		return productNamesList.stream().anyMatch(name -> keywords.stream().anyMatch(name.toLowerCase()::contains));
	}

	/**
	 * Opens the product at the given position in the result list.
	 *
	 * @param index zero-based position of the product
	 */
	public ProductDetailsPage clickOnTheProductAtIndex(int index) {
		clickOn(getAllElements(VIEW_PRODUCT_LOCATOR).get(index));
		return new ProductDetailsPage(getDriver());
	}
}
