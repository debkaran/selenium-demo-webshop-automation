package com.ui.dataproviders;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.testng.annotations.DataProvider;

import com.google.gson.Gson;
import com.ui.pojo.TestData;
import com.ui.pojo.User;
import com.utility.CSVReaderUtility;
import com.utility.ExcelReaderUtility;

/** TestNG data providers for the login tests, one per data source (JSON, CSV, Excel). */
public class LoginDataProvider {

	// Reads testdata/logindata.json; every entry in its "data" array becomes one test run
	@DataProvider(name = "LoginTestDataProvider")
	public Iterator<Object[]> loginDataProvider() {
		Gson gson = new Gson();
		File testDataFile = new File(System.getProperty("user.dir") + "/testdata/logindata.json");
		FileReader fileReader = null;
		try {
			fileReader = new FileReader(testDataFile);
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
		TestData data = gson.fromJson(fileReader, TestData.class);

		List<Object[]> dataToReturn = new ArrayList<>();
		for (User user : data.getData()) {
			dataToReturn.add(new Object[] { user });
		}
		return dataToReturn.iterator();
	}

	// Reads testdata/loginData.csv (first line is the header)
	@DataProvider(name = "LoginTestCSVDataProvider")
	public Iterator<User> loginCSVDataProvider() {

		return CSVReaderUtility.readCSVFile("loginData.csv");
	}

	// Reads the "LoginTestData" sheet of testdata/LoginData.xlsx (first row is the header)
	@DataProvider(name = "LoginTestExcelDataProvider")
	public Iterator<User> loginExcelDataProvider() {

		return ExcelReaderUtility.readExcelFile("LoginData.xlsx");
	}
}
