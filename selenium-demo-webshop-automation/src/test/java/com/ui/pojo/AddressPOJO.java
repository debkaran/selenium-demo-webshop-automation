package com.ui.pojo;

/**
 * Holds one set of generated test data: either address fields or card fields.
 * The two constructors fill only their own group; the other fields stay null.
 */
public class AddressPOJO {

	// Address form fields
	private String firstName, lastName, email, company, city, address1, zipCode, phoneNumber, country;

	// Payment form fields
	private String nameOnCard, cardNumber, CVC, expiryMonth, expiryYear;

	/** Returns the name on the card. */
	public String getNameOnCard() {
		return nameOnCard;
	}

	/** Returns the card number. */
	public String getCardNumber() {
		return cardNumber;
	}

	/** Returns the card security code. */
	public String getCVC() {
		return CVC;
	}

	/** Returns the card expiry month. */
	public String getExpiryMonth() {
		return expiryMonth;
	}

	/** Returns the card expiry year. */
	public String getExpiryYear() {
		return expiryYear;
	}

	/** Creates card details; the address fields stay null. */
	public AddressPOJO(String nameOnCard, String cardNumber, String CVC, String expiryMonth, String expiryYear) {
		super();
		this.nameOnCard = nameOnCard;
		this.cardNumber = cardNumber;
		this.CVC = CVC;
		this.expiryMonth = expiryMonth;
		this.expiryYear = expiryYear;
	}

	/** Returns all fields as text, which is handy when logging test data. */
	@Override
	public String toString() {
		return "AddressPOJO [firstName=" + firstName + ", lastName=" + lastName + ", email=" + email + ", company="
				+ company + ", city=" + city + ", address1=" + address1 + ", zipCode=" + zipCode + ", phoneNumber="
				+ phoneNumber + ", country=" + country + "]";
	}

	/** Creates an address; the card fields stay null. */
	public AddressPOJO(String firstName, String lastName, String email, String company, String city, String address1,
			String zipCode, String phoneNumber, String country) {
		super();
		this.firstName = firstName;
		this.lastName = lastName;
		this.email = email;
		this.company = company;
		this.city = city;
		this.address1 = address1;
		this.zipCode = zipCode;
		this.phoneNumber = phoneNumber;
		this.country = country;
	}

	/** Returns the first name. */
	public String getFirstName() {
		return firstName;
	}

	/** Returns the last name. */
	public String getLastName() {
		return lastName;
	}

	/** Returns the email address. */
	public String getEmail() {
		return email;
	}

	/** Returns the company name. */
	public String getCompany() {
		return company;
	}

	/** Returns the city. */
	public String getCity() {
		return city;
	}

	/** Returns the first address line. */
	public String getAddress1() {
		return address1;
	}

	/** Returns the postal code. */
	public String getZipCode() {
		return zipCode;
	}

	/** Returns the phone number. */
	public String getPhoneNumber() {
		return phoneNumber;
	}

	/** Returns the country name. */
	public String getCountry() {
		return country;
	}
}
