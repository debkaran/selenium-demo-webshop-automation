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
import org.openqa.selenium.Dimension;
import org.openqa.selenium.ElementClickInterceptedException;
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
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.constants.Browser;

/**
 * Base class of every page object. It starts the browser and wraps common Selenium
 * actions (click, type, read text, dropdown, screenshot) with explicit waits and logging.
 */
public abstract class BrowserUtility {

	// One driver per thread, so tests running in parallel never share a browser
	private static ThreadLocal<WebDriver> driver = new ThreadLocal<>();
	private Logger logger = LoggerUtility.getLogger(this.getClass());
	// Explicit wait used by the click / type helpers (30 seconds)
	private WebDriverWait wait;

	// Removes ad frames / overlays that cover the page and block clicks, and clears the
	// "#google_vignette" full-screen ad marker that Google adds to the URL
	private static final String REMOVE_ADS_SCRIPT = "document.querySelectorAll(\"iframe[id^='aswift_'], "
			+ "iframe[id^='google_ads_iframe'], ins.adsbygoogle, .adsbygoogle, #ad_position_box, "
			+ "[id^='google_vignette']\").forEach(function(el){ el.remove(); });"
			+ "if (document.body) { document.body.style.overflow = 'auto'; }"
			+ "if (window.location.hash.indexOf('google_vignette') > -1) {"
			+ " history.replaceState(null, '', window.location.pathname + window.location.search); }";

	// Chrome / Edge: send requests to the main ad networks to localhost, so ads never load
	private static final String AD_BLOCK_RULES = "MAP *.googlesyndication.com 127.0.0.1, "
			+ "MAP *.doubleclick.net 127.0.0.1, MAP *.googleadservices.com 127.0.0.1, "
			+ "MAP *.googletagservices.com 127.0.0.1, MAP *.adservice.google.com 127.0.0.1";

	/** @return the browser owned by the current thread */
	public WebDriver getDriver() {
		return driver.get();
	}

	/** Used by page objects that continue in an already open browser. */
	public BrowserUtility(WebDriver driver) {
		super();
		BrowserUtility.driver.set(driver);
		wait = new WebDriverWait(driver, Duration.ofSeconds(30L));
	}

	/** Opens the given URL in the current browser. */
	public void goToWebsite(String url) {
		logger.info("Visiting the website " + url);
		driver.get().get(url);
	}

	/** Maximises the browser window. Called automatically when a visible browser starts. */
	public void maximizeWindow() {
		logger.info("Maximizing the browser window");
		driver.get().manage().window().maximize();
	}

	/**
	 * Removes ads from the current page. Called automatically before every click and
	 * text entry; it never fails the test, because a page without ads is fine.
	 */
	public void removeAds() {
		try {
			((JavascriptExecutor) driver.get()).executeScript(REMOVE_ADS_SCRIPT);
		} catch (Exception e) {
			logger.debug("Could not remove ads: " + e.getMessage());
		}
	}

	/**
	 * Waits until the element is clickable and clicks it. Ads are removed first; if an ad
	 * still covers the element, they are removed again and the click is retried.
	 */
	public void clickOn(By locator) {
		logger.info("Finding element with the locator " + locator);
		removeAds();
		WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
		logger.info("Element found and now performing click");
		try {
			element.click();
		} catch (ElementClickInterceptedException exp) {
			// Something (usually an ad that loaded late) is on top of the element.
			// This subclass must be caught before ElementNotInteractableException.
			logger.warn("Click was blocked by another element; removing ads and retrying");
			removeAds();
			scrollToView(element);
			try {
				element.click();
			} catch (ElementClickInterceptedException again) {
				((JavascriptExecutor) driver.get()).executeScript("arguments[0].click();", element);
			}
		} catch (ElementNotInteractableException exp) {
			scrollToView(element);
			element.click();
		}
	}

	/** Clicks an element already found, using JavaScript so overlapping elements do not block the click. */
	public void clickOn(WebElement element) {
		logger.info("Element found and now performing click");
		removeAds();
		element = wait.until(ExpectedConditions.elementToBeClickable(element));
		((JavascriptExecutor) driver.get()).executeScript("arguments[0].click();", element);
	}

	/** Scrolls the page so the element is in the middle of the screen. */
	private void scrollToView(WebElement element) {
		((JavascriptExecutor) driver.get())
				.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", element);
	}

	/** Waits for the field to be visible and types the text. Text typed into password fields is not logged. */
	public void enterText(By locator, String textToEnter) {
		logger.info("Finding element with the locator " + locator);
		removeAds();
		WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
		boolean sensitive = locator.toString().toLowerCase().contains("pass");
		logger.info("Element found and now enter text " + (sensitive ? "******" : textToEnter));
		element.sendKeys(textToEnter);
	}

