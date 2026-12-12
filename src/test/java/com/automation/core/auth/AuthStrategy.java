package com.automation.core.auth;

import io.restassured.specification.RequestSpecification;

@FunctionalInterface
public interface AuthStrategy {
    void apply (RequestSpecification request);

    private static void requireValue(
            String value,
            String name
    ) {

        if (value == null || value.isBlank()) {

            throw new IllegalArgumentException(
                    name + " é requerido"
            );
        }
    }

    static AuthStrategy none() {
        return request -> {};
    }

    static AuthStrategy bearer(String token) {

        requireValue(token, "Bearer token");

        String normalizedToken = token.trim()
                .replaceFirst("(?i)^Bearer\\s+", "");

        requireValue(normalizedToken, "Bearer token");

        if (normalizedToken.equalsIgnoreCase("Bearer")
                || normalizedToken.chars()
                .anyMatch(Character::isWhitespace)) {

            throw new IllegalArgumentException(
                    "Invalid Bearer token"
            );
        }

        return request -> request.auth()
                .oauth2(normalizedToken);
    }

}
