package com.automation.data;

import com.automation.models.request.ProductRequest;
import com.github.javafaker.Faker;

import java.util.Locale;
import java.util.Random;
import java.util.UUID;

public final class ProductDataFactory {
    private static final Faker faker = new Faker(Locale.forLanguageTag("pt-BR"));
    private static final Random rand = new Random();

    private ProductDataFactory() {}

    public static ProductRequest validProduct() {
        return new ProductRequest(
                faker.commerce().productName() + " " + UUID.randomUUID(),
                rand.nextInt(10, 100),
                faker.lorem().fixedString(25),
                rand.nextInt(10, 100)
        );
    }

    public static ProductRequest validProductWithKnownPriceAndQtd(
            Integer price,
            Integer qtd
    ) {
        return new ProductRequest(
                faker.commerce().productName() + " " + UUID.randomUUID(),
                price,
                faker.lorem().fixedString(25),
                qtd
        );
    }
}
