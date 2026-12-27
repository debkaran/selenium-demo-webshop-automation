package com.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.ui.pojo.AddressPOJO;
import com.utility.BrowserUtility;

/**
 * "Add new address" form of the account area. Note: its locators belong to the
 * Demo Web Shop site, not the site used by HomePage.
 */
public class AddressPage extends BrowserUtility {

	private static final By FIRSTNAME_TEXTBOX_LOCATOR = By.id("Address_FirstName");
	private static final By LASTNAME_TEXTBOX_LOCATOR = By.id("Address_LastName");
	private static final By EMAIL_TEXTBOX_LOCATOR = By.id("Address_Email");
	private static final By COMPANY_TEXTBOX_LOCATOR = By.id("Address_Company");
	private static final By CITY_TEXTBOX_LOCATOR = By.id("Address_City");
	private static final By ADDRESS_TEXTBOX_LOCATOR = By.id("Address_Address1");
	private static final By POST_CODE_TEXTBOX_LOCATOR = By.id("Address_ZipPostalCode");
	private static final By PHONE_NUMBER_TEXTBOX_LOCATOR = By.id("Address_PhoneNumber");
	private static final By COUNTRY_TEXTBOX_LOCATOR = By.id("Address_CountryId");
	private static final By SAVE_ADDRESS_BUTTON_LOCATOR = By.cssSelector("input[value='Save']");
	private static final By ADDRESS_HEADING = By.xpath("//div[@class='page-title']/h1");

	/** Continues in the browser that is already open. */
	public AddressPage(WebDriver driver) {
		super(driver);
	}

	/**
	 * Fills in the address form, saves it and returns the heading of the page shown
	 * afterwards so the test can check the save worked.
	 */
	public String saveAddress(AddressPOJO addressPOJO) {
		enterText(FIRSTNAME_TEXTBOX_LOCATOR, addressPOJO.getFirstName());
		enterText(LASTNAME_TEXTBOX_LOCATOR, addressPOJO.getLastName());
		enterText(EMAIL_TEXTBOX_LOCATOR, addressPOJO.getEmail());
		enterText(COMPANY_TEXTBOX_LOCATOR, addressPOJO.getCompany());
		enterText(CITY_TEXTBOX_LOCATOR, addressPOJO.getCity());
		// The address box can be pre-filled, so clear it before typing
		clearText(ADDRESS_TEXTBOX_LOCATOR);
		enterText(ADDRESS_TEXTBOX_LOCATOR, addressPOJO.getAddress1());
		enterText(POST_CODE_TEXTBOX_LOCATOR, addressPOJO.getZipCode());
		enterText(PHONE_NUMBER_TEXTBOX_LOCATOR, addressPOJO.getPhoneNumber());
		selectFromDropdown(COUNTRY_TEXTBOX_LOCATOR, addressPOJO.getCountry());

		clickOn(SAVE_ADDRESS_BUTTON_LOCATOR);

		return getVisibleText(ADDRESS_HEADING);
	}
}
