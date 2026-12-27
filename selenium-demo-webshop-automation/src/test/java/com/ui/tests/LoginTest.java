package com.ui.tests;

import static org.testng.Assert.assertEquals;

import org.testng.AssertJUnit;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import com.ui.pojo.User;
import com.utility.Credentials;

/*
 * Data-driven login tests: the same check runs once per row of the JSON, CSV and
 * Excel data sources (see LoginDataProvider).
 *
 * Test writing rules used in this project:
 * 1. Keep the test script small.
 * 2. No conditional statements, loops or try/catch in a test method.
 * 3. Reduce the use of local variables.
 * 4. At least one assertion.
 */
@Listeners(com.ui.listeners.TestListener.class)
public class LoginTest extends TestBase {

	// Data source: testdata/logindata.json
	/** Logs in with each user of the JSON file and checks the displayed user name. */
	@Test(description = "Verifies with the valid user is able to login into the application", groups = { "e2e",
			"sanity" }, dataProviderClass = com.ui.dataproviders.LoginDataProvider.class, dataProvider = "LoginTestDataProvider")
	public void loginTest(User user) throws InterruptedException {

		assertEquals(homePage.goToLoginPage().doLoginWith(user.getEmailAddress(), user.getPassword()).getUserName(),
				Credentials.get(Credentials.VALID_USERNAME));
	}

	// Data source: testdata/loginData.csv
	/** Logs in with each user of the CSV file and checks the displayed user name. */
	@Test(description = "Verifies with the valid user is able to login into the application", groups = { "e2e",
			"sanity" }, dataProviderClass = com.ui.dataproviders.LoginDataProvider.class, dataProvider = "LoginTestCSVDataProvider")
	public void loginCSVTest(User user) throws InterruptedException {

		assertEquals(homePage.goToLoginPage().doLoginWith(user.getEmailAddress(), user.getPassword()).getUserName(),
				Credentials.get(Credentials.VALID_USERNAME));
	}

	// Data source: testdata/LoginData.xlsx; the only test that is retried on failure
	/** Logs in with each user of the Excel file and checks the displayed user name; retried if it fails. */
	@Test(description = "Verifies with the valid user is able to login into the application", groups = { "e2e",
			"sanity" }, dataProviderClass = com.ui.dataproviders.LoginDataProvider.class, dataProvider = "LoginTestExcelDataProvider", retryAnalyzer = com.ui.listeners.MyRetryAnalyzer.class)
	public void loginExcelTest(User user) throws InterruptedException {

		AssertJUnit.assertEquals(
				homePage.goToLoginPage().doLoginWith(user.getEmailAddress(), user.getPassword()).getUserName(),
				Credentials.get(Credentials.VALID_USERNAME));
	}

}
