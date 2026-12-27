package com.ui.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.ui.pages.MyAccountPage;
import com.ui.pojo.AddressPOJO;
import com.utility.FakeAddressUtility;

public class AddNewAddressTest extends TestBase {

	private MyAccountPage myAccountPage;
	private AddressPOJO address;

	@BeforeMethod(description = "Valid user logged into application")
	public void setup() {
		myAccountPage = homePage.goToLoginPage().doLoginWith("sefal18150@beykoo.com", "pas$M0rd@9339");
		address = FakeAddressUtility.getFakeAddress();
	}

//	@Test(description = "Verify if the logged in user is able to search for a product and correct products are displayed", groups = {
//			"e2e", "sanity", "smoke" })
	@Test
	public void addNewAddress() {

		String newAddress = myAccountPage.gotoAddAddressPage().saveAddress(address);
		Assert.assertEquals(newAddress, "My account - Addresses");
	}
}
