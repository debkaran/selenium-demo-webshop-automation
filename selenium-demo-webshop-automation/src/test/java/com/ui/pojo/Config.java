package com.ui.pojo;

import java.util.Map;

/** Mirrors config/config.json; Gson fills it. The map key is the environment name (QA, UAT, REG). */
public class Config {

	Map<String, Environment> environments;

	/** Returns all environments, keyed by name (QA, UAT, REG). */
	public Map<String, Environment> getEnvironments() {
		return environments;
	}

	/** Sets the environments map; Gson uses it when reading config.json. */
	public void setEnvironments(Map<String, Environment> environments) {
		this.environments = environments;
	}
}
