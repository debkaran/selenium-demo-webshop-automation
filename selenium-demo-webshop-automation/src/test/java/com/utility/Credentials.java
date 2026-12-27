package com.utility;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Supplies login credentials without hard-coding them in tests or test data.
 *
 * Lookup order for a key such as VALID_EMAIL:
 * 1. environment variable WEBSHOP_VALID_EMAIL
 * 2. JVM system property webshop.VALID_EMAIL (-Dwebshop.VALID_EMAIL=...)
 * 3. config/credentials.properties (git-ignored; copy credentials.properties.example)
 *
 * Test data files (JSON / CSV / Excel) contain placeholders such as {{VALID_EMAIL}},
 * which are replaced by {@link #resolve(String)}.
 */
public final class Credentials {

	public static final String VALID_EMAIL = "VALID_EMAIL";
	public static final String VALID_PASSWORD = "VALID_PASSWORD";
	public static final String VALID_USERNAME = "VALID_USERNAME";
	public static final String INVALID_PASSWORD = "INVALID_PASSWORD";

	private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\{([A-Z_]+)}}");
	private static final Properties FILE_PROPERTIES = load();

	/** Utility class: not meant to be instantiated. */
	private Credentials() {
	}

	/** Reads config/credentials.properties if it exists; returns empty properties otherwise. */
	private static Properties load() {
		Properties properties = new Properties();
		File file = new File(System.getProperty("user.dir") + "/config/credentials.properties");
		if (file.exists()) {
			try (FileReader reader = new FileReader(file)) {
				properties.load(reader);
			} catch (IOException e) {
				throw new IllegalStateException("Cannot read " + file.getPath(), e);
			}
		}
		return properties;
	}

	/** Returns the value for the key, or throws IllegalStateException with setup instructions when it is not set. */
	public static String get(String key) {
		String value = System.getenv("WEBSHOP_" + key);
		if (value == null || value.isEmpty()) {
			value = System.getProperty("webshop." + key);
		}
		if (value == null || value.isEmpty()) {
			value = FILE_PROPERTIES.getProperty(key);
		}
		if (value == null || value.isEmpty()) {
			throw new IllegalStateException("Credential '" + key + "' is not set. Create config/credentials.properties "
					+ "from credentials.properties.example, or set the environment variable WEBSHOP_" + key);
		}
		return value;
	}

	/**
	 * Like {@link #get(String)}, but returns the given default when the credential is not
	 * set, instead of throwing. Use it only for values that are not secrets.
	 */
	public static String getOrDefault(String key, String defaultValue) {
		try {
			return get(key);
		} catch (IllegalStateException e) {
			return defaultValue;
		}
	}

	/** Replaces every {{KEY}} placeholder in the text; other text is returned unchanged. */
	public static String resolve(String text) {
		if (text == null || !text.contains("{{")) {
			return text;
		}
		Matcher matcher = PLACEHOLDER.matcher(text);
		StringBuilder result = new StringBuilder();
		while (matcher.find()) {
			matcher.appendReplacement(result, Matcher.quoteReplacement(get(matcher.group(1))));
		}
		matcher.appendTail(result);
		return result.toString();
	}
}
