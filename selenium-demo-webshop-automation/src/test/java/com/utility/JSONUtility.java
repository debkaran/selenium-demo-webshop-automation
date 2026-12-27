package com.utility;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;

import com.constants.Env;
import com.google.gson.Gson;
import com.ui.pojo.Config;

/** Reads config/config.json. */
public class JSONUtility {

	/** @return the base URL configured for the given environment */
	public static String readJson(Env env) {
		Gson gson = new Gson();
		File jsonFile = new File(System.getProperty("user.dir") + "/config/config.json");
		FileReader fileReader = null;
		try {
			fileReader = new FileReader(jsonFile);
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}
		Config config = gson.fromJson(fileReader, Config.class);
		return config.getEnvironments().get(env.name()).getUrl();
	}
}
