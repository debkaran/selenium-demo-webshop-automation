package com.ui.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.ui.pages.MyAccountPage;
import com.utility.Credentials;
import com.ui.pojo.AddressPOJO;
import com.utility.FakeAddressUtility;

/**
 * Adds a new address for a logged-in user. Not listed in testng.xml, and its locators
 * belong to the Demo Web Shop site, so it is not part of the default run.
 */
public class AddNewAddressTest extends TestBase {

	private MyAccountPage myAccountPage;
	private AddressPOJO address;

	/** Logs in with the valid test user and prepares a random address. */
	@BeforeMethod(description = "Valid user logged into application")
	public void setup() {
		myAccountPage = homePage.goToLoginPage().doLoginWith(Credentials.get(Credentials.VALID_EMAIL), Credentials.get(Credentials.VALID_PASSWORD));
		address = FakeAddressUtility.getFakeAddress();
	}

	// Old version of the annotation, kept for reference (groups were removed)
//	@Test(description = "Verify if the logged in user is able to search for a product and correct products are displayed", groups = {
//			"e2e", "sanity", "smoke" })
	@Test
	public void addNewAddress() {

		String newAddress = myAccountPage.gotoAddAddressPage().saveAddress(address);
		Assert.assertEquals(newAddress, "My account - Addresses");
	}
}
