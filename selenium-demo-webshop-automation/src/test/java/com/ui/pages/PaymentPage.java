package com.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.ui.pojo.AddressPOJO;
import com.utility.BrowserUtility;
import com.utility.FakeAddressUtility;

/** Last checkout step: card details and the order confirmation message. */
public class PaymentPage extends BrowserUtility {

	// Random fake card data generated for each page instance (never a real card)
	private AddressPOJO fakeCardDetails;

	public static final By PAY_AND_CONFIRM_ORDER_BUTTON_LOCATOR = By.id("submit");
	public static final By NAME_ON_CARD_TEXT_BOX_LOCATOR = By.cssSelector("input[name='name_on_card']");
	public static final By CARD_NUMBER_TEXT_BOX_LOCATOR = By.cssSelector("input[name='card_number']");
	public static final By CVC_TEXT_BOX_LOCATOR = By.cssSelector("input[name='cvc']");
	public static final By EXPIRY_MONTH_TEXT_BOX_LOCATOR = By.cssSelector("input[name='expiry_month']");
	public static final By EXPIRY_YEAR_TEXT_BOX_LOCATOR = By.cssSelector("input[name='expiry_year']");
	public static final By SUCCESS_MESSAGE_LOCATOR = By
			.xpath("//p[text()='Congratulations! Your order has been confirmed!']");

	/** Continues in the browser that is already open and prepares random fake card details. */
	public PaymentPage(WebDriver driver) {
		super(driver);
		fakeCardDetails = FakeAddressUtility.getFakeCardDetails();
	}

	/** Types the fake card details into the payment form. */
	public PaymentPage enterPaymentDetails() {


		enterText(NAME_ON_CARD_TEXT_BOX_LOCATOR, fakeCardDetails.getNameOnCard());
		enterText(CARD_NUMBER_TEXT_BOX_LOCATOR, fakeCardDetails.getCardNumber());
		enterText(CVC_TEXT_BOX_LOCATOR, fakeCardDetails.getCVC());
		enterText(EXPIRY_MONTH_TEXT_BOX_LOCATOR, fakeCardDetails.getExpiryMonth());
		enterText(EXPIRY_YEAR_TEXT_BOX_LOCATOR, fakeCardDetails.getExpiryYear());
		return new PaymentPage(getDriver());
	}

	/**
	 * Submits the order.
	 *
	 * @return the confirmation message, which the test compares with the expected text
	 */
	public String clickOnPayAndConfirmOrder() {

		clickOn(PAY_AND_CONFIRM_ORDER_BUTTON_LOCATOR);
		return getVisibleText(SUCCESS_MESSAGE_LOCATOR);
	}
}
