package com.utility;

import java.time.LocalDate;
import java.util.Locale;

import com.github.javafaker.Faker;
import com.ui.pojo.AddressPOJO;

public class FakeAddressUtility {

	private static LocalDate localDate = LocalDate.now();

	public static AddressPOJO getFakeAddress() {

		Faker faker = new Faker(Locale.US);
		AddressPOJO addressPojo = new AddressPOJO(faker.name().firstName(), faker.name().lastName(),
				faker.internet().emailAddress(), faker.company().name(), faker.address().city(),
				faker.address().fullAddress(), faker.address().zipCode(), faker.phoneNumber().phoneNumber(),
				faker.country().name());

		return addressPojo;
	}

	public static AddressPOJO getFakeCardDetails() {

		Faker faker = new Faker(Locale.US);
		AddressPOJO addressPojo = new AddressPOJO(faker.name().firstName(), faker.finance().creditCard(),
				faker.number().digits(3), localDate.getMonth().getValue() + "", localDate.getYear() + "");

		return addressPojo;
	}
}
