package com.ui.pojo;

public class AddressPOJO {

	private String firstName, lastName, email, company, city, address1, zipCode, phoneNumber, country;

	private String nameOnCard, cardNumber, CVC, expiryMonth, expiryYear;

	public String getNameOnCard() {
		return nameOnCard;
	}

	public String getCardNumber() {
		return cardNumber;
	}

	public String getCVC() {
		return CVC;
	}

	public String getExpiryMonth() {
		return expiryMonth;
	}

	public String getExpiryYear() {
		return expiryYear;
	}

	public AddressPOJO(String nameOnCard, String cardNumber, String CVC, String expiryMonth, String expiryYear) {
		super();
		this.nameOnCard = nameOnCard;
		this.cardNumber = cardNumber;
		this.CVC = CVC;
		this.expiryMonth = expiryMonth;
		this.expiryYear = expiryYear;
	}

	@Override
	public String toString() {
		return "AddressPOJO [firstName=" + firstName + ", lastName=" + lastName + ", email=" + email + ", company="
				+ company + ", city=" + city + ", address1=" + address1 + ", zipCode=" + zipCode + ", phoneNumber="
				+ phoneNumber + ", country=" + country + "]";
	}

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

	public String getFirstName() {
		return firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public String getEmail() {
		return email;
	}

	public String getCompany() {
		return company;
	}

	public String getCity() {
		return city;
	}

	public String getAddress1() {
		return address1;
	}

	public String getZipCode() {
		return zipCode;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public String getCountry() {
		return country;
	}
}
