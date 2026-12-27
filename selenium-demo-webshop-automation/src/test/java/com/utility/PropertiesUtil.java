package com.utility;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.Properties;

import com.constants.Env;

/** Reads values from config/&lt;ENV&gt;.properties. Currently not used by any test. */
public class PropertiesUtil {

	/** @return the value of the property in the file of the given environment, or null if missing */
	public static String readProperty(Env env, String propertyName) {
		File propFile = new File(System.getProperty("user.dir") + "/config/" + env + ".properties");
		FileReader fileReader = null;
		try {
			fileReader = new FileReader(propFile);
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}

		Properties properties = new Properties();
		try {
			properties.load(fileReader);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return properties.getProperty(propertyName);
	}
}
