package com.utility;

import java.time.LocalDate;
import java.util.Locale;

import com.github.javafaker.Faker;
import com.ui.pojo.AddressPOJO;

/** Generates random test data with JavaFaker, so no real personal or card data is used. */
public class FakeAddressUtility {

	private static LocalDate localDate = LocalDate.now();

	/** @return a random US address with name, company, phone and country */
	public static AddressPOJO getFakeAddress() {

		Faker faker = new Faker(Locale.US);
		AddressPOJO addressPojo = new AddressPOJO(faker.name().firstName(), faker.name().lastName(),
				faker.internet().emailAddress(), faker.company().name(), faker.address().city(),
				faker.address().fullAddress(), faker.address().zipCode(), faker.phoneNumber().phoneNumber(),
				faker.country().name());

		return addressPojo;
	}

	/** @return a random card; the expiry is set to the current month and year so it is not expired */
	public static AddressPOJO getFakeCardDetails() {

		Faker faker = new Faker(Locale.US);
		AddressPOJO addressPojo = new AddressPOJO(faker.name().firstName(), faker.finance().creditCard(),
				faker.number().digits(3), localDate.getMonth().getValue() + "", localDate.getYear() + "");

		return addressPojo;
	}
}
