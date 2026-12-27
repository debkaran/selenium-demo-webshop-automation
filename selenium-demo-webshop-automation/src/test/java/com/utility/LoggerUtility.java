package com.utility;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Gives every class its own Log4j logger; output settings are in src/test/resources/log4j2.xml. */
public class LoggerUtility {

	// Utility class: not meant to be instantiated
	private LoggerUtility() {

	}

	/** Returns the logger for the given class. */
	public static Logger getLogger(Class<?> clazz) {
		Logger logger = null;
		if (logger == null) {
			logger = LogManager.getLogger(clazz);
		}

		return logger;
	}
}
