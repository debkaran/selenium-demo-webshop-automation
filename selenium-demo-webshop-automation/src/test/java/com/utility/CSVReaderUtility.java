package com.utility;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import com.ui.pojo.User;

/** Reads login users from a CSV file in the testdata folder. */
public class CSVReaderUtility {

	/**
	 * @param fileName CSV file inside testdata/; line 1 is a header, then "email,password" per line
	 * @return one User per data line, for use as a TestNG data provider
	 */
	public static Iterator<User> readCSVFile(String fileName) {

		File file = new File(System.getProperty("user.dir") + "/testdata/" + fileName);
		FileReader fileReader = null;
		CSVReader csvReader;
		String[] line;
		List<User> userList = null;
		User userData;
		try {
			fileReader = new FileReader(file);
			csvReader = new CSVReader(fileReader);
			csvReader.readNext(); // skip the header line
			userList = new ArrayList<>();

			while ((line = csvReader.readNext()) != null) {
				userData = new User(line[0], line[1]);
				userList.add(userData);
			}

		} catch (CsvValidationException | IOException e) {
			e.printStackTrace();
		}
		return userList.iterator();
	}
}
