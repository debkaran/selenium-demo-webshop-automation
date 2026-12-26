package com.ui.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.utility.BrowserUtility;

public final class MyAccountPage extends BrowserUtility {

	private static final By USER_NAME_LOCATOR = By.xpath("//i[@class='fa fa-user']//following-sibling::b");

	public MyAccountPage(WebDriver driver) {
		super(driver);
	}

	public String getUserName() throws InterruptedException {
		Thread.sleep(Duration.ofSeconds(3));
		return getVisibleText(USER_NAME_LOCATOR);
	}
}
