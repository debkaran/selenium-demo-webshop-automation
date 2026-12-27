package com.ui.pages;

import java.util.Arrays;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

import com.utility.BrowserUtility;

public class SearchResultPage extends BrowserUtility {

	private static final By PRODUCT_LISTING_TITLE_LOCATOR = By.cssSelector("h2[class='title text-center']");
	private static final By ALL_PRODUCT_LISTS_NAME = By.cssSelector("div[class='productinfo text-center'] > p");
	private static final By VIEW_PRODUCT_LOCATOR = By.xpath("//ul[@class='nav nav-pills nav-justified']/li/a");

	public SearchResultPage(WebDriver driver) {
		super(driver);
	}

	public String getSearchResultTitle() {
		return getVisibleText(PRODUCT_LISTING_TITLE_LOCATOR);
	}

	public boolean isSearchTermPresentInProductList(String searchTerm) {
		List<String> keywords = Arrays.asList(searchTerm.toLowerCase().split(" "));
		List<String> productNamesList = getAllVisibleText(ALL_PRODUCT_LISTS_NAME);
		return productNamesList.stream().anyMatch(name -> keywords.stream().anyMatch(name.toLowerCase()::contains));
	}

	public ProductDetailsPage clickOnTheProductAtIndex(int index) {
		((JavascriptExecutor) getDriver()).executeScript(
				"document.querySelectorAll('iframe[id^=\"aswift_\"], .adsbygoogle, #ad_position_box').forEach(el => el.remove());");
		clickOn(getAllElements(VIEW_PRODUCT_LOCATOR).get(index));
		return new ProductDetailsPage(getDriver());
	}
}