	/** Waits for the field and presses a special key (for example Enter or Tab) in it. */
	public void enterSpecialKeyText(By locator, Keys keyToEnter) {
		logger.info("Finding element with the locator " + locator);
		WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
		logger.info("Element found and now enter text " + keyToEnter);
		element.sendKeys(keyToEnter);
	}

	/** Waits until the element is visible, then returns its text. */
	public String getVisibleText(By locator) {
		logger.info("Finding element with the locator " + locator);
		WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
		logger.info("Element found and now returning the visible text " + element.getText());
		return element.getText();
	}

	/** Returns the text of an element that was already found. */
	public String getVisibleText(WebElement element) {
		logger.info("Returning the visible text " + element.getText());
		return element.getText();
	}

	/** Returns the text of every element matching the locator (does not wait). */
	public List<String> getAllVisibleText(By locator) {
		logger.info("Finding all elements with the locator " + locator);
		List<WebElement> elementList = driver.get().findElements(locator);
		List<String> visibleTextList = new ArrayList<>();
		elementList.stream().forEach(elem -> visibleTextList.add(getVisibleText(elem)));
		logger.info("Element found and now printing the list of elements");

		return visibleTextList;
	}

	/** Returns every element matching the locator (does not wait; the list can be empty). */
	public List<WebElement> getAllElements(By locator) {
		logger.info("Finding all elements with the locator " + locator);
		List<WebElement> elementList = driver.get().findElements(locator);

		return elementList;
	}

	/**
	 * Starts a new browser. Used by HomePage, the first page of every test.
	 *
	 * @param browserName chrome, firefox or edge
	 * @param isHeadless  true to run without a visible browser window
	 * @throws IllegalArgumentException for an unsupported browser
	 */
	public BrowserUtility(Browser browserName, boolean isHeadless) {

		logger.info("Launching browser " + browserName);
		if (browserName == Browser.CHROME) {
			ChromeOptions options = new ChromeOptions();
			options.addArguments("--window-size=1920,1080");
			options.addArguments("--disable-notifications");
			options.addArguments("--host-resolver-rules=" + AD_BLOCK_RULES);

			if (isHeadless) {
				options.addArguments("--headless=new");
			}
			driver.set(new ChromeDriver(options));
			wait = new WebDriverWait(driver.get(), Duration.ofSeconds(30L));
		} else if (browserName == Browser.EDGE) {
			EdgeOptions options = new EdgeOptions();
			options.addArguments("--host-resolver-rules=" + AD_BLOCK_RULES);
			if (isHeadless) {
				options.addArguments("--headless=new");
				options.addArguments("disable-gpu");
			}
			driver.set(new EdgeDriver(options));
			wait = new WebDriverWait(driver.get(), Duration.ofSeconds(30L));
		} else if (browserName == Browser.FIREFOX) {
			FirefoxOptions options = new FirefoxOptions();
			// Firefox's built-in tracking protection blocks most ad networks
			options.addPreference("privacy.trackingprotection.enabled", true);
			if (isHeadless) {
				options.addArguments("-headless");
			}
			driver.set(new FirefoxDriver(options));
			wait = new WebDriverWait(driver.get(), Duration.ofSeconds(30L));
		} else {
			logger.error("Invalid browser name...Please select chrome, firefox or edge only");
			throw new IllegalArgumentException("Unsupported browser: " + browserName);
		}

		// A visible browser is maximised so every element is on screen. A headless browser
		// has no real window to maximise, so it gets a fixed full-HD size instead.
		if (isHeadless) {
			driver.get().manage().window().setSize(new Dimension(1920, 1080));
		} else {
			maximizeWindow();
		}
	}

	/**
	 * Saves a screenshot to ./screenshots/ as "name - HH-mm-ss.png".
	 *
	 * @return the file path, or null if no browser is open
	 */
	public String takeScreenShot(String name) {
		WebDriver currentDriver = driver.get();
		if (currentDriver == null) {
			logger.error("No active browser, cannot take a screenshot");
			return null;
		}
		TakesScreenshot screenshot = (TakesScreenshot) currentDriver;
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

	/** Picks an option of a standard HTML select by the text the user sees. */
	public void selectFromDropdown(By locator, String optionToSelect) {
		logger.info("Finding element with the locator " + locator);
		WebElement element = driver.get().findElement(locator);
		Select select = new Select(element);
		logger.info("Selecting the option " + optionToSelect);
		select.selectByVisibleText(optionToSelect);
	}

	/** Waits for the text box to be visible and clears its content. */
	public void clearText(By textBoxLocator) {

		logger.info("Finding element with the locator " + textBoxLocator);
		WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(textBoxLocator));
		logger.info("Element found and clearing the text box field");
		element.clear();
	}
}
