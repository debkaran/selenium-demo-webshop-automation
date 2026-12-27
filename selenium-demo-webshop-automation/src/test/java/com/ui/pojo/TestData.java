package com.ui.pojo;

import java.util.List;

/** Mirrors testdata/logindata.json, whose "data" array holds the login users. */
public class TestData {

	private List<User> data;

	/** Returns the list of users read from the JSON file. */
	public List<User> getData() {
		return data;
	}

	/** Sets the list of users; Gson uses it when reading the JSON file. */
	public void setData(List<User> data) {
		this.data = data;
	}

}
