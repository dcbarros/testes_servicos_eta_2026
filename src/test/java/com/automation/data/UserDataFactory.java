package com.automation.data;

import com.automation.models.request.UserRequest;
import com.github.javafaker.Faker;

import java.text.Normalizer;
import java.util.Locale;
import java.util.UUID;

public final class UserDataFactory {

    private static final Faker faker = new Faker(Locale.forLanguageTag("pt-BR"));

    private UserDataFactory() {}

    public static UserRequest adminUser() {
        return createUser(true);
    }

    public static UserRequest createUser(boolean admin) {

        String firstName = faker.name().firstName();
        String lastName = faker.name().lastName();

        return new UserRequest(
                firstName + " " + lastName,
                faker.internet().emailAddress(
                        normalize(firstName)
                                + "."
                                + normalize(lastName)
                                + faker.number().numberBetween(1,100000000)),
                faker.crypto().sha1(),
                String.valueOf(admin)
        );
    }

    private static String normalize(String value) {

        return Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");
    }

}
