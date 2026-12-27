package com.utility;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.constants.Browser;

public abstract class BrowserUtility {

	private static ThreadLocal<WebDriver> driver = new ThreadLocal<>();
	private Logger logger = LoggerUtility.getLogger(this.getClass());
	private WebDriverWait wait;

	public WebDriver getDriver() {
		return driver.get();
	}

	public BrowserUtility(WebDriver driver) {
		super();
		BrowserUtility.driver.set(driver);
		wait = new WebDriverWait(driver, Duration.ofSeconds(30L));
	}

	public void goToWebsite(String url) {
		logger.info("Visiting the website " + url);
		driver.get().get(url);
	}

	public void maximizeWindow() {
		logger.info("Maximizing the browser window");
		driver.get().manage().window().maximize();
	}

	public void clickOn(By locator) {
		logger.info("Finding element with the locator " + locator);
		WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
		logger.info("Element found and now performing click");
		try {
			element.click();
		} catch (ElementNotInteractableException exp) {
			scrollToView(element);
			element.click();
		}
	}

	public void clickOn(WebElement element) {
		logger.info("Element found and now performing click");
		element = wait.until(ExpectedConditions.elementToBeClickable(element));
		((JavascriptExecutor) driver.get()).executeScript("arguments[0].click();", element);
	}

	private void scrollToView(WebElement element) {
		((JavascriptExecutor) driver.get())
				.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", element);
	}

	public void enterText(By locator, String textToEnter) {
		logger.info("Finding element with the locator " + locator);
		WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
		logger.info("Element found and now enter text " + textToEnter);
		element.sendKeys(textToEnter);
	}

	public void enterSpecialKeyText(By locator, Keys keyToEnter) {
		logger.info("Finding element with the locator " + locator);
		WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
		logger.info("Element found and now enter text " + keyToEnter);
		element.sendKeys(keyToEnter);
	}

	public String getVisibleText(By locator) {
		logger.info("Finding element with the locator " + locator);
		WebElement element = driver.get().findElement(locator);
		logger.info("Element found and now returning the visible text " + element.getText());
		return element.getText();
	}

	public String getVisibleText(WebElement element) {
		logger.info("Returning the visible text " + element.getText());
		return element.getText();
	}

	public List<String> getAllVisibleText(By locator) {
		logger.info("Finding all elements with the locator " + locator);
		List<WebElement> elementList = driver.get().findElements(locator);
		List<String> visibleTextList = new ArrayList<>();
		elementList.stream().forEach(elem -> visibleTextList.add(getVisibleText(elem)));
		logger.info("Element found and now printing the list of elements");

		return visibleTextList;
	}

	public List<WebElement> getAllElements(By locator) {
		logger.info("Finding all elements with the locator " + locator);
		List<WebElement> elementList = driver.get().findElements(locator);

		return elementList;
	}

	public BrowserUtility(Browser browserName, boolean isHeadless) {

		logger.info("Launching browser " + browserName);
		if (browserName == Browser.CHROME) {
			ChromeOptions options = new ChromeOptions();
			options.addArguments("--window-size=1920, 1080");
			options.addArguments("--disable-notifications");

			if (isHeadless) {
				options.addArguments("--headless=old");
				driver.set(new ChromeDriver(options));
			} else {
				driver.set(new ChromeDriver(options));
				((JavascriptExecutor) driver.get()).executeScript(
						"document.querySelectorAll('iframe[id^=\"aswift_\"], .adsbygoogle, #ad_position_box').forEach(el => el.remove());");
			}
			wait = new WebDriverWait(driver.get(), Duration.ofSeconds(30L));
		} else if (browserName == Browser.EDGE) {
			if (isHeadless) {
				EdgeOptions options = new EdgeOptions();
				options.addArguments("--headless=old");
				options.addArguments("disable-gpu");
				driver.set(new EdgeDriver(options));
			} else {
				driver.set(new EdgeDriver());
			}
			wait = new WebDriverWait(driver.get(), Duration.ofSeconds(30L));
		} else {
			logger.error("Invalid browser name...Please select chrome or edge only");
		}
	}

	public String takeScreenShot(String name) {
		TakesScreenshot screenshot = (TakesScreenshot) driver;
		File screenshotData = screenshot.getScreenshotAs(OutputType.FILE);
		Date date = new Date();
		SimpleDateFormat format = new SimpleDateFormat("HH-mm-ss");
		String timeStamp = format.format(date);
		String path = "./screenshots/" + name + " - " + timeStamp + ".png";
		try {
			FileUtils.copyFile(screenshotData, new File(path));
		} catch (IOException e) {
			e.printStackTrace();
		}
		return path;
	}

	public void selectFromDropdown(By locator, String optionToSelect) {
		logger.info("Finding element with the locator " + locator);
		WebElement element = driver.get().findElement(locator);
		Select select = new Select(element);
		logger.info("Selecting the option " + optionToSelect);
		select.selectByVisibleText(optionToSelect);
	}

	public void clearText(By textBoxLocator) {

		logger.info("Finding element with the locator " + textBoxLocator);
		WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(textBoxLocator));
		logger.info("Element found and clearing the text box field");
		element.clear();
	}
}
