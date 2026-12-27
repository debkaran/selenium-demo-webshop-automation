package com.ui.pojo;

/** One environment entry of config/config.json: its base URL. */
public class Environment {

	private String url;

	/** Returns the base URL of the environment. */
	public String getUrl() {
		return url;
	}

	/** Sets the base URL of the environment. */
	public void setUrl(String url) {
		this.url = url;
	}
}
