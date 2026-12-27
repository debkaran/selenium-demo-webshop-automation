package com.ui.pojo;

/** Login data for one test run (email and password), read from the JSON, CSV or Excel files. */
public class User {

	private String emailAddress;
	private String password;

	/** Creates a user from an email and a password (either may be a {{PLACEHOLDER}}). */
	public User(String emailAddress, String password) {

		super();
		this.emailAddress = emailAddress;
		this.password = password;
	}

	// Test data may contain placeholders such as {{VALID_EMAIL}}; see com.utility.Credentials
	public String getEmailAddress() {
		return com.utility.Credentials.resolve(emailAddress);
	}

	/** Sets the email address. */
	public void setEmailAddress(String emailAddress) {
		this.emailAddress = emailAddress;
	}

	/** Returns the password, with any {{PLACEHOLDER}} replaced by the real value. */
	public String getPassword() {
		return com.utility.Credentials.resolve(password);
	}

	/** Sets the password. */
	public void setPassword(String password) {
		this.password = password;
	}
}